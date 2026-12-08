package floodline.model;

public class TwoWheeler extends VehicleProfile {
    public TwoWheeler() { super("SCOOTER", "Scooter / Bike", 15.0); }

    @Override
    public double getMaxSafeWaterCm() { return groundClearanceCm - 3.0; }

    @Override
    public double calculateHydroRiskScore(double waterCm, RoadType roadType) {
        return (waterCm / getMaxSafeWaterCm()) * 50.0 * roadType.getDrainageRiskFactor();
    }
}