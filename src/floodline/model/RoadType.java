package floodline.model;

public enum RoadType {
    UNDERPASS(1.8),
    SUBWAY(2.0),
    RIDGE_ROAD(0.2),
    FLYOVER(0.1),
    HIGHWAY(0.4);

    private final double drainageRiskFactor;

    RoadType(double drainageRiskFactor) {
        this.drainageRiskFactor = drainageRiskFactor;
    }

    public double getDrainageRiskFactor() {
        return drainageRiskFactor;
    }
}