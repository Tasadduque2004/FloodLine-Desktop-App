package floodline.model;

public abstract class VehicleProfile {
    public static final double EMERGENCY_BUFFER_CM = 2.0;
    private static int profileChecksCount = 0;

    protected final String vehicleCode;
    protected final String displayName;
    protected final double groundClearanceCm;

    static {
        System.out.println("[FloodLine] Vehicle Clearance Physics Engine Initialized.");
    }

    public VehicleProfile(String vehicleCode, String displayName, double groundClearanceCm) {
        this.vehicleCode = vehicleCode;
        this.displayName = displayName;
        this.groundClearanceCm = groundClearanceCm;
        profileChecksCount++;
    }

    public VehicleProfile(String displayName, double groundClearanceCm) {
        this("CUSTOM", displayName, groundClearanceCm);
    }

    public abstract double getMaxSafeWaterCm();
    public abstract double calculateHydroRiskScore(double waterCm, RoadType roadType);

    public String getVehicleCode() { return vehicleCode; }
    public String getDisplayName() { return displayName; }
    public double getGroundClearanceCm() { return groundClearanceCm; }
    public static int getProfileChecksCount() { return profileChecksCount; }

    public static class SafetyRules {
        public static final double STALL_WARNING_RATIO = 0.80;
        public static boolean isCautionZone(double waterCm, double safeLimitCm) {
            return waterCm >= (safeLimitCm * STALL_WARNING_RATIO) && waterCm <= safeLimitCm;
        }
    }

    public class ClearanceSpec {
        public String describe() {
            return displayName + " | Clearance: " + groundClearanceCm
                    + " cm | Safe Water Limit: " + getMaxSafeWaterCm() + " cm";
        }
    }

    @Override
    public String toString() {
        return displayName + " (" + groundClearanceCm + "cm / max water " + getMaxSafeWaterCm() + "cm)";
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof VehicleProfile)) return false;
        return this.vehicleCode.equalsIgnoreCase(((VehicleProfile) obj).vehicleCode);
    }
}