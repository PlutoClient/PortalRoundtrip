package dev.plutoclient.portalroundtrip;

import java.nio.file.Path;
import java.nio.charset.StandardCharsets;
import java.util.*;
import net.minecraft.world.World;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;
import static dev.plutoclient.portalroundtrip.Core.*;

public final class Tool extends Panel {
    List<Point> points=List.of(), previous;
    Map<Point,Route> routes=Map.of();
    Point selected;
    boolean example=true;
    public Tool() { super("Name,O or N,X,Y,Z   /   Click a route to edit. Drop a .txt list to import.","Home,O,0,72,0"); }
    @Override void start() {
        load(read("Home,O,0,72,0\nFarm,O,80,72,0\nHub,N,0,72,0\nRoof,N,10,120,0"));
        info("Example network. Here fills your position. Add starts a fresh network.");
    }
    @Override void controls() {
        action("Here",6,this::here);
        action("Preview",6,()->edit(false));
        action("Add / set",6,()->edit(true));
        action("Remove",6,()->{
            Point p=parse(input());
            require(points.stream().anyMatch(q->q.name().equals(p.name())),"Choose an existing point.");
            previous=points;
            example=false;
            load(points.stream().filter(q->!q.name().equals(p.name())).toList());
        });
        action("Undo",6,()->{
            require(previous!=null,"No previous edit.");
            List<Point> prior=previous;
            previous=null;
            load(prior);
        });
        action("Save",6,this::export);
    }
    void here() {
        require(client.player!=null && client.world!=null,"Join a world first.");
        var key=client.world.getRegistryKey();
        require(key==World.OVERWORLD || key==World.NETHER,"Use an Overworld or Nether position.");
        var pos=client.player.getBlockPos();
        input("Point"+(points.size()+1)+","+(key==World.NETHER?"N":"O")+","+pos.getX()+","+pos.getY()+","+pos.getZ());
        info("Edit the name and press Add / set. The list is shared across worlds.");
    }
    @Override void enter() { edit(true); }
    void edit(boolean commit) {
        Point p=parse(input());
        boolean fresh=example && points.stream().noneMatch(q->q.name().equals(p.name()));
        List<Point> next=upsert(fresh?List.of():points,p);
        if (!commit) {
            var future=audit(next);
            reset("Preview only   /   Add to apply, click a row to return");
            for (var r:future.values()) {
                Route old=routes.entrySet().stream().filter(e->e.getKey().name().equals(r.source().name()))
                        .map(Map.Entry::getValue).findFirst().orElse(null);
                String before=old==null?"New":old.label()+" / "+result(old,routes);
                String after=r.label()+" / "+result(r,future);
                if (!before.equals(after)) lines.add(r.source().name()+": "+before+" -> "+after);
            }
            if (lines.isEmpty()) lines.add("No route changes");
            selected=null;
            info("Preview uses point positions. Exact ties require a game check.");
            return;
        }
        previous=points;
        example=false;
        load(next);
        select(p);
    }
    void load(List<Point> data) {
        points=data;
        routes=audit(points);
        reset((example?"Example   /   ":"")+points.size()+" portals   /   Entrance > Exit > Return");
        for (Route r:routes.values()) lines.add(r.source().name()+" > "+r.label()+"  |  "+result(r,routes));
        selected=null;
        if (!points.isEmpty()) select(points.getFirst());
    }
    void select(Point p) {
        selected=p;
        input(p.line());
        Route r=routes.get(p);
        info("Target "+r.tx()+" "+p.y()+" "+r.tz()+"   /   "+r.choices().size()+" nearby   /   "+result(r,routes));
    }
    @Override void onRow(int i) {
        if (selected==null) load(points);
        else select(points.get(i));
    }
    @Override int diagramSize() { return selected==null?0:180; }
    @Override int rowColor(int i) { return selected!=null && points.get(i).equals(selected)?ACCENT:INK; }
    @Override void paint(DrawContext c,int x,int y,int s,int mx,int my) {
        var r=routes.get(selected);
        int radius=selected.dim().equals("O")?16:128;
        c.fill(x,y,x+s,y+s,0xff080f1c);
        for(int i=1;i<8;i++){
            int k=s*i/8, color=i==4?0xff647899:0xff203147;
            c.fill(x+k,y,x+k+1,y+s,color);
            c.fill(x,y+k,x+s,y+k+1,color);
        }
        for (var choice:r.choices().reversed()) {
            Point q=choice.point();
            int a=x+s/2+(q.x()-r.tx())*(s/2-6)/radius;
            int b=y+s/2+(q.z()-r.tz())*(s/2-6)/radius;
            c.fill(a-3,b-3,a+4,b+4,q.equals(r.exit())?0xff78e6ac:ACCENT);
            if(Math.abs(mx-a)<6 && Math.abs(my-b)<6)
                setTooltip(Text.literal(q.name()+"  "+q.xyz()+"  "+Math.round(Math.sqrt(choice.squared()))+" blocks"));
        }
    }
    @Override void dropped(List<Path> paths) {
        job("Reading points",()->read(readSmall(paths.getFirst())),data->{
            previous=points; example=false; load(data);
        });
    }
    void export() {
        require(!points.isEmpty(),"Add portals first.");
        StringBuilder out=new StringBuilder(write(points)).append("\n# Audit: entrance > exit / result\n");
        for (Route r:routes.values()) out.append("# ").append(r.source().name()).append(" > ")
                .append(r.label()).append(" / ").append(result(r,routes)).append('\n');
        save(timed("portals","txt"),()->out.toString().getBytes(StandardCharsets.UTF_8));
    }
}
