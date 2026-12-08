package floodline.exception;

public class SubmergedRoadException extends Exception {
    private final String roadName;
    private final double waterDepthCm;
    private final double safeLimitCm;

    public SubmergedRoadException(String message, String roadName, double waterDepthCm, double safeLimitCm) {
        super(message);
        this.roadName = roadName;
        this.waterDepthCm = waterDepthCm;
        this.safeLimitCm = safeLimitCm;
    }

    public SubmergedRoadException(String message, String roadName, double waterDepthCm, double safeLimitCm, Throwable cause) {
        super(message, cause);
        this.roadName = roadName;
        this.waterDepthCm = waterDepthCm;
        this.safeLimitCm = safeLimitCm;
    }

    public String getRoadName() { return roadName; }
    public double getWaterDepthCm() { return waterDepthCm; }
    public double getSafeLimitCm() { return safeLimitCm; }
}