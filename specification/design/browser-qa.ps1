# Offline browser smoke test for the T02 design-only prototype.
# Run from PowerShell: .\specification\design\browser-qa.ps1
# Requires Microsoft Edge; creates temporary files under ignored app/build/design-review.
$ErrorActionPreference = 'Stop'
$root = Split-Path (Split-Path $PSScriptRoot -Parent) -Parent
$edge = Join-Path ${env:ProgramFiles(x86)} 'Microsoft\Edge\Application\msedge.exe'
if (-not (Test-Path $edge)) { throw 'Microsoft Edge executable not found.' }
$dir = Join-Path $root 'app\build\design-review'
New-Item -ItemType Directory -Force $dir | Out-Null
$src = Get-Content (Join-Path $PSScriptRoot 'prototype.html') -Raw -Encoding UTF8
$qa = @'
<script>
try {
 const q=s=>document.querySelector(s), click=s=>q(s).click(), checks=[];
 const ok=(name,condition)=>{if(!condition)throw new Error(name);checks.push(name)};
 ok("47 screen options",q("#screen-select").options.length===47);
 for(const item of inventory){nav(item[0]);ok("route "+item[0],q("#phone .screen").scrollWidth<=q("#phone .screen").clientWidth+2)}
 nav("S03");ok("golden net",q(".hero-amount").textContent==="\u20b91,000.00");
 goAdd();ok("footer does not overlap scrolling entry",q(".entryfooter").getBoundingClientRect().top>=q(".screen").getBoundingClientRect().bottom-1);ok("review shell fits viewport",document.documentElement.scrollWidth<=window.innerWidth+2);
 ok("keypad visible before optional notes",q(".keypad").getBoundingClientRect().top<q("[data-field=note]").getBoundingClientRect().top);
 for(const k of ["2","0","0","+","5","0","="])click('[data-action="key:'+k+'"]');
 ok("calculator",q(".entry-amount strong").textContent==="\u20b9250.00");note="Browser smoke lunch";click('[data-action="save"]');
 ok("history after save",q("#phone").textContent.includes("Browser smoke lunch"));
 nav("S18");ok("analytics",q(".hero-amount").textContent==="\u20b91,250.00");
 nav("S20");ok("daily average",q(".hero-amount").textContent==="\u20b940.32");
 action("theme:light");action("font");ok("large light horizontal fit",q("#phone .screen").scrollWidth<=q("#phone .screen").clientWidth+2);
 const result=document.createElement("pre");result.id="browserqa";result.textContent="BROWSER QA PASS "+checks.length+" checks";document.body.append(result)
} catch(e){const result=document.createElement("pre");result.id="browserqa";result.textContent="BROWSER QA FAIL "+e.message;document.body.append(result)}
</script>
'@
$test = Join-Path $dir 'browser-qa.html'
$output = Join-Path $dir 'browser-qa-output.html'
$stderr = Join-Path $dir 'browser-qa.log'
$profile = Join-Path $dir ('edge-test-' + [guid]::NewGuid().ToString())
Set-Content -Path $test -Value $src.Replace('</body>',($qa+'</body>')) -Encoding UTF8
$process = Start-Process -FilePath $edge -ArgumentList @('--headless=new','--disable-gpu','--disable-background-networking','--no-first-run','--window-size=540,1000',('--user-data-dir='+$profile),'--dump-dom',([uri]$test).AbsoluteUri) -Wait -PassThru -RedirectStandardOutput $output -RedirectStandardError $stderr
$result = [regex]::Match((Get-Content $output -Raw -Encoding UTF8),'<pre id="browserqa">([^<]*)</pre>')
if (-not $result.Success) { throw "Browser did not produce test marker (exit $($process.ExitCode)); inspect $stderr." }
Write-Output $result.Groups[1].Value
if ($result.Groups[1].Value -notlike 'BROWSER QA PASS*') { exit 1 }
exit 0
