'use strict';
const Portals=(()=>{
    function coordinate(raw,limit=30000000) {
        if(!/^-?\d+$/.test(String(raw)) || Math.abs(Number(raw))>limit) throw Error('Invalid block coordinate: '+String(raw).slice(0,25));
        return Number(raw);
    }
    function parse(text) {
        if(text.length>50000) throw Error('Use up to 50,000 characters.');
        const portals=[], names=new Set();
        for(const [idx,line] of text.split(/\r?\n/).entries()) {
            if(!line.trim() || line.trim().startsWith('#')) continue;
            const cells=line.split(',').map(s=>s.trim());
            const [name,d,x,y,z]=cells;
            if(cells.length!==5 || !name || name.length>55 || !/^[ON]$/i.test(d)) {
                throw Error('Line '+(idx+1)+' needs a name, O or N, X, Y and Z.');
            }
            if(names.has(name)) throw Error('Use unique names. Duplicate: '+name);
            names.add(name);
            portals.push({name,d:d.toUpperCase(),x:coordinate(x),y:coordinate(y,4096),z:coordinate(z)});
        }
        if(!portals.length || portals.length>250) throw Error('Enter between 1 and 250 portal points.');
        return portals;
    }
    function target(p) {
        const nether=p.d==='O';
        const k=nether?1/8:8;
        return {d:nether?'N':'O',x:Math.floor(p.x*k),y:p.y,z:Math.floor(p.z*k),radius:nether?16:128};
    }
    function search(p,points) {
        const t=target(p), list=[];
        for(const candidate of points) {
            if(candidate.d!==t.d) continue;
            const dx=candidate.x-t.x,dy=candidate.y-t.y,dz=candidate.z-t.z;
            if(Math.abs(dx)>t.radius||Math.abs(dz)>t.radius) continue;
            list.push({point:candidate,sq:dx*dx+dy*dy+dz*dz,dx,dy,dz});
        }
        list.sort((a,b)=>a.sq-b.sq || a.point.y-b.point.y || a.point.name.localeCompare(b.point.name));
        const tied=list.length>1 && list[0].sq===list[1].sq;
        return {start:p,t,list,tied,exit:list.length && !tied?list[0].point:null};
    }
    function audit(points) {
        const routes=points.map(p=>search(p,points));
        const index=new Map(routes.map(r=>[r.start.name,r]));
        return routes.map(r=>{
            const back=r.exit?index.get(r.exit.name):null;
            let state='Round trip';
            if(r.tied) state='Tied exit';
            else if(!r.exit) state='No exit';
            else if(back.tied) state='Tied return';
            else if(!back.exit) state='No return';
            else if(back.exit.name!==r.start.name) state='One way';
            return {...r,state,back:back?.exit?.name||null};
        });
    }
    function relocate(points,name,x,y,z) {
        if(!points.some(p=>p.name===name)) throw Error('Select a portal to move.');
        const after=points.map(p=>p.name===name?{...p,x:coordinate(x),y:coordinate(y,4096),z:coordinate(z)}:p);
        const before=audit(points);
        const next=audit(after);
        const changes=[];
        next.forEach((r,i)=>{
            const prev=before[i];
            if(prev.state!==r.state || prev.exit?.name!==r.exit?.name || prev.back!==r.back) {
                changes.push([r.start.name,prev.exit?.name||'—',r.exit?.name||'—',prev.state,r.state,prev.back||'—',r.back||'—']);
            }
        });
        return {after,changes,next};
    }
    function format(points) {
        return points.map(p=>[p.name,p.d,p.x,p.y,p.z].join(',')).join('\n');
    }
    return {parse,target,search,audit,relocate,format};
})();
if(typeof module!=='undefined') module.exports=Portals;
