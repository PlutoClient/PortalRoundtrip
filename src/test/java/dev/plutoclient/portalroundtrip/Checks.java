package dev.plutoclient.portalroundtrip;

import static dev.plutoclient.portalroundtrip.Core.*;

public class Checks {
    public static void main(String[] args) {
        var points=read("Home,O,0,64,0\nFarm,O,80,64,0\nHub,N,0,64,0\nRoof,N,10,120,0");
        var r=audit(points);
        assert result(r.get(points.get(1)),r).equals("Returns to Home");
        var next=audit(upsert(points,parse("Roof,N,10,64,0")));
        assert result(next.get(points.get(1)),next).equals("Round trip");
        var negative=audit(read("A,O,-1,72,-17")).values().iterator().next();
        assert negative.tx()==-1 && negative.tz()==-3;
        assert negative.exit()==null;
        assert audit(read("A,O,0,80,0\nB,N,1,80,0\nC,N,-1,80,0")).values().iterator().next().tied();
        assert read(write(points)).equals(points);
        assert audit(read("A,O,0,80,0\nB,N,16,0,16\nC,N,17,80,0")).values().iterator().next().choices().size()==1;
    }
}
