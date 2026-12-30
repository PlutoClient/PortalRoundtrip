package dev.plutoclient.portalroundtrip;

import java.util.*;
import java.util.stream.Collectors;

final class Core {
    record Point(String name, String dim, int x, int y, int z) {
        Point {
            if (name.isBlank() || name.length()>42 || name.contains(",") || name.startsWith("#")
                    || name.chars().anyMatch(Character::isISOControl))
                throw new IllegalArgumentException("Give each portal a short, unique name.");
            if (!dim.equals("O") && !dim.equals("N")) throw new IllegalArgumentException("Use O or N.");
            if (Math.abs((long)x)>30000000 || Math.abs((long)z)>30000000 || Math.abs((long)y)>4096)
                throw new IllegalArgumentException("Coordinate out of range.");
        }
        String line() { return name+","+dim+","+x+","+y+","+z; }
        String xyz() { return x+" "+y+" "+z; }
    }
    record Candidate(Point point, long squared) {}
    record Route(Point source, int tx, int tz, List<Candidate> choices) {
        boolean tied() { return choices.size()>1 && choices.get(0).squared==choices.get(1).squared; }
        Point exit() { return choices.isEmpty() || tied()?null:choices.getFirst().point; }
        String label() { return tied()?"Tie":exit()==null?"No exit":exit().name; }
    }
    static Point parse(String line) {
        String[] a=line.strip().split("\\s*,\\s*",-1);
        if (a.length!=5) throw new IllegalArgumentException("Use Name,O or N,X,Y,Z");
        return new Point(a[0],a[1].toUpperCase(Locale.ROOT),Integer.parseInt(a[2]),
                Integer.parseInt(a[3]),Integer.parseInt(a[4]));
    }
    static List<Point> read(String text) {
        var points=new LinkedHashMap<String,Point>();
        for (String s:text.lines().toList()) {
            if (s.isBlank() || s.strip().startsWith("#")) continue;
            Point p=parse(s);
            if (points.put(p.name,p)!=null) throw new IllegalArgumentException("Duplicate: "+p.name);
            if (points.size()>250) throw new IllegalArgumentException("Maximum 250 portals.");
        }
        if (points.isEmpty()) throw new IllegalArgumentException("No portals found.");
        return List.copyOf(points.values());
    }
    static List<Point> upsert(List<Point> points,Point p) {
        var copy=new ArrayList<>(points);
        copy.removeIf(other->other.name.equals(p.name));
        if (copy.size()>=250) throw new IllegalArgumentException("Maximum 250 portals.");
        copy.add(p);
        return List.copyOf(copy);
    }
    static Map<Point,Route> audit(List<Point> points) {
        var routes=new LinkedHashMap<Point,Route>();
        for (Point p:points) {
            boolean out=p.dim.equals("O");
            int x=out?Math.floorDiv(p.x,8):p.x*8, z=out?Math.floorDiv(p.z,8):p.z*8;
            int radius=out?16:128;
            var options=new ArrayList<Candidate>();
            for (Point other:points) {
                if (p.dim.equals(other.dim)) continue;
                long dx=other.x-x, dy=other.y-p.y, dz=other.z-z;
                if (Math.abs(dx)<=radius && Math.abs(dz)<=radius)
                    options.add(new Candidate(other,dx*dx+dy*dy+dz*dz));
            }
            options.sort(Comparator.comparingLong(Candidate::squared));
            routes.put(p,new Route(p,x,z,List.copyOf(options)));
        }
        return routes;
    }
    static String result(Route r,Map<Point,Route> routes) {
        if (r.exit()==null) return r.label();
        Route back=routes.get(r.exit());
        if (back.tied()) return "Return tied";
        if (back.exit()==null) return "No return";
        return r.source.equals(back.exit())?"Round trip":"Returns to "+back.exit().name;
    }
    static String write(List<Point> points) {
        return points.stream().map(Point::line).collect(Collectors.joining("\n"));
    }
}
