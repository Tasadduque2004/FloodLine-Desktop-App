package floodline.model;

import floodline.exception.SubmergedRoadException;

public class RoadSegment implements Routable {
    private final String id;
    private final String name;
    private final RoadNode from;
    private final RoadNode to;
    private final RoadType roadType;
    private final double distanceKm;
    private final int elevationDipMeters;
    private final double baseWaterCm;
    private Double waterDepthCm;
    private Integer citizenReports;

    public RoadSegment(String id, String name, RoadNode from, RoadNode to,
                       RoadType roadType, double distanceKm, int elevationDipMeters, double initialWaterCm) {
        this.id = id;
        this.name = name;
        this.from = from;
        this.to = to;
        this.roadType = roadType;
        this.distanceKm = distanceKm;
        this.elevationDipMeters = elevationDipMeters;
        this.baseWaterCm = initialWaterCm;
        this.waterDepthCm = initialWaterCm;
        this.citizenReports = 0;
    }

    public void validatePassable(VehicleProfile vehicle) throws SubmergedRoadException {
        double safeLimit = vehicle.getMaxSafeWaterCm();
        if (waterDepthCm > safeLimit) {
            String msg = String.format("%s flooded at %.1f cm (Limit for %s: %.1f cm)",
                    name, waterDepthCm, vehicle.getDisplayName(), safeLimit);
            if (waterDepthCm > safeLimit + 15.0) {
                IllegalStateException cause = new IllegalStateException("Severe hydro-lock risk on " + roadType);
                throw new SubmergedRoadException(msg, name, waterDepthCm, safeLimit, cause);
            }
            throw new SubmergedRoadException(msg, name, waterDepthCm, safeLimit);
        }
    }

    @Override
    public boolean isPassable(VehicleProfile vehicle) {
        return waterDepthCm <= vehicle.getMaxSafeWaterCm();
    }

    public FloodSeverity getSeverity() {
        if (waterDepthCm <= 3.0) return FloodSeverity.DRY;
        if (waterDepthCm <= 12.0) return FloodSeverity.SHALLOW;
        if (waterDepthCm <= 20.0) return FloodSeverity.MODERATE;
        if (waterDepthCm <= 30.0) return FloodSeverity.DANGER;
        return FloodSeverity.SUBMERGED;
    }

    public void addWater(double deltaCm) {
        double updated = Math.max(0.0, Math.min(120.0, this.waterDepthCm + deltaCm));
        if (Routable.isValidWaterReading(updated)) {
            this.waterDepthCm = updated;
        }
    }

    public void incrementReport(double surgeCm) {
        citizenReports++;
        addWater(surgeCm);
    }

    public void resetWater() {
        this.waterDepthCm = this.baseWaterCm;
        this.citizenReports = 0;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public RoadNode getFrom() { return from; }
    public RoadNode getTo() { return to; }
    public RoadType getRoadType() { return roadType; }
    public double getDistanceKm() { return distanceKm; }
    public int getElevationDipMeters() { return elevationDipMeters; }
    public double getWaterDepthCm() { return waterDepthCm; }
    public int getCitizenReports() { return citizenReports; }
}