const test=require('node:test'),assert=require('node:assert/strict');
const {parse,target,search,audit,relocate,format}=require('./engine.js');
test('negative coordinates floor down and height stays constant',()=>{
    assert.deepEqual(target(parse('A,O,-1,80,-17')[0]),{d:'N',x:-1,y:80,z:-3,radius:16});
    assert.equal(target(parse('B,N,-2,7,-2')[0]).x,-16);
});
test('use a square with inclusive corners and no Y cutoff',()=>{
    const ps=parse('A,O,0,80,0\nB,N,16,0,16\nC,N,17,80,0');
    const r=search(ps[0],ps);
    assert.equal(r.list.length,1);
    assert.equal(r.exit.name,'B');
    assert.equal(audit(ps)[1].state,'Round trip');
});
test('height changes the winner',()=>{
    const points=parse('A,O,0,80,0\nB,N,0,128,0\nC,N,10,80,0');
    assert.equal(search(points[0],points).exit.name,'C');
});
test('ties are explicit in both directions',()=>{
    const result=audit(parse('A,O,0,80,0\nB,N,-1,80,0\nC,N,1,80,0'));
    assert.equal(result[0].state,'Tied exit');
    assert.equal(result[2].state,'Tied return');
});
test('moving a competing exit fixes a one-way entrance without mutating input',()=>{
    const p=parse('Base,O,0,64,0\nFarm,O,80,64,0\nHub,N,0,64,0\nRoof,N,10,120,0');
    assert.equal(audit(p)[1].state,'One way');
    const preview=relocate(p,'Roof',10,64,0);
    assert.equal(preview.next[1].state,'Round trip');
    assert.equal(p[3].y,120);
    assert.deepEqual(parse(format(preview.after)),preview.after);
    assert.ok(preview.changes.length);
});
test('missing exits, duplicates and invalid dimensions',()=>{
    assert.equal(audit(parse('A,O,0,64,0'))[0].state,'No exit');
    assert.throws(()=>parse('A,O,0,64,0\nA,N,0,64,0'));
    assert.throws(()=>parse('A,X,0,64,0'));
});
