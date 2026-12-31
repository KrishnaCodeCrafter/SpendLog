/* SpendLog T02: dependency-free prototype behavior and rendering smoke test.
 * Node's vm and a minimal DOM stub exercise the actual prototype JS.
 * This is not a browser/layout/a11y test or production ledger test.
 * Run: node specification/design/prototype.test.cjs
 */
const fs = require('node:fs');
const path = require('node:path');
const vm = require('node:vm');
const assert = require('node:assert/strict');
const html = fs.readFileSync(path.join(__dirname,'prototype.html'),'utf8');
const source = html.split('<script>')[1].split('</script>')[0];
const nodes = new Map();
function node(key) {
  if (!nodes.has(key)) nodes.set(key,{
    innerHTML:'', textContent:'', value:'', className:'', scrollTop:0,
    style:{setProperty(){}}, classList:{toggle(){}}, addEventListener(){},
    querySelector(){return null},
  });
  return nodes.get(key);
}
const document = {querySelector:node,querySelectorAll(){return[]},addEventListener(){}};
const context = vm.createContext({document,structuredClone,console});
vm.runInContext(source,context);
const run = s=>vm.runInContext(s,context);
const check=(label,fn)=>{fn();console.log('PASS '+label)};
check('47 distinct review routes render',()=>{
  assert.equal(run('inventory.length'),47);
  assert.equal(run('new Set(inventory.map(x=>x[0])).size'),47);
  for(const id of run('inventory.map(x=>x[0])')){
    run('nav('+JSON.stringify(id)+')');
    assert.ok(node('#phone').innerHTML.includes('app-content'),id);
    assert.ok(node('#review-title').textContent.startsWith(id),id);
    assert.ok(!node('#phone').innerHTML.includes('NaN'),id);
  }
});
check('calendar/date and golden ledger reconcile',()=>{
  assert.equal(run('windowFor("Month",0).days'),31);
  assert.equal(run('windowFor("Week",0).days'),4);
  assert.equal(run('stats(tx).n'),100000);
  assert.equal(run('stats(tx).i'),500000);
  assert.equal(run('stats(tx).e'),110000);
  assert.equal(run('stats(tx).r'),10000);
  assert.equal(run('balance(accounts[0])'),2230000);
  assert.equal(run('balance(accounts[1])'),150000);
  assert.equal(run('balance(accounts[2])'),-130000);
});
check('calculator supports precedence and rejects invalid division',()=>{
  assert.equal(run('evaluate("200+50")'),250);
  assert.equal(run('evaluate("(12+3)*4")'),60);
  assert.throws(()=>run('evaluate("5/0")'),/divide by zero/);
  assert.throws(()=>run('evaluate("5+")'),/Incomplete/);
});
check('quick entry -> history -> analytics -> daily average',()=>{
  run('goAdd(); for(const k of ["2","0","0","+","5","0","="]) key(k); note="Prototype lunch"; action("save")');
  assert.equal(run('page'),'S10');
  assert.match(node('#phone').innerHTML,/Prototype lunch/);
  assert.equal(run('stats(tx).n'),125000);
  run('nav("S18")');
  assert.match(node('#phone').innerHTML,/₹1,250\.00/);
  run('nav("S20")');
  assert.equal(run('money(stats(records(windowFor())).n/windowFor().days)'),'₹40.32');
  run('action("period:Week")');
  assert.equal(run('money(stats(records(windowFor())).n/windowFor().days)'),'₹37.50');
  run('action("period:Month")');
});
check('income updates income not spending; transfer changes balances not spending',()=>{
  run('goAdd(); action("mode:Income"); expression="500"; note="Demo income"; action("save");');
  assert.equal(run('stats(tx).n'),125000);
  assert.equal(run('stats(tx).i'),550000);
  const before = run('balance(accounts[1])');
  run('goAdd(); action("mode:Transfer"); expression="100"; action("save");');
  assert.equal(run('balance(accounts[1])'),before+10000);
  assert.equal(run('stats(tx).n'),125000);
  run('goAdd(); action("mode:Transfer"); expression="100"; toAccount=account; action("save");');
  assert.equal(run('page'),'S04');
  assert.match(node('#phone').innerHTML,/different accounts/);
});
check('drill-down and delete/restore maintain totals',()=>{
  run('nav("S19"); action("categorydrill:Shopping")');
  assert.equal(run('historyCategory'),'Shopping');
  assert.match(node('#phone').innerHTML,/Work essentials/);
  assert.ok(!node('#phone').innerHTML.includes('Prototype lunch'));
  run('action("delete:3")');
  assert.equal(run('stats(tx).n'),45000);
  run('nav("S14"); action("restore:3")');
  assert.equal(run('stats(tx).n'),125000);
});
check('theme, large font, empty/error and reset render',()=>{
  run('nav("S03"); action("theme:light"); action("font")');
  assert.match(node('#phone').className,/light large/);
  run('action("empty")');assert.match(node('#phone').innerHTML,/No data/);
  run('action("errorstate")');assert.match(node('#phone').innerHTML,/Could not load spending/);
  run('action("normal")');assert.match(node('#phone').innerHTML,/Net spending/);
});
check('no linked external resources, network API, or persistence',()=>{
  assert.ok(!/<(?:script|link|img)[^>]+(?:src|href)=["'](?:https?:|\/\/)/i.test(html));
  assert.ok(!/\b(fetch|XMLHttpRequest|WebSocket|sendBeacon|localStorage|sessionStorage|indexedDB)\b/.test(source));
});
console.log('All prototype behavior checks passed.');
