package com.example.spendlog

import android.Manifest
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.content.pm.PermissionInfo
import android.provider.Settings
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.xmlpull.v1.XmlPullParser

/** Audits the installed target APK, not the instrumentation APK. No network traffic or personal data. */
@RunWith(AndroidJUnit4::class)
class PrivacyFoundationTest {
    private val context get() = InstrumentationRegistry.getInstrumentation().targetContext
    private val domains = setOf("root", "file", "database", "sharedpref", "external",
        "device_root", "device_file", "device_database", "device_sharedpref")

    @Suppress("DEPRECATION") // API 30 compatibility.
    @Test fun installedPackageHasOnlyExpectedPermissionsAndNoAutomaticBackup() {
        val pm = context.packageManager
        val info = pm.getPackageInfo(context.packageName,
            PackageManager.GET_PERMISSIONS or PackageManager.GET_ACTIVITIES or
                PackageManager.GET_SERVICES or PackageManager.GET_RECEIVERS or
                PackageManager.GET_PROVIDERS or PackageManager.MATCH_DISABLED_COMPONENTS)
        val signaturePermission = "${context.packageName}.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION"
        assertEquals(setOf(Manifest.permission.USE_BIOMETRIC, signaturePermission),
            info.requestedPermissions.orEmpty().toSet())
        for (permission in listOf(Manifest.permission.INTERNET, Manifest.permission.ACCESS_NETWORK_STATE)) {
            assertEquals(PackageManager.PERMISSION_DENIED, pm.checkPermission(permission, context.packageName))
            assertEquals(PackageManager.PERMISSION_DENIED, context.checkSelfPermission(permission))
        }
        assertEquals(PermissionInfo.PROTECTION_SIGNATURE, pm.getPermissionInfo(signaturePermission, 0).protection)
        assertEquals(0, context.applicationInfo.flags and ApplicationInfo.FLAG_ALLOW_BACKUP)
        assertEquals(37, context.applicationInfo.targetSdkVersion)
        val exported = listOf(info.activities.orEmpty().filter { it.exported }.map { it.name },
            info.services.orEmpty().filter { it.exported }.map { it.name },
            info.receivers.orEmpty().filter { it.exported }.map { it.name },
            info.providers.orEmpty().filter { it.exported }.map { it.name }).flatten()
        assertEquals(listOf(MainActivity::class.java.name), exported)
        val launcher = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER).setPackage(context.packageName)
        assertEquals(listOf(MainActivity::class.java.name), pm.queryIntentActivities(launcher, 0).map { it.activityInfo.name })
    }

    @Test fun installedBackupResourcesExcludeAllDomainsWithoutAdditionalTransferModes() {
        assertRules(R.xml.backup_rules, "full-backup-content", setOf("full-backup-content"))
        assertRules(R.xml.data_extraction_rules, "data-extraction-rules", setOf("cloud-backup", "device-transfer"))
    }

    private fun assertRules(resource: Int, root: String, sections: Set<String>) {
        val seen = linkedMapOf<String, MutableSet<String>>()
        var section = if (sections.contains(root)) root else ""
        context.resources.getXml(resource).use { parser ->
            while (parser.eventType != XmlPullParser.END_DOCUMENT) {
                if (parser.eventType == XmlPullParser.START_TAG) {
                    when {
                        parser.depth == 1 -> {
                            assertEquals(root, parser.name)
                            if (section == root) seen[section] = linkedSetOf()
                        }
                        root != section && parser.depth == 2 -> {
                            section = parser.name
                            assertTrue("Unexpected transfer mode: $section", section in sections)
                            assertNull("Duplicate transfer mode", seen.put(section, linkedSetOf()))
                        }
                        (section == root && parser.depth == 2) || (section != root && parser.depth == 3) -> {
                            assertEquals("exclude", parser.name)
                            assertEquals(".", parser.getAttributeValue(null, "path"))
                            val domain = parser.getAttributeValue(null, "domain")
                            assertTrue("Unknown or duplicate domain: $domain", domain in domains && seen.getValue(section).add(domain))
                        }
                        else -> fail("Unexpected backup element: ${parser.name}")
                    }
                }
                parser.next()
            }
        }
        assertEquals(sections, seen.keys)
        seen.values.forEach { assertEquals(domains, it) }
    }

    @Test fun offlineRunnerUsesAirplaneModeWhenRequested() {
        // Normal IDE/connected tests need not manipulate the device's networking.
        if (InstrumentationRegistry.getArguments().getString("spendlogOfflineGate") == "true") {
            assertEquals(1, Settings.Global.getInt(context.contentResolver, Settings.Global.AIRPLANE_MODE_ON, 0))
        }
    }
}
