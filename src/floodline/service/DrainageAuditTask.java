package floodline.service;

import floodline.model.RoadSegment;
import floodline.model.VehicleProfile;
import floodline.util.GenericRegistry;

public class DrainageAuditTask implements Runnable {
    private final RoadGraph graph;
    private final VehicleProfile vehicle;
    private int submergedCount = 0;

    public DrainageAuditTask(RoadGraph graph, VehicleProfile vehicle) {
        this.graph = graph;
        this.vehicle = vehicle;
    }

    @Override
    public void run() {
        GenericRegistry<RoadSegment> segs = graph.getSegments();
        int count = 0;
        for (int i = 0; i < segs.size(); i++) {
            if (!segs.get(i).isPassable(vehicle)) count++;
        }
        this.submergedCount = count;
        graph.addLog("[DrainageAuditThread] " + count + "/" + segs.size()
                + " roads submerged for " + vehicle.getDisplayName());
    }

    public int getSubmergedCount() { return submergedCount; }
}