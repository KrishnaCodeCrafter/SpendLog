# SpendLog — Android application technical specification

**Revision:** 1.2 | **Status:** Implementation plan — T01 technical baseline in progress | **Date:** 1 January 2027  
**Product:** SpendLog | **Target:** Personal Android APK | **Development IDE:** Android Studio | **Primary test device OS:** Android 17 (user-reported)

## 1. Product charter

SpendLog is a single-device personal finance journal: record expenses, income and account transfers, understand where money goes, and protect records without a server. It must be usable immediately after APK installation in airplane mode, including receipt scanning. No registration, login, account synchronization, ads, telemetry, bank integration, remote AI, server or cloud dependency. No runtime Internet permission. APK development/dependency retrieval may require internet on the development computer; it is not a runtime requirement.

### 1.1 Confirmed decisions

| Area | Decision |
|---|---|
| Ledger | Expenses, income, transfers |
| Accounts | Separate cash, banks, cards; wallet/other asset support |
| Budgets | Overall and category-wise |
| App security | Optional Android biometric/device credential lock |
| Data portability | Encrypted backup, CSV and PDF; CSV import |
| Interface | Original premium AMOLED dark and light modes |
| Entry | Custom numeric keypad with calculator |
| Receipts | Local images and bundled offline OCR |
| Currency | INR base; optional additional currencies |
| Platform | Native Kotlin, Jetpack Compose |
| Development environment | Android Studio |
| Primary physical test device | Android 17 (reported by user) |
| Distribution | Personally installed signed APK |
| Scope | Complete feature-rich release, staged delivery |

### 1.2 Proposed defaults (not yet user-confirmed)

Android 11/API 30 selected minimum for the personal build (user reports Android 17); retain starter compile/target SDK 37 and verified Gradle 9.6.0/AGP 9.5.3. Physical device verification and dependency integration remain acceptance gates. Monday-start week; Asia/Kolkata reporting zone initially; exact local civil date preserved for records. Default INR base fixed in v1, manual historical exchange rates; no live rates. No demo expenses inserted into actual ledger. Default currency/code display follows locale, INR shown as ₹. Credit-card liability uses negative balances. Database encryption at rest required as release security gate (vetted Room-compatible encrypted SQLite implementation), separate from optional UI lock. Native device credentials only, not a new custom PIN/password account. Default 30-day trash recovery with explicit purge and protected references. Original receipt photos retained privately until deleted/purged; compressed copies for viewing. Default notification privacy hides financial values. Targets and defaults can be revised by a documented decision before implementation.

**Out of scope:** multi-user/shared live ledgers, cloud sync, bank credentials or automatic SMS/notification parsing, payments, investment portfolio/advisory, online exchange rates, online OCR, Play Store publication. Shared expense notes/tags can be recorded manually; no interpersonal settlement service. Multiple-device manual backup replacement, not synchronization.

### 1.3 Success criteria

- New user can create first expense in under 15 seconds after setup; repeat entry in roughly 3–5 seconds on test device.
- All totals reconcile precisely, including card payments, refunds, foreign-currency transactions, deletion and restore.
- Every feature operates in airplane mode after fresh installation.
- User can recover complete data from encrypted backup on another supported device.
- Release build retains data after signed update; no destructive migrations.
- Accessibility and large text, dark/light styles, actionable error/empty/loading states, no fake data.

## 2. Functional requirements

### F01 — Setup and preferences
First launch: optional short onboarding, set currency/zone/week start/theme, create cash account (zero balance by default) and optional bank/card. Skip setup details; no login. Seed expense categories (Food, Groceries, Transport, Rent, Utilities, Shopping, Health, Entertainment, Travel, Education, Subscriptions, Other) and income categories (Salary, Bonus, Gift, Interest, Other). Default methods: Cash, UPI, Debit Card, Credit Card, Bank Transfer, Other. User can edit/archive these. Settings: appearance, accents, start of week, reporting zone, formatting, currency availability, notification privacy, app lock, data management, legal/licenses and version. INR base fixed; other currencies enabled via bundled ISO code/scale data.

### F02 — Transaction entry and editing
Entry mode: Expense / Income / Transfer; refund/adjustment contextual actions. Positive amount input, selected account, category for spending/income, optional description, merchant, tags, payment method, photo, date/time; preselect latest used account/category where sensible. Date defaults now; actual transactions cannot be future-dated (use recurring schedule or pending expected item). Required values visually indicated; save disabled until valid; a single atomic write and success feedback. Save & add another, duplicate, templates, recent category shortcuts. Add edit, copy, archive/delete, restore, bulk recategorize/tag (valid only for applicable types), export filtered results. Preserve draft during process recreation using SavedStateHandle without plaintext sensitive persistent draft. Press back with unsaved changes prompts discard. Transfers use source, destination, debit amount, received amount for FX, optional separate fee; never ask expense category on transfer.

Calculator: safe bounded parser, digits, decimal, + − × ÷, backspace/clear, parentheses if enabled; no eval. BigDecimal intermediate with explicit calculation precision and final currency rounding confirmation; reject divide-by-zero, zero/negative amount, overflow, invalid tokens, more than supported fractional digits on final input. Accessible haptics optional. A successful double tap must not create duplicates.

### F03 — Accounts and balances
Create cash, bank, credit card, wallet, other asset. Fields: name, currency, optional opening balance/date, color/icon, optional credit limit for card; no full account/card number, credentials or connection. Card outstanding = max(0, −signed balance); positive card balance means credit/overpayment. Allow negative cash/bank with visible warning (manual books may be incomplete); never block legitimate expense solely due to insufficient recorded funds. Account detail: native-currency balance, recent entries and filter, period inflow/outflow, credit limit/utilization if configured, reconciliation balance adjustment with note. Archive disables new posting but retains history, balances and report inclusion. Account exclusion flag affects net worth only, not spending. Currency cannot change after ledger activity; create replacement account. Opening date is earliest allowed posting date; changes after activity must use explicit adjustment, not silently rewrite opening amount. Delete only unreferenced accounts, otherwise archive.

### F04 — Category / merchant / tags
Unlimited custom expense/income categories, one optional subcategory level, icon/color/order, archive, rename, merge within same kind (atomic reassign category and affected budget with conflict preview); no cycles, same-kind parent, active unique names among siblings. Parent analytics/budgets include descendants. Archive parent with children only after reassign/archive confirmation; history remains readable. Merchant autocomplete, normalised display name, tag many-to-many, saved templates. Deleting a referenced category is blocked; historical labels follow edits by design, explicitly disclose this in merge UI.

### F05 — Home
Current period hero: gross spending, refunds/net spending, income, net cashflow, average daily net spending, compare prior equivalent elapsed period. Mini seven-day trend, budget status, account snapshot, recent transactions, insight, quick add. Privacy mode masks amounts. Dashboard time selector keeps selected period until reset; default current month. Empty: actions to add expense or account, not sample numbers.

### F06 — History
Date-grouped list with signed display or type signifier, daily net expense, account, category, amount, flags for transfer/refund. Search description/merchant/tag/category; numeric search and amount range; filters type/account/category/subcategory/method/date/merchant/tag, sort date/amount, saved filter session state. Calendar heatmap and day drill-down. Paginated queries, stable ordering (date, timestamp, ID). Selection mode supports bulk operations only after preview. Transaction detail exposes original currency, rate, INR valuation and linked refund/transfer/fee/receipt. Deleted records excluded by default.

### F07 — Analytics
Weekly, monthly, yearly, daily, quarter, all time, custom date range; previous/next period and comparison toggle. Overview, category hierarchy, trend, spending heatmap, weekday/weekend, payment-method/merchant/tag breakdown, top expenses, recurring/fixed vs variable (manual category classification, recurring activity separately labeled), no-spend days, daily average, budget vs actual. Drill through any chart to matching filtered list. Chart accessibility via labels and equivalent list/table. Export uses same filters, formulas and valuation rules. Mixed-currency aggregates INR only, original currency visible on detail. Transfer movement chart separate; never presented as income/expense. Negative net categories (refunds exceed expenses in window) use signed bars/table, not misleading negative pie wedges. Donut represents gross spending and accompanying refunds/net labels.

### F08 — Budgets
Overall limit or category/subcategory limit in INR; weekly/monthly/yearly or custom date-bounded. Configurable warning threshold default 80%, exceed alert 100%; exact budget cycle is frozen by dates and week-start at creation. Fixed recurring periods restart each cycle; rollover disabled by default and omitted from v1 until specified. Prevent conflicting active budgets for same category scope and overlapping windows; parent and child can coexist, but never sum them into one total. Budget used = net expense in that scope/window (show negative net refund separately; progress clamp to 0–100% visually, display actual). Remaining = limit − net expense, positive or negative; overrun visible in text. Budget alerts deduplicated per cycle + threshold. Edit future limit separately or confirm historical reinterpretation; changes intentionally recalculate active report. Budget history is derived from configured windows and ledger; preserve previous rule by ending old rule and creating new rule for next effective date.

### F09 — Recurring expenses/income/transfers and reminders
Store versioned template, interval (daily/weekly/monthly/yearly), start, optional end, time/zone, manual confirmation default or optional automatic posting. Calendar monthly recurrence means same anchor day; if invalid clamp to last day then return to anchor next month, e.g. Jan 31 → Feb 28 → Mar 31. Leap year annual clamp. Workers catch up missed due occurrences safely on launch/resume and scheduled background runs; no exact-timing guarantee. Occurrence identity (rule ID, local date) unique, even when posted transaction goes to trash. Deleted scheduled posting does not recreate automatically. Pending review for unavailable FX, archived account/category or invalid template; do not guess amounts. User can skip, pause, edit future occurrences, mark paid and inspect history. Reminder opt-in for logging/budget/backup/recurrence; Android permission refusal never blocks app. Notification tap routes through lock.

### F10 — Receipts / offline scanning
Attach from CameraX camera or local document picker; no broad storage permission. Respect EXIF rotation, crop/rotate, preview, image size check, local compression/thumbnail, copy bytes to managed private directory; strip metadata from derived copies. Bundled Tesseract-based OCR candidate with packaged English traineddata (optional Hindi traineddata after quality/size review), copied into app-private storage on first use. No Play Services scanner, ML Kit telemetry, dynamic model downloads or cloud API. Verify native ABI/16 KB page-size compatibility, licensing, fresh-install airplane-mode behavior and lack of network traffic before accepting the dependency. OCR may suggest merchant, date, total and currency with confidence/ambiguity; never automatically save transaction. Present raw recognized text and alternatives; user confirms. Handle no text, poor image, multiple totals, permission denied, absent camera, unreadable cloud-only URI while offline. File ownership via relative generated UUID names, checksum, max proposed 20 MB per input and 5 receipts per transaction; validate decoded dimensions and type. Clean orphan temporary files on startup; commit metadata after staged file write, reconcile failed DB/file steps.

### F11 — Backup, restore, CSV/PDF
Manual encrypted full backup via Android Storage Access Framework (SAF); user chooses local destination; system picker may show cloud providers, explicitly warn that selecting one is user-directed external storage and offline availability is not guaranteed. No automatic cloud or auto export. Format specified in §7. Include ledger, account/category/budget rules/preferences, receipts and schema version (no device secrets/biometric state). Preview counts/timestamp before restore. Restore is replace-all only, not merge, after confirmation and safe rollback checkpoint; mismatched version, bad password, missing file, corrupt data leave existing data untouched. Never claim success until durable commit and verification. CSV export UTF-8, RFC 4180 quoting, fixed machine-readable dates/currency, transfer legs linked by ID, standalone expense rows, safe text cells against spreadsheet formula injection. CSV import with mapping, previews, validate each row, duplicate warnings (not blind fingerprint rejection of legitimate equal transactions), explicit confirmation, atomic chosen import, strict paired-transfer support or skip with reason. CSV not full fidelity backup. PDF local readable report with range, currency, totals/reconciliation, average days and chart/list, generated offline. PDF/CSV plaintext warning; private temp file deletion after export. Wipe all local financial data with confirmation; warn separately exported files persist.

### F12 — Personalisation / utilities
Home-screen quick-add and masked daily-spend widget, optional Quick Settings tile launches secure entry; app shortcuts, templates, no-spend streak, local contextual insight cards and accessible reduced-motion option. Lock-enabled widgets/notification text hide financial values unless explicitly permitted; no action bypasses lock. Streak counts calendar dates without gross spending after first recorded day; refunds alone do not count as spending. Insights use deterministic thresholds, e.g. 20% and minimum absolute difference, with periods and denominators; no claim of predictive certainty.

## 3. Financial domain contract

### 3.1 Ledger representation
A header describes event and one or two signed account legs describe balance movements. Positive leg increases signed balance; negative decreases it. Store native minor units (INR paise) as Long/SQLite INTEGER; never Double/Float for money. A decimal rate is INR major units per one native major unit; BigDecimal used for rate parsing/conversion. Round once per posted leg to base paise HALF_EVEN; native amount entry uses currency exponent. Magnitude and aggregate checked for overflow; no silent wrap, clamp or truncation. SQL SUM is used only within validated bounds, otherwise checked BigInteger computation. Amounts are signed only internally; entry UI takes positive magnitude. Transaction IDs UUID, immutable; client request ID unique for write retries. Timestamps UTC milliseconds plus authoritative expense local ISO date and zone, used on reports. Later timezone changes do not move previously entered dates unless user edits date; new-period clock uses selected report zone. Date ranges use [start inclusive,end exclusive).

| Event | Account legs | Spending | Income |
|---|---|---|---|
| Expense ₹250 | Bank −25000 | +₹250 gross/net | — |
| Salary ₹50,000 | Bank +5000000 | — | +₹50,000 |
| Cash withdrawal ₹1,000 | Bank −100000; Cash +100000 | 0 | 0 |
| Credit-card purchase ₹800 | Card −80000 | +₹800 | 0 |
| Card repayment ₹800 | Bank −80000; Card +80000 | 0 | 0 |
| Refund ₹100 | Receiving account +10000 | −₹100 net; +₹100 refunds | 0 |
| Balance adjustment ₹50 | Chosen account +5000 | 0 | 0 |

Opening balance not a transaction and never counted as income. Transfer source/destination distinct, same-currency amounts equal; fee posted as separate linked ordinary expense with explicit category, same save batch. For cross-currency transfer, explicit debit and credit amounts, both INR valuation snapshots; difference is informational FX spread, not automatically counted as spending. Refund linked to original active expense, same expense category and original currency, may go to a different account of same currency; total refunds cannot exceed original native amount. Allocate refund INR valuation proportionately using original historical base value, preserve exact full-refund reversal via residual final paise. Refund uses original effective rate snapshot for analytics; current net-worth valuation uses current saved rate. Refund included on refund date, not rewritten into purchase date. Refunds may cause period net expense negative. Prevent deleting or materially changing original while active refunds exist; user must resolve dependent refunds. Unlinked merchant credit handled as income only if actually income; otherwise require linking or explicit adjustment.

Atomic service validates permitted header/leg shape: one nonzero signed leg for expense/income/refund/adjustment; two opposite-signed legs for transfer. Account currency equals leg currency, eligible date ≥ opening date, category type correct, no archived account/category on new posting, linked transfer fee is valid, no self-transfer. Existing archived references remain valid for history and permitted edits that don't add new postings to archived entities. Same-currency transfer rate snapshot is identical across legs; different-currency rates captured at posting. One transaction for all legs, tags, linked fee and revision checks; rollback all on failure. Delete, undo, edit and restore all linked fee operations are atomic; confirm combined action. Recompute balances from active legs; never update independent cached balance as truth. Restore validates same invariants including active dependent records. Trash retains occurrence ID and imported identifiers; purge only when dependencies safely handled. Adjustment is explicitly non-income/non-spending and includes mandatory reason.

### 3.2 Exchange rate workflow
Rate entries effective date, source manual; suggest latest rate on/before transaction date, user confirms (date and age shown). For INR rate identity 1; for foreign currency missing rate block posted save, allow draft/pending rule. Snapshot native currency, signed native minor amount, exact rate string and converted INR signed amount; no retroactive rate updates. Foreign account balance remains native. Net worth sums included active/archived asset balance and negative liabilities using latest confirmed as-of valuation separately from historical spending rates; if any rate missing, show partial and list exclusions, not fake full total. Account balance at date = opening balance if date >= opening date + active legs through date. Current vs historical valuation dates clearly labeled.

### 3.3 Reporting formula contract
For period P with end clipped to today for activity, D = calendar days from chosen start through min(end inclusive,today); past complete periods use full days, future-only/no elapsed days show unavailable. All-time starts at first active posted nonfuture transaction date (if none, no data; note deleted entries can move start). Weekly start setting default Monday. Selected custom ranges may include future days but no future posting.

- Gross expense E = sum absolute INR legs for EXPENSE.
- Refund R = sum INR positive legs for EXPENSE_REFUND.
- Net expense N = E − R. Income I = sum INCOME legs.
- Net cashflow = I − N; excludes transfers, adjustment/openings, FX valuation changes. Not a bank reconciliation metric.
- Average daily expense = N / D (zero spending counts; show gross daily alongside when refund meaningful).
- Active-day average = E / count dates with positive gross expense, excludes zero-spend days, unavailable if denominator 0.
- Average purchase = E / number of EXPENSE headers; transfers/refunds not purchase counts.
- Rolling 7/30 = net expense over exactly 7/30 calendar dates including today / 7 or 30; flag periods predating tracking start, not silently extrapolate.
- No-spend day = no gross expense, including zero days within tracked range; no-spend streak based only since first tracking date.
- Monthly projected expense = current-month gross spending / elapsed days × days in month; refund effect shown separately; label simple pace, not forecast guarantee. Hide with <3 elapsed days or no spending history.
- Trend comparisons for current partial period compare equal elapsed days in previous period where possible; if shorter period use common duration for both and explain. Completed periods compare complete periods, indicate different lengths; percent unavailable if denominator ≤0.
- Parent categories aggregate descendants once; overall budget includes uncategorized only if future migration permits; v1 required category.
- Account filters count expense/refund/income legs in matching accounts. Transfer headers counted once for history and flow analytics; account movement leg view may show both sides, labeled. Tag grouping can overlap; do not sum category totals from tags.
- Group by date then stable identifiers, zero-fill chart dates, use ISO local dates, avoid division by zero; use rounding at presentation only for averages.
- Reports include exact period, zone, applied filters, INR currency, gross/refund/net, rounding and D.

### 3.4 Acceptance examples
With Bank opening ₹20,000, Cash opening ₹500, Card opening −₹2,000: post salary ₹5,000, grocery via bank ₹300, card purchase ₹800, bank-to-cash ₹1,000, repay card ₹1,500 from bank, refund ₹100 to bank. End balances Bank ₹22,300; Cash ₹1,500; Card −₹1,300. Gross expense ₹1,100; refund ₹100; net expense ₹1,000; income ₹5,000; net cashflow ₹4,000; net worth ₹22,500; 10 elapsed calendar dates → net daily ₹100. A USD expense of $10 with manual rate ₹83.25/USD is ₹832.50 in historical report. Later modifying rate to ₹85 does not change it. Full refund reverses precisely ₹832.50. Add tests for same-day transfers only (zero spend), no transactions, refund-only range, leap years, month boundaries, different week starts, decimal currencies (JPY/KWD), and double-click save.

## 4. Original UI system and screen inventory

### 4.1 Visual direction: “Midnight Ledger”
An edge-to-edge fintech dashboard built around strong numeric typography, rich chart motion, clear hierarchy and quick tactile controls. Original interface, no proprietary app copy. Dark background #08090C, surface #14161C, elevated #1D2028, primary text #F5F7FA, secondary #A8AFBE, emerald accent #35D99A, purple #A78BFA, amber #F7B955, danger #FF667A; light background #F6F7FA, white cards, primary #141922, darkened accents for contrast. Expense red/amber, income green, transfer blue with explicit icons and signs (never color alone). Use licensed/bundled fonts or Android system typography, tabular figures, 8dp layout grid with 4dp fine spacing, cards approx 20–24dp, 48dp touch targets, responsive compact/expanded layouts. Local artwork only; charts are central, decorative imagery not necessary. Motion 150–250ms for state, 250–400ms charts, respect system animator/reduced motion; Android haptics opt-in. Large font 200%, RTL-safe layout, TalkBack semantics and chart text/accessible tables. Verify contrast on both themes; no placeholder-only fields.

### 4.2 Navigation and screen map
Main bottom bar: Home, History, prominent central Add, Analytics, Budgets. Accounts accessible via Home account overview and Settings; shortcuts to account detail. Settings top-right; back stack restores selection/scroll. Full-screen entry on small devices; bottom sheets for filters/categories/account pickers. Lock gate wraps every route including widgets/deep links; no deep-link bypass.

| ID | Screen | Main content and actions | Requirement |
|---|---|---|---|
| S01 | First launch | Offline/no login, create first account, skip optional preferences | F01 |
| S02 | App lock | Biometric/device credential prompt, retry, system fallback | F01/F11 |
| S03 | Home | Period hero, daily average, charts, budgets, accounts, recent entries | F05 |
| S04 | Quick entry | Expense/Income/Transfer tabs; custom calculator, recent categories, Save | F02 |
| S05 | Extended entry | Date/time, merchant/method/tags, note, receipt, template | F02/F10 |
| S06 | Account picker | Native balances, archived handling, create | F03 |
| S07 | Category picker | Icons, search, subcategory, quick create | F04 |
| S08 | Transfer details | Source/destination, two amounts/FX, fee and review | F02/F03 |
| S09 | Rate editor | Currency, effective date, manual rate, valuation preview | F01/F03 |
| S10 | Transaction history | Grouped list, search, date navigation, selection | F06 |
| S11 | Filters & sort | Chips, range, all dimensions, reset/apply | F06 |
| S12 | Transaction detail | Editable metadata, native/INR, links, receipts, duplicate/refund/delete | F06 |
| S13 | Refund / adjustment | Original remaining refundable, receive account; adjustment reason | F02/F03 |
| S14 | Recently deleted | Restore, dependency info, purge with confirm | F06 |
| S15 | Accounts list | Total net worth, assets/liabilities, add/archive | F03 |
| S16 | Account detail | Signed balance, movements, card outstanding/limit | F03 |
| S17 | Create/edit account | Type, currency, opening date/balance, icon, color | F03 |
| S18 | Analytics overview | Period selector, spend/income/net, comparison, trend | F07 |
| S19 | Category analysis | Donut gross share, net/refunds, list/subcategories/drill | F07 |
| S20 | Daily averages | Net daily, gross, active-day, rolling rates, projected spend | F07 |
| S21 | Spending calendar | Heatmap, daily totals, no-spend days, drill | F07 |
| S22 | Detailed insights | Merchant/method/time/tag/fixed-variable tabs and comparative statistics | F07/F12 |
| S23 | Budget overview | Overall and category cards, remaining, warnings, progress | F08 |
| S24 | Budget editor | Scope, period/date, INR limit, threshold | F08 |
| S25 | Budget details/history | Cycles, used/remaining, contributing expenses | F08 |
| S26 | Recurring list | Upcoming, pending, paused, missed/skipped occurrences | F09 |
| S27 | Recurrence editor | Schedule, template, manual/auto, review | F09 |
| S28 | Recurrence detail | Occurrence timeline, confirm/skip/pause/edit | F09 |
| S29 | Receipt capture | Camera/import, crop/rotate, quality guidance | F10 |
| S30 | OCR review | Candidate total/date/merchant, confirm/ignore, raw text | F10 |
| S31 | Receipt viewer | Zoom, rotate, remove, evidence link | F10 |
| S32 | Category manager | Reorder/merge/archive/customise; expense/income tabs | F04 |
| S33 | Category editor | Kind, hierarchy, name/icon/color | F04 |
| S34 | Merchants/tags/methods | Manage labels and archive | F04 |
| S35 | Templates | Favorite and reuse/edit/delete | F02/F12 |
| S36 | Settings | Preferences, security, data, about | F01 |
| S37 | Appearance | Light/dark/system, AMOLED, accent, reduced motion | F01 |
| S38 | Privacy/security | Lock toggle, timeout, hidden widgets/notifications, screenshots | F01/F11 |
| S39 | Currency/preferences | Enable currencies, manual rates, zone/week start | F01 |
| S40 | Backup/export hub | Last success, manual encrypted backup, CSV/PDF | F11 |
| S41 | Backup create | Password confirm, receipt inclusion (full backup default), file picker/progress | F11 |
| S42 | Restore review | Select local file, decrypt, counts/schema, replace confirmation, result | F11 |
| S43 | CSV import wizard | File, mapping, per-row validation, duplicates, confirm | F11 |
| S44 | Report builder | Range and filters, preview, export CSV/PDF | F11 |
| S45 | Reminders | Logging, backup, budget/recurring controls | F09 |
| S46 | Data reset & about | Explicit wipe confirmation, version, licenses, privacy statement | F11 |
| S47 | Widget/shortcut entry | Private quick entry route, lock gate and masked display | F12 |

Screen states: initial loading (skeleton only when meaningful), content, empty with one relevant action, validation errors inline, failure with retry, destructive confirmation, permission denied alternatives, archived badges, save success/undo. All screens survive rotation, back navigation and process death without duplicate writes. Charts must be usable with no data and high variance. UI wireframes/prototype to be produced and approved in T02, not supplied as finished images here.

## 5. Implementation architecture

### 5.1 Stack
Kotlin, Gradle Kotlin DSL and version catalog, Compose Material 3/custom Canvas, Hilt, Coroutines/Flow, Navigation Compose, Room with encrypted SQLite adapter validated in T01/T03, DataStore for nonfinancial preferences, CameraX, Tesseract4Android candidate with bundled traineddata (subject to native-library and license verification), WorkManager for inexact local jobs, Android BiometricPrompt with device credential, Android Keystore, SAF, PdfDocument or tested offline PDF solution. Vico optional for common charts after accessibility/license validation. No remote font/image/CDN. Pin dependencies and Gradle wrapper, generate dependency/permission inventory, no Firebase, crash sink or telemetry. Java/Kotlin toolchain versions match verified AGP matrix; minimum API 30, physical-device acceptance pending. Development in Android Studio/ADB, emulator tests plus real phone.

```text
Presentation (Compose routes + UI states)
  -> ViewModels (state, intents, effects)
  -> Domain use cases (pure ledger / analytics / validation)
  -> Repository interfaces and local implementations
  -> Room DAOs + encrypted SQLite; private file store; DataStore
  -> Android adapters (Camera/OCR, biometrics, scheduler, SAF, widgets)
```

Use unidirectional state, immutable UI models, single source of truth, stable keys, lifecycle-aware Flow collection, dispatch expensive work off main thread. No network data source. Domain owns money/date/recurrence/validation. Room transactions own multi-row atomicity. No direct DAO access from screens. Error mapping distinguishes validation, storage full, permission, corrupt backup, duplicate, missing FX, conflicts. Reusable fixture clock/UUID providers. Hilt wiring may start single module with packages, evolve only as needed; proposed modular structure below.

```text
SpendLog/
  app/                         # Application, activity, DI, navigation, manifest
  core/model/                  # Money, dates, transaction/account models
  core/domain/                 # Use cases, invariants, recurrence, analytics
  core/database/               # Entities, DAOs, schema, migrations, views
  core/data/                   # Repositories, file store, DataStore
  core/designsystem/           # Theme, components, charts, keypad
  core/security/               # Lock, encryption key lifecycle, backup primitives
  core/testing/                # Fakes, fixtures, golden ledger
  feature/home/
  feature/transactions/
  feature/accounts/
  feature/analytics/
  feature/budgets/
  feature/recurring/
  feature/receipts/
  feature/settings/
  feature/backup/
  feature/widgets/
  specification/
  gradle/libs.versions.toml
  README.md
```

Module boundary may be implemented first as packages for simpler bootstrap; maintain domain independent of Android. Feature code depends on core, not other feature implementations. Use domain tests on JVM and Room/platform integration on Android. Export Room schema JSON in version control; manual migration tests every supported version. Do not enable destructive fallback.

### 5.2 Database data dictionary
The SQL in Appendix A is a runnable design/reference schema, not production Room-generated SQL. 18 tables, indexes and three read views. Room annotations/migrations must mirror constraints; expressions/partial indexes/views that Room cannot express must be installed and checked via explicit migration or equivalent supported approach. Dates ISO YYYY-MM-DD strings validated domain, instants UTC integer millis, IDs UUID text, booleans SQLite 0/1. All domain writes centralized; SQL alone cannot enforce all cross-row constraints.

| Table | Primary data | Relationships |
|---|---|---|
| currencies | ISO code, minor digit exponent, enabled | accounts, rate entries, legs |
| accounts | name/kind/currency, opening balance/date, credit limit, icon/color, archive | 1:N legs |
| categories | kind, parent, name, expense nature, icon/color, order, archive | optional self parent; transactions, budgets |
| merchants | name, archive | transactions |
| payment_methods | label, archive | transactions |
| fx_rates | currency, effective date, INR/unit decimal | historical snapshots copied into legs |
| recurring_rules | versioned template, schedule, next due, zone, auto, active | occurrences and transaction headers |
| transactions | type, category, metadata, date/zone, refund/fee links, recurrence, request key, trash/revision | 1:1–2 legs; tags/photos |
| transaction_legs | account, currency, signed native/base amounts, rate snapshot/source | header, account, currency |
| tags | unique name, color, archive | N:M join |
| transaction_tags | transaction and tag composite key | N:M relationship |
| attachments | transaction, managed relative path, MIME, size, SHA-256, OCR | transaction |
| budgets | scope/category, period/start/end, frozen week start, limit, warning, active | category optional |
| recurring_occurrences | rule + due date, status, posted transaction | unique occurrence; dedup |
| transaction_templates | versioned transaction template | domain JSON references validated on use |
| reminders | kind, linked rule/budget, time, enabled, dedup key | rules/budgets |
| import_batches | input digest, timestamp/count | rows |
| import_rows | batch+row, transaction, fingerprint | duplicate review provenance |

Views: active_ledger joins active headers and legs; account_balances aggregates native amounts and opening balance; daily_cashflow returns gross/refund/income by date. DataStore holds theme, locale, report zone, week start, lock setting/timeout, app preferences (exclude secrets). Receipt bytes and keys not stored in SQL.

**Integrity:** foreign keys enabled on every connection. Restrict parent delete except dependent join/legs/photos on explicit purge; no accounting cascade that silently loses history. Partial indexes on active dates/category, account movement and lookup dimensions. Transaction revision conflict detected using optimistic update on expected revision; reject/reload if changed by worker. Test uniqueness and intentional archive semantics. Category hierarchy depth/name normalisation validated. Rate positivity and formatting validated using BigDecimal, immutable snapshots. Enforce explicit recurrence uniqueness, validate pending vs posted IDs, JSON schema, dates and account balances within safe numeric bounds. Recompute derived totals—no mutable totals tables. Add search optimization after profiling; start with parameterized escaped LIKE plus indexed date filters, consider Room FTS only if useful, ensuring encryption and purge rules.

## 6. Privacy and local security model

Threat model: casual access to unlocked phone, copied backup, device loss, malicious/imported files, data leakage through notifications/logs/exports; rooted/compromised OS not guaranteed protection. Android sandbox plus encryption at rest. Generate random database key and receipt-file encryption keys using reviewed crypto; protect/wrap keys with Android Keystore, no raw secrets in DataStore/logs. UI lock is independent access check, not full protection against rooted device. Optional require system authentication for UI access, configurable background timeout default immediate; allow device PIN/pattern/password fallback using supported biometric authenticators, lock on background elapsed monotonic clock, protect recents/screenshot if configured. Secure screens and widget/deep link gating; disable exported components unless necessary with strict validation. Only required permissions (camera, notifications on applicable Android versions, biometric as needed), no SMS/location/contacts/storage broad access or INTERNET/ACCESS_NETWORK_STATE in merged release manifest; identify/remove transitive additions and verify functionality. No external SDK tracking; audit network side effects including library services. Disable automatic OS backup and explicitly exclude data from backup/transfer rules as defense in depth; some OEMs may still implement device transfer differently, so test and avoid absolute platform guarantees; key material is not exportable. If device key lost, offer encrypted user backup restore or explicit reset, no backdoor. No sensitive logs, clipboard, persisted thumbnails outside app; release nondebuggable. Encrypt receipt bytes individually with authenticated encryption and unique nonces; OCR text encrypted via DB. Use app-private temp files, delete on success/failure. Export files are user-managed outside app protection. Document privacy and backup behavior within Settings.

## 7. Portable backup / data exchange format

Proposed .spendlog container v1. Use reviewed library primitives; no home-grown cryptography. Authenticated envelope: magic/version, random salt, bounded KDF params, random unique nonce, encrypted payload and authentication tag; bind header via associated data. Password-derived key using documented Argon2id implementation if supported after dependency review (target starting 64 MiB, 3 passes, one lane, benchmark), or PBKDF2-HMAC-SHA256 with calibrated high cost and documented compatibility; pin exact parameters and algorithm before release; no silent weakening. AES-256-GCM with unique nonce per backup; streaming encryption/decryption implementation must authenticate complete payload before trusting/parsing data. Password never persisted or logged. Set reasonable bounds on input size/KDF memory/time; no untrusted path traversal, zip-slip, huge decompression or arbitrary executable data. Use private staging; clear failed staging. Payload manifest includes format/schema version, created timestamp, INR base, preference version, normalized JSON records keyed UUID, entry counts, receipt IDs/SHA-256 and encrypted container receipt bytes (private originals are decrypted only into protected staging as necessary); do not export literal DB/Keystore secrets. Validate checksum, referential and ledger invariants, version compatibility, counts, files. Make replacement recoverable through staged new DB/files and durable journal/recovery marker; close old DB, atomically switch managed generations on same volume, verify reload, retain old generation until confirmed; on failure re-open prior. Reinstall/new device uses new key and optional lock setup. Warn that forgotten backup password cannot be recovered. Empty/full/large/corrupt/wrong-password/future-version/interrupted-restore tests required.

CSV columns: export_version, transaction_id, type, occurred_date, occurred_at_iso, zone, source_account_id/name, destination_account_id/name (transfer), source_currency, source_amount_major, destination_currency, destination_amount_major, source_rate, destination_rate, base_source_minor, base_destination_minor, category, merchant, payment_method, description, tags, linked_original_id, linked_transfer_id. Values deterministic, quote escaping, portable decimal dot, positive magnitude + type, signed base fields. For one-leg income/refund use destination fields; adjustment signed interpretation via base and account direction. No photos in CSV; stable linkage preserved in complete export, partial filters may exclude linked rows and import must flag them. Safe export prefix dangerous leading text characters for spreadsheet rendering and document reversibility; numeric negative fields remain numeric. Import cannot substitute account/category/FX silently; guide mapping. PDF report summary and detailed pages, no chart screenshot-only evidence, include period, applied filters, page numbers, totals and date generated, handle pagination and Indian currency typography.

## 8. Nonfunctional acceptance targets

| ID | Target |
|---|---|
| N01 Offline | Fresh install airplane mode: entry, analytics, receipts/OCR, complete backup/restore and reports work; inspect merged release manifest and network traffic during tests. |
| N02 Integrity | Golden ledger exact to paise; full edit/delete/undo/restore and interrupted transaction tests; zero invalid committed states. |
| N03 Performance | On agreed mid-range test phone, 10k headers/20k legs fixture: warm entry screen p95 <250 ms, save p95 <500 ms excluding photo/OCR, common dashboard p95 <1 sec, cold start target <2.5 sec. Measure actual release build; revise if device differs. |
| N04 Scale | Stress 100k headers with indexed date/account/category queries, no OOM on pagination, import/export cancellable or safe completion. |
| N05 Accessibility | 48dp targets, large text up to 200%, contrast checks both themes, TalkBack focus/actions, non-color status, reduced motion. |
| N06 Resilience | App restart/process death, low disk, corrupted file, permission denial, rotate, time zone/week boundaries, worker retry, double tap, upgrade and restore. |
| N07 Privacy | No runtime internet permission/remote SDK, lock all entry points, encrypted database/receipt/backup, no sensitive logs; exported files warning. |
| N08 Release | Signed APK verification; update with same signing key retains DB; archive key safely offline, APK checksum and install/upgrade instructions. |

## 9. Implementation task breakdown and acceptance gates

**All tasks PLANNED.** Estimates are indicative engineering days, not promises. A phase is complete only after implementation, tests, acceptance evidence, documentation and commit; no scope marked done from scaffolding. Maintain specification/DECISIONS_AND_PROGRESS.md with task ID, status, implementation notes, command results, known issues, commit and next task. Status: PLANNED, IN_PROGRESS, BLOCKED, VERIFIED. Do not mark VERIFIED if tests not run. Each task should be a reviewable change; no destructive commands/data reset on real device without confirmation.

| Phase | Dependency | Task IDs / deliverables | Gate |
|---|---|---|---|
| T01: Baseline (1–2d) | none | T01.1 verify Android 17 test device with Android Studio/ADB, confirm minimum SDK and proposed defaults; T01.2 lock toolchain/libs/licenses; T01.3 threat model and schema review; T01.4 repository/spec/docs & Git strategy | Development decisions recorded; no unresolved blocking security/OCR feasibility |
| T02: Design (3–5d) | T01 | T02.1 design tokens/light+AMOLED; T02.2 wireframe S01–S47; T02.3 clickable flows entry→history→analytics; T02.4 empty/error/large font; T02.5 user approval | Original coherent design; amount keypad and daily-average demo approved |
| T03: Foundation (2–4d) | T01,T02 | T03.1 Gradle/module scaffold; T03.2 Compose theme/navigation/DI; T03.3 lock shell and encrypted Room feasibility; T03.4 CI/reproducible tasks; T03.5 manifest audit | APK starts offline, test smoke passes, no Internet permission, encryption prototype verified |
| T04: Ledger foundation (4–6d) | T03 | T04.1 entities/indices/views/schema v1; T04.2 money/FX/date use cases; T04.3 atomic ledger invariants & account balance; T04.4 repositories/state/seed; T04.5 Room integration/migration/golden tests | Golden scenario §3.4 and all transaction invariants exact, no destructive migration |
| T05: Expense entry & accounts (5–8d) | T04 | T05.1 account list/create/detail; T05.2 category/method/merchant/tag pickers; T05.3 calculator and form; T05.4 income/transfer/fee/FX; T05.5 refund/adjustment/edit atomicity; T05.6 templates, draft, duplicate save; T05.7 category management/merge | Cash/bank/card balances correct; no transfer double count; user can log expense offline |
| T06: History (3–4d) | T05 | T06.1 list/date grouping/pagination; T06.2 filters/search/sort; T06.3 detail and linked records; T06.4 soft-delete/undo/trash/restore/purge; T06.5 selection/bulk changes | Deleted entries excluded and undo exact; filtering and signed native/base amounts verified |
| T07: Dashboard (3–4d) | T05,T06 | T07.1 summary queries; T07.2 period hero, account and daily-average cards; T07.3 trend/recent drill-down; T07.4 comparison, no data and masking | Totals reconcile with history and period calculations |
| T08: Analytics (5–7d) | T04,T07 | T08.1 period/date engine; T08.2 gross/refund/net/categories/FX; T08.3 daily/active/rolling averages; T08.4 trends/comparison/forecast; T08.5 heatmap/merchants/methods/tags/calendar; T08.6 accessible chart drill and regression | Exact reconciliation on golden dates, zero-day/refund-only/transfer/partial-period cases |
| T09: Budgets (3–4d) | T08 | T09.1 budget cycles and uniqueness; T09.2 create/edit/detail/category rules; T09.3 calculation and warning states; T09.4 previous cycles and notification dedup | Overall/category caps correct, negative net refunds handled, overlapping scope validated |
| T10: Recurrence/reminders (3–5d) | T05,T09 | T10.1 versioned schedules and date tests; T10.2 pending/manual/auto review; T10.3 local WorkManager/launch catch-up; T10.4 alerts and permissions; T10.5 missed/retry/delete dedup | Jan31/leap year and process-kill tests; no duplicate or invalid spending post |
| T11: Receipts (3–5d) | T05 | T11.1 permission/camera/local pick; T11.2 encrypted managed file/thumbnail; T11.3 bundled OCR/candidates; T11.4 confirm/edit/view/delete; T11.5 low disk/corrupt/orphan tests | Fresh install airplane-mode OCR on example receipts; manual confirmation, no unencrypted storage leak |
| T12: Security & preferences (3–5d) | T03,T11 | T12.1 auth gate & timeout; T12.2 key/file lifecycle and lock restoration; T12.3 theme/locale/rate settings; T12.4 privacy widget/recents/export; T12.5 OS backup/manifest audit | Lock deep links and notifications tested, encrypted files and no telemetry verified |
| T13: Backup/report/import (5–8d) | T04,T08,T11,T12 | T13.1 versioned manifest+crypto envelope; T13.2 safe encrypted export; T13.3 restore staging+rollback; T13.4 CSV export/import validation/dupes; T13.5 offline PDF; T13.6 cross-device and malformed corpus tests | Full roundtrip exact including receipts; wrong password/corruption/interruption preserves data |
| T14: Power features (3–5d) | T07,T09,T12 | T14.1 home widget; T14.2 shortcut/tile; T14.3 deterministic insights/streaks; T14.4 template enhancements and accessibility | No bypass of privacy; widget and insight values reconcile |
| T15: Release verification (4–7d) | T01–T14 | T15.1 full unit/integration/UI matrix; T15.2 seed/perf/large dataset; T15.3 offline airplane/BOM/network audit; T15.4 accessibility and real device; T15.5 upgrade/restore/error path; T15.6 fix regressions & document | All N01–N08 and F01–F12 verification recorded; no critical known bug |
| T16: APK (1–2d) | T15 | T16.1 release key setup with user (no key/password in repo); T16.2 signed release APK; T16.3 verify signing/checksum/install+upgrade; T16.4 README and handover | User can install signed APK, update safely, backup data and verify offline behavior |

Total ~51–81 engineering days sequential, potentially shorter with iteration; not a delivery guarantee. First usable core after T05/T06, analytical core after T08, fully scoped release after T16. Explicitly rebaseline after T01 device/dependency checks and T02 UI review. User participation: phone Android version and screen size; approve UI; test APK and security lock; provide representative non-sensitive receipt examples; protect signing key and backup password. No purchases or paid runtime infra required.

## 10. Verification matrix and engineering workflow

| Test suite | Representative tests |
|---|---|
| JVM domain | Arithmetic/rounding/overflow; dates/time zones; rate snapshots; cross-currency transfer; refund allocation; budget; recurrence; averages; safe calculator; template validation |
| Room instrumentation | Foreign keys, transaction rollback and process restart; duplicate client_request_id; cross-row validation; optimistic edit; soft-delete/restore; indexes, FK check; migration from each shipped version |
| Compose UI | First launch, quick entry, validation, transfer, income, category, search/filter, chart drill, large-text/TalkBack, dark/light, empty and failure states |
| Security | Manifest permission audit; network monitor/airplane mode; encrypted DB & attachments; credential fallback, lock after background/deep link, screenshots/notifications, private temp cleanup |
| Backup/import | Snapshot consistency; correct/wrong password, header tampering, invalid manifest/malicious paths/oversized payload, low storage, duplicate preview, interrupted restore rollback, CSV formula defense, PDF pagination |
| Android/device | Fresh install, update APK, no destructive migration, killed process/worker retry, camera permission denied, no runtime OCR model download or SDK telemetry, actual phone performance |
| Golden reconciliation | All metrics and filters against independent hand-calculated fixture including credit-card payment, refund and non-INR rate |

Initial Gradle verification commands (adapt to real module names in T03): ./gradlew test lint assembleDebug; ./gradlew connectedDebugAndroidTest on emulator/phone; ./gradlew assembleRelease after signing config. Review merged manifest using APK analyzer / aapt; verify APK signature using apksigner; SHA-256 digest. Use adb for install/update only on approved test device; never run uninstall/wipe on real data without explicit confirmation. Keep fixtures synthetic. Build signing credentials outside Git; .gitignore local.properties, keystores, signing config secrets, real backups and receipts. Reproducible README for development plus offline APK installation and backup instructions.

## 11. Traceability / release checklist

- F01 setup/preferences → S01/S36–39 → T03/T12.
- F02 ledger → S04–09/S12–13/S35 → T04–06.
- F03 accounts → S06/S15–17 → T04–05.
- F04 category/merchant/tags → S07/S32–35 → T05.
- F05 home → S03 → T07.
- F06 history → S10–14 → T06.
- F07 analytics → S18–22 → T08.
- F08 budgets → S23–25 → T09.
- F09 recurring/reminders → S26–28/S45 → T10.
- F10 receipts → S29–31 → T11.
- F11 backup/security → S02/S38/S40–46 → T12–13.
- F12 power features → S35/S47 → T14.
- N01–N08 → T15–16.

Release requires verified gates, no outstanding critical correctness/security bugs, APK install/upgrade and backup recovery on physical phone. No production guarantee until implementation/testing is done.

## 12. Technical references and decisions requiring verification

- ML Kit terms and privacy: https://developers.google.com/ml-kit/terms — excluded from SpendLog's dependency baseline because the SDK may contact Google and send usage/performance metrics.
- Tesseract4Android: https://github.com/adaptech-cz/Tesseract4Android and Tesseract models: https://github.com/tesseract-ocr/tessdata_fast — candidate offline engine and locally packaged OCR models; check actual pinned artifact, licenses and native compatibility before adoption.
- Android application manifest: https://developer.android.com/guide/topics/manifest/application-element — backup setting has OEM-dependent device-transfer caveats on modern Android; audit exclusions.
- During T01/T03 verify the official Android documentation for supported toolchain, Room/SQL encryption integration, biometric/device credential combinations, SAF, WorkManager and target SDK before locking versions. Design choices above are proposed requirements, not assertions that libraries have already been integrated.

**Next action:** complete T01 physical device and dependency/ Git baseline gates, then begin T02 design. The starter IDE build and cached offline Gradle unit-test/debug build passed; real-device testing and Room, encryption, OCR, and UI integration are pending.

## Appendix A — SQLite reference schema

This is the full validated reference SQL, provided inline to make this plan self-contained. Implement via Room entities, migrations, and domain-service validation as specified above.

```sql
-- SpendLog v1 reference SQLite schema (not a generated Room migration).
-- Financial cross-row rules must be enforced by a single domain-service/Room transaction.
PRAGMA foreign_keys = ON;

CREATE TABLE currencies (
  code TEXT PRIMARY KEY CHECK(length(code)=3 AND code=upper(code)),
  minor_digits INTEGER NOT NULL CHECK(minor_digits BETWEEN 0 AND 4),
  enabled INTEGER NOT NULL DEFAULT 1 CHECK(enabled IN (0,1))
);
INSERT INTO currencies VALUES ('INR',2,1);

CREATE TABLE accounts (
  id TEXT PRIMARY KEY NOT NULL,
  name TEXT NOT NULL CHECK(length(trim(name))>0),
  kind TEXT NOT NULL CHECK(kind IN ('CASH','BANK','CREDIT_CARD','WALLET','OTHER_ASSET')),
  currency_code TEXT NOT NULL REFERENCES currencies(code),
  opening_balance_minor INTEGER NOT NULL DEFAULT 0,
  opening_date TEXT NOT NULL,
  credit_limit_minor INTEGER CHECK(credit_limit_minor>0),
  icon TEXT NOT NULL, color TEXT NOT NULL,
  include_in_net_worth INTEGER NOT NULL DEFAULT 1 CHECK(include_in_net_worth IN (0,1)),
  archived_at INTEGER, created_at INTEGER NOT NULL, updated_at INTEGER NOT NULL,
  CHECK(credit_limit_minor IS NULL OR kind='CREDIT_CARD')
);
CREATE TABLE categories (
  id TEXT PRIMARY KEY NOT NULL,
  parent_id TEXT REFERENCES categories(id),
  kind TEXT NOT NULL CHECK(kind IN ('EXPENSE','INCOME')),
  name TEXT NOT NULL CHECK(length(trim(name))>0),
  expense_nature TEXT CHECK(expense_nature IN ('FIXED','VARIABLE')),
  icon TEXT NOT NULL, color TEXT NOT NULL,
  sort_order INTEGER NOT NULL DEFAULT 0, archived_at INTEGER,
  created_at INTEGER NOT NULL, updated_at INTEGER NOT NULL,
  CHECK(parent_id IS NULL OR parent_id<>id),
  CHECK(kind='EXPENSE' OR expense_nature IS NULL)
);
CREATE UNIQUE INDEX category_name_unique ON categories(kind,ifnull(parent_id,''),lower(trim(name))) WHERE archived_at IS NULL;
CREATE TABLE merchants (
  id TEXT PRIMARY KEY NOT NULL,
  name TEXT NOT NULL CHECK(length(trim(name))>0),
  archived_at INTEGER, created_at INTEGER NOT NULL
);
CREATE TABLE payment_methods (
  id TEXT PRIMARY KEY NOT NULL, name TEXT NOT NULL UNIQUE,
  archived_at INTEGER
);
CREATE TABLE fx_rates (
  id TEXT PRIMARY KEY NOT NULL,
  currency_code TEXT NOT NULL REFERENCES currencies(code) CHECK(currency_code<>'INR'),
  effective_date TEXT NOT NULL,
  inr_per_unit TEXT NOT NULL, -- canonical positive decimal, validated in domain
  created_at INTEGER NOT NULL,
  UNIQUE(currency_code,effective_date)
);
CREATE TABLE recurring_rules (
  id TEXT PRIMARY KEY NOT NULL,
  name TEXT NOT NULL, template_json TEXT NOT NULL, template_version INTEGER NOT NULL DEFAULT 1,
  frequency TEXT NOT NULL CHECK(frequency IN ('DAILY','WEEKLY','MONTHLY','YEARLY')),
  interval_count INTEGER NOT NULL CHECK(interval_count>0),
  anchor_date TEXT NOT NULL, next_due_date TEXT NOT NULL, end_date TEXT,
  zone_id TEXT NOT NULL,
  auto_post INTEGER NOT NULL DEFAULT 0 CHECK(auto_post IN (0,1)),
  active INTEGER NOT NULL DEFAULT 1 CHECK(active IN (0,1)),
  archived_at INTEGER, created_at INTEGER NOT NULL, updated_at INTEGER NOT NULL
);
CREATE TABLE transactions (
  id TEXT PRIMARY KEY NOT NULL,
  kind TEXT NOT NULL CHECK(kind IN ('EXPENSE','INCOME','TRANSFER','EXPENSE_REFUND','ADJUSTMENT')),
  category_id TEXT REFERENCES categories(id),
  merchant_id TEXT REFERENCES merchants(id),
  payment_method_id TEXT REFERENCES payment_methods(id),
  description TEXT NOT NULL DEFAULT '',
  occurred_date TEXT NOT NULL, occurred_at INTEGER NOT NULL, zone_id TEXT NOT NULL,
  original_transaction_id TEXT REFERENCES transactions(id),
  linked_transfer_id TEXT REFERENCES transactions(id),
  recurring_rule_id TEXT REFERENCES recurring_rules(id),
  occurrence_date TEXT,
  client_request_id TEXT NOT NULL UNIQUE,
  deleted_at INTEGER, created_at INTEGER NOT NULL, updated_at INTEGER NOT NULL,
  revision INTEGER NOT NULL DEFAULT 1 CHECK(revision>=1),
  CHECK((kind IN ('EXPENSE','EXPENSE_REFUND','INCOME') AND category_id IS NOT NULL)
      OR (kind IN ('TRANSFER','ADJUSTMENT') AND category_id IS NULL)),
  CHECK((kind='EXPENSE_REFUND' AND original_transaction_id IS NOT NULL)
      OR (kind<>'EXPENSE_REFUND' AND original_transaction_id IS NULL)),
  CHECK(linked_transfer_id IS NULL OR kind='EXPENSE'),
  CHECK((recurring_rule_id IS NULL)=(occurrence_date IS NULL)),
  CHECK(original_transaction_id IS NULL OR original_transaction_id<>id),
  CHECK(linked_transfer_id IS NULL OR linked_transfer_id<>id)
);
CREATE UNIQUE INDEX recurrence_once ON transactions(recurring_rule_id,occurrence_date) WHERE recurring_rule_id IS NOT NULL;
CREATE INDEX txn_active_date ON transactions(occurred_date,occurred_at) WHERE deleted_at IS NULL;
CREATE INDEX txn_category_date ON transactions(category_id,occurred_date) WHERE deleted_at IS NULL;
CREATE INDEX txn_merchant ON transactions(merchant_id);
CREATE INDEX txn_payment_method ON transactions(payment_method_id);
CREATE INDEX txn_original ON transactions(original_transaction_id);
CREATE INDEX txn_linked_transfer ON transactions(linked_transfer_id);

CREATE TABLE transaction_legs (
  id TEXT PRIMARY KEY NOT NULL,
  transaction_id TEXT NOT NULL REFERENCES transactions(id) ON DELETE CASCADE,
  account_id TEXT NOT NULL REFERENCES accounts(id),
  currency_code TEXT NOT NULL REFERENCES currencies(code),
  amount_minor INTEGER NOT NULL CHECK(amount_minor<>0 AND amount_minor BETWEEN -9000000000000000 AND 9000000000000000),
  base_amount_minor INTEGER NOT NULL CHECK(base_amount_minor BETWEEN -9000000000000000 AND 9000000000000000),
  rate_snapshot TEXT NOT NULL, -- INR per one major unit; '1' for INR
  rate_source TEXT NOT NULL CHECK(rate_source IN ('IDENTITY','MANUAL','SAVED')),
  CHECK((amount_minor>0 AND base_amount_minor>=0) OR (amount_minor<0 AND base_amount_minor<=0)),
  CHECK(currency_code<>'INR' OR (amount_minor=base_amount_minor AND rate_snapshot='1' AND rate_source='IDENTITY')),
  UNIQUE(transaction_id,account_id)
);
CREATE INDEX legs_account ON transaction_legs(account_id,transaction_id);

CREATE TABLE tags (
  id TEXT PRIMARY KEY NOT NULL, name TEXT NOT NULL COLLATE NOCASE UNIQUE,
  color TEXT NOT NULL, created_at INTEGER NOT NULL, archived_at INTEGER
);
CREATE TABLE transaction_tags (
  transaction_id TEXT NOT NULL REFERENCES transactions(id) ON DELETE CASCADE,
  tag_id TEXT NOT NULL REFERENCES tags(id),
  PRIMARY KEY(transaction_id,tag_id)
);
CREATE INDEX transaction_tags_reverse ON transaction_tags(tag_id,transaction_id);

CREATE TABLE attachments (
  id TEXT PRIMARY KEY NOT NULL,
  transaction_id TEXT NOT NULL REFERENCES transactions(id) ON DELETE CASCADE,
  relative_path TEXT NOT NULL UNIQUE, mime_type TEXT NOT NULL,
  size_bytes INTEGER NOT NULL CHECK(size_bytes>0),
  sha256 TEXT NOT NULL CHECK(length(sha256)=64),
  ocr_text TEXT, created_at INTEGER NOT NULL
);
CREATE INDEX attachments_transaction ON attachments(transaction_id);

CREATE TABLE budgets (
  id TEXT PRIMARY KEY NOT NULL,
  name TEXT NOT NULL, category_id TEXT REFERENCES categories(id),
  period TEXT NOT NULL CHECK(period IN ('WEEKLY','MONTHLY','YEARLY','CUSTOM')),
  start_date TEXT NOT NULL, end_date TEXT, week_start INTEGER NOT NULL DEFAULT 1 CHECK(week_start BETWEEN 1 AND 7),
  limit_minor INTEGER NOT NULL CHECK(limit_minor>0),
  warning_percent INTEGER NOT NULL DEFAULT 80 CHECK(warning_percent BETWEEN 1 AND 100),
  active INTEGER NOT NULL DEFAULT 1 CHECK(active IN (0,1)),
  archived_at INTEGER, created_at INTEGER NOT NULL, updated_at INTEGER NOT NULL,
  CHECK(period<>'CUSTOM' OR end_date IS NOT NULL),
  CHECK(end_date IS NULL OR end_date>=start_date)
);
CREATE INDEX budget_category ON budgets(category_id,period,start_date);

CREATE TABLE recurring_occurrences (
  rule_id TEXT NOT NULL REFERENCES recurring_rules(id),
  due_date TEXT NOT NULL,
  status TEXT NOT NULL CHECK(status IN ('PENDING','POSTED','SKIPPED')),
  transaction_id TEXT UNIQUE REFERENCES transactions(id),
  PRIMARY KEY(rule_id,due_date),
  CHECK((status='POSTED')=(transaction_id IS NOT NULL))
);

CREATE TABLE transaction_templates (
  id TEXT PRIMARY KEY NOT NULL, name TEXT NOT NULL,
  template_json TEXT NOT NULL, template_version INTEGER NOT NULL DEFAULT 1,
  created_at INTEGER NOT NULL, updated_at INTEGER NOT NULL
);
CREATE TABLE reminders (
  id TEXT PRIMARY KEY NOT NULL,
  kind TEXT NOT NULL CHECK(kind IN ('LOG_EXPENSE','BACKUP','RECURRING','BUDGET')),
  recurring_rule_id TEXT REFERENCES recurring_rules(id),
  budget_id TEXT REFERENCES budgets(id),
  local_time TEXT,
  enabled INTEGER NOT NULL DEFAULT 1 CHECK(enabled IN (0,1)),
  last_notified_key TEXT, created_at INTEGER NOT NULL,
  CHECK(kind<>'RECURRING' OR recurring_rule_id IS NOT NULL),
  CHECK(kind<>'BUDGET' OR budget_id IS NOT NULL)
);
CREATE TABLE import_batches (
  id TEXT PRIMARY KEY NOT NULL, file_sha256 TEXT NOT NULL,
  imported_at INTEGER NOT NULL, accepted_count INTEGER NOT NULL CHECK(accepted_count>=0)
);
CREATE TABLE import_rows (
  batch_id TEXT NOT NULL REFERENCES import_batches(id),
  row_number INTEGER NOT NULL CHECK(row_number>0),
  transaction_id TEXT NOT NULL UNIQUE REFERENCES transactions(id),
  row_fingerprint TEXT NOT NULL,
  PRIMARY KEY(batch_id,row_number)
);
CREATE INDEX import_fingerprint ON import_rows(row_fingerprint);

-- Active rows only. Opening balances are not transactions or income.
CREATE VIEW active_ledger AS
SELECT t.id AS transaction_id,t.kind,t.category_id,t.merchant_id,t.payment_method_id,
       t.occurred_date,t.occurred_at,l.account_id,l.currency_code,
       l.amount_minor,l.base_amount_minor
FROM transactions t JOIN transaction_legs l ON t.id=l.transaction_id
WHERE t.deleted_at IS NULL;

CREATE VIEW account_balances AS
SELECT a.id AS account_id,a.currency_code,
       a.opening_balance_minor+coalesce(sum(l.amount_minor),0) AS balance_minor
FROM accounts a LEFT JOIN active_ledger l ON l.account_id=a.id
GROUP BY a.id,a.currency_code,a.opening_balance_minor;

CREATE VIEW daily_cashflow AS
SELECT occurred_date,
       sum(CASE WHEN kind='EXPENSE' THEN -base_amount_minor ELSE 0 END) AS gross_expense_minor,
       sum(CASE WHEN kind='EXPENSE_REFUND' THEN base_amount_minor ELSE 0 END) AS refund_minor,
       sum(CASE WHEN kind='INCOME' THEN base_amount_minor ELSE 0 END) AS income_minor
FROM active_ledger GROUP BY occurred_date;
```
