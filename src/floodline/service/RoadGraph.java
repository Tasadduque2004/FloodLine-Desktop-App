package floodline.service;

import floodline.exception.NoSafeRouteException;
import floodline.exception.SubmergedRoadException;
import floodline.model.*;
import floodline.util.GenericRegistry;
import floodline.util.RouteMetricPair;

public class RoadGraph {
    private final GenericRegistry<RoadNode> nodes = new GenericRegistry<>(12);
    private final GenericRegistry<RoadSegment> segments = new GenericRegistry<>(20);
    private final GenericRegistry<String> eventLogs = new GenericRegistry<>(20);
    private int rainIntensity = 3;
    private boolean autoRainEnabled = false;

    public RoadGraph() {
        seedMonsoonCityNetwork();
    }

    private void seedMonsoonCityNetwork() {
        RoadNode n1 = new RoadNode("N1", "Majestic Hub", 90, 225, 910);
        RoadNode n2 = new RoadNode("N2", "KR Circle Underpass", 245, 130, 885);
        RoadNode n3 = new RoadNode("N3", "Lalbagh Ridge", 250, 335, 925);
        RoadNode n4 = new RoadNode("N4", "Corp Subway", 415, 225, 882);
        RoadNode n5 = new RoadNode("N5", "MG Road High-Line", 425, 85, 932);
        RoadNode n6 = new RoadNode("N6", "Koramangala Basin", 575, 335, 886);
        RoadNode n7 = new RoadNode("N7", "Silk Board Flyover", 585, 175, 936);
        RoadNode n8 = new RoadNode("N8", "Indiranagar Tech Park", 715, 225, 920);

        RoadNode[] all = { n1, n2, n3, n4, n5, n6, n7, n8 };
        for (RoadNode n : all) nodes.add(n);

        segments.add(new RoadSegment("R1", "KR Circle Underpass Rd", n1, n2, RoadType.UNDERPASS, 2.1, 8, 20.0));
        segments.add(new RoadSegment("R2", "Lalbagh Ridge Ave", n1, n3, RoadType.RIDGE_ROAD, 2.6, 0, 2.0));
        segments.add(new RoadSegment("R3", "Cubbon Flyover Link", n2, n5, RoadType.FLYOVER, 2.2, 1, 4.0));
        segments.add(new RoadSegment("R4", "Central Subway Tunnel", n2, n4, RoadType.SUBWAY, 1.8, 10, 28.0));
        segments.add(new RoadSegment("R5", "Richmond Dip Rd", n3, n4, RoadType.UNDERPASS, 2.0, 7, 18.0));
        segments.add(new RoadSegment("R6", "Dairy Circle Basin", n3, n6, RoadType.UNDERPASS, 3.1, 6, 17.0));
        segments.add(new RoadSegment("R7", "Elevated Flyover Ramp", n4, n7, RoadType.FLYOVER, 2.3, 0, 3.0));
        segments.add(new RoadSegment("R8", "Trinity Ridge Expwy", n5, n7, RoadType.RIDGE_ROAD, 2.1, 0, 2.0));
        segments.add(new RoadSegment("R9", "Inner Ring Basin Rd", n4, n6, RoadType.UNDERPASS, 2.2, 8, 24.0));
        segments.add(new RoadSegment("R10", "Bellandur Low-Line", n6, n8, RoadType.UNDERPASS, 2.5, 9, 25.0));
        segments.add(new RoadSegment("R11", "Indiranagar Skyway", n7, n8, RoadType.FLYOVER, 1.9, 0, 2.0));
        segments.add(new RoadSegment("R12", "Old Airport Ridge", n5, n8, RoadType.HIGHWAY, 3.4, 1, 5.0));
        segments.add(new RoadSegment("R13", "Outer Elevated Bypass", n3, n7, RoadType.FLYOVER, 4.2, 0, 2.0));

        addLog("Monsoon City Network loaded: " + nodes.size() + " junctions, " + segments.size() + " roads.");
    }

    public static VehicleProfile createVehicleByCode(String code) {
        if (code == null) return new FourWheeler();
        switch (code.trim().toUpperCase()) {
            case "SCOOTER": return new TwoWheeler();
            case "SUV": return new SuvVehicle();
            case "AMBULANCE": return new EmergencyAmbulance();
            default: return new FourWheeler();
        }
    }

    private int indexOfNode(String id) {
        for (int i = 0; i < nodes.size(); i++) {
            if (nodes.get(i).getId().equalsIgnoreCase(id)) return i;
        }
        return -1;
    }

    public synchronized RoutePlan findSafeRoute(String startId, String endId, VehicleProfile vehicle)
            throws NoSafeRouteException {
        return findSafeRoute(startId, endId, vehicle, true);
    }

    public synchronized RoutePlan findSafeRoute(String startId, String endId, VehicleProfile vehicle, boolean preferHighGround)
            throws NoSafeRouteException {
        int sIdx = indexOfNode(startId);
        int eIdx = indexOfNode(endId);
        if (sIdx == -1 || eIdx == -1) throw new NoSafeRouteException("Invalid start/destination junction.");

        RouteExplorer explorer = new RouteExplorer();
        RoutePlan plan = explorer.search(sIdx, eIdx, vehicle, false, preferHighGround);
        if (plan == null) {
            throw new NoSafeRouteException("ALL routes between " + nodes.get(sIdx).getName()
                    + " & " + nodes.get(eIdx).getName() + " exceed " + vehicle.getDisplayName()
                    + " safe clearance (" + vehicle.getMaxSafeWaterCm() + " cm)!");
        }
        RouteMetricPair<String, Double> metric = new RouteMetricPair<>(
                vehicle.getVehicleCode() + " [" + startId + "->" + endId + "]", plan.getTotalDistanceKm());
        addLog("Safe Route: " + metric + " km (Max water: " + String.format("%.1f", plan.getMaxWaterCm()) + " cm)");
        return plan;
    }

    public synchronized RoutePlan findNaiveShortestRoute(String startId, String endId, VehicleProfile vehicle) {
        int sIdx = indexOfNode(startId);
        int eIdx = indexOfNode(endId);
        if (sIdx == -1 || eIdx == -1) return null;
        return new RouteExplorer().search(sIdx, eIdx, vehicle, true, false);
    }

    public class RouteExplorer {
        private double bestScore, bestDist, bestMaxWater, bestRisk;
        private int bestDepth;
        private int[] bestNodes, bestSegs;
        private final GenericRegistry<String> warnings = new GenericRegistry<>(16);

        public RoutePlan search(int startIdx, int targetIdx, VehicleProfile vehicle,
                                boolean ignoreFlood, boolean preferHighGround) {
            int n = nodes.size();
            bestScore = Double.MAX_VALUE;
            bestDepth = -1;
            bestNodes = new int[n + 1];
            bestSegs = new int[n + 1];

            boolean[] visited = new boolean[n];
            int[] pathNodes = new int[n + 1];
            int[] pathSegs = new int[n + 1];
            visited[startIdx] = true;
            pathNodes[0] = startIdx;

            exploreRecursive(startIdx, targetIdx, vehicle, ignoreFlood, preferHighGround,
                    visited, pathNodes, pathSegs, 0, 0.0, 0.0, 0.0, 0.0);

            if (bestDepth < 0) return null;

            RoadNode[] rNodes = new RoadNode[bestDepth + 1];
            for (int i = 0; i <= bestDepth; i++) rNodes[i] = nodes.get(bestNodes[i]);

            RoadSegment[] rSegs = new RoadSegment[bestDepth];
            for (int i = 0; i < bestDepth; i++) rSegs[i] = segments.get(bestSegs[i]);

            String[] warnArr = new String[warnings.size()];
            for (int i = 0; i < warnings.size(); i++) warnArr[i] = warnings.get(i);

            return new RoutePlan(rNodes, rSegs, bestDist, bestMaxWater, bestRisk, warnArr);
        }

        private void exploreRecursive(int currIdx, int targetIdx, VehicleProfile vehicle,
                                      boolean ignoreFlood, boolean preferHighGround,
                                      boolean[] visited, int[] pathNodes, int[] pathSegs,
                                      int depth, double distSoFar, double scoreSoFar,
                                      double maxWaterSoFar, double riskSoFar) {
            if (currIdx == targetIdx) {
                if (scoreSoFar < bestScore) {
                    bestScore = scoreSoFar;
                    bestDist = distSoFar;
                    bestMaxWater = maxWaterSoFar;
                    bestRisk = riskSoFar;
                    bestDepth = depth;
                    for (int i = 0; i <= depth; i++) bestNodes[i] = pathNodes[i];
                    for (int i = 0; i < depth; i++) bestSegs[i] = pathSegs[i];
                }
                return;
            }
            if (scoreSoFar >= bestScore) return;

            String currId = nodes.get(currIdx).getId();
            for (int i = 0; i < segments.size(); i++) {
                RoadSegment seg = segments.get(i);
                int nextIdx = -1;
                if (seg.getFrom().getId().equals(currId)) nextIdx = indexOfNode(seg.getTo().getId());
                else if (seg.getTo().getId().equals(currId)) nextIdx = indexOfNode(seg.getFrom().getId());
                if (nextIdx == -1 || visited[nextIdx]) continue;

                if (!ignoreFlood) {
                    try {
                        seg.validatePassable(vehicle);
                    } catch (SubmergedRoadException ex) {
                        String causeMsg = (ex.getCause() != null) ? " [" + ex.getCause().getMessage() + "]" : "";
                        addUniqueWarning(ex.getMessage() + causeMsg);
                        continue;
                    }
                }

                double hydroRisk = vehicle.calculateHydroRiskScore(seg.getWaterDepthCm(), seg.getRoadType());
                double penalty = preferHighGround
                        ? (seg.getElevationDipMeters() * 0.35 + seg.getWaterDepthCm() * 0.20)
                        : 0.0;

                visited[nextIdx] = true;
                pathNodes[depth + 1] = nextIdx;
                pathSegs[depth] = i;
                exploreRecursive(nextIdx, targetIdx, vehicle, ignoreFlood, preferHighGround,
                        visited, pathNodes, pathSegs, depth + 1,
                        distSoFar + seg.getDistanceKm(), scoreSoFar + seg.getDistanceKm() + penalty,
                        Math.max(maxWaterSoFar, seg.getWaterDepthCm()), riskSoFar + hydroRisk);
                visited[nextIdx] = false;
            }
        }

        private void addUniqueWarning(String msg) {
            for (int i = 0; i < warnings.size(); i++) if (warnings.get(i).equals(msg)) return;
            warnings.add(msg);
        }
    }

    public synchronized void applyRainfallPulse() {
        double factor = (rainIntensity - 2) * 0.45;
        for (int i = 0; i < segments.size(); i++) {
            RoadSegment seg = segments.get(i);
            seg.addWater(factor * seg.getRoadType().getDrainageRiskFactor());
        }
        addLog("Monsoon Radar Pulse: Rain Intensity " + rainIntensity + "/10");
    }

    public synchronized boolean reportWaterSurge(String roadId, double extraCm) {
        for (int i = 0; i < segments.size(); i++) {
            RoadSegment seg = segments.get(i);
            if (seg.getId().equalsIgnoreCase(roadId)) {
                seg.incrementReport(extraCm);
                addLog("Crowd Report: " + seg.getName() + " surged +" + extraCm + "cm -> "
                        + String.format("%.1f", seg.getWaterDepthCm()) + "cm");
                return true;
            }
        }
        return false;
    }

    public synchronized void resetAllWaterLevels() {
        for (int i = 0; i < segments.size(); i++) segments.get(i).resetWater();
        this.rainIntensity = 3;
        addLog("All road water sensors reset to monsoon baseline.");
    }

    public synchronized void setRainConfig(int intensity, boolean autoRain) {
        this.rainIntensity = Math.max(0, Math.min(10, intensity));
        this.autoRainEnabled = autoRain;
    }

    public synchronized void addLog(String msg) { eventLogs.addRolling(msg, 30); }
    public synchronized int getRainIntensity() { return rainIntensity; }
    public synchronized boolean isAutoRainEnabled() { return autoRainEnabled; }
    public synchronized GenericRegistry<RoadNode> getNodes() { return nodes; }
    public synchronized GenericRegistry<RoadSegment> getSegments() { return segments; }
    public synchronized GenericRegistry<String> getEventLogs() { return eventLogs; }
}