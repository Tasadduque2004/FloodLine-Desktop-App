package floodline.model;

public interface Routable {
    boolean isPassable(VehicleProfile vehicle);

    default String getSafetyBadge(VehicleProfile vehicle) {
        return formatAuditTag(isPassable(vehicle) ? "PASSABLE" : "BLOCKED", vehicle.getDisplayName());
    }

    static boolean isValidWaterReading(double depthCm) {
        return depthCm >= 0.0 && depthCm <= 500.0;
    }

    private String formatAuditTag(String status, String vehicleName) {
        return "[" + status + " for " + vehicleName + "]";
    }
}