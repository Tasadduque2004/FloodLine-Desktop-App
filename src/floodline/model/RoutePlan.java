package floodline.model;

public class RoutePlan {
    private final RoadNode[] nodes;
    private final RoadSegment[] segments;
    private final double totalDistanceKm;
    private final double maxWaterCm;
    private final double hydroRiskScore;
    private final String[] blockedWarnings;

    public RoutePlan(RoadNode[] nodes, RoadSegment[] segments, double totalDistanceKm,
                     double maxWaterCm, double hydroRiskScore, String[] blockedWarnings) {
        this.nodes = nodes;
        this.segments = segments;
        this.totalDistanceKm = totalDistanceKm;
        this.maxWaterCm = maxWaterCm;
        this.hydroRiskScore = hydroRiskScore;
        this.blockedWarnings = blockedWarnings;
    }

    public RoadNode[] getNodes() { return nodes; }
    public RoadSegment[] getSegments() { return segments; }
    public double getTotalDistanceKm() { return totalDistanceKm; }
    public double getMaxWaterCm() { return maxWaterCm; }
    public double getHydroRiskScore() { return hydroRiskScore; }
    public String[] getBlockedWarnings() { return blockedWarnings; }
}