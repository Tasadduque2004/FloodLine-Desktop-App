package floodline.model;

public class FourWheeler extends VehicleProfile {
    public FourWheeler() { super("SEDAN", "Sedan / Hatchback", 17.0); }

    protected FourWheeler(String code, String name, double clearanceCm) {
        super(code, name, clearanceCm);
    }

    @Override
    public double getMaxSafeWaterCm() { return groundClearanceCm - EMERGENCY_BUFFER_CM; }

    @Override
    public double calculateHydroRiskScore(double waterCm, RoadType roadType) {
        return (waterCm / getMaxSafeWaterCm()) * 42.0 * roadType.getDrainageRiskFactor();
    }
}