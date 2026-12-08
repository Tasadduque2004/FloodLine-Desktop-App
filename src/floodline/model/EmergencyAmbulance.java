package floodline.model;

public final class EmergencyAmbulance extends FourWheeler {
    public EmergencyAmbulance() { super("AMBULANCE", "Emergency Ambulance", 24.0); }

    @Override
    public double getMaxSafeWaterCm() { return super.getMaxSafeWaterCm() + 4.0; }

    @Override
    public double calculateHydroRiskScore(double waterCm, RoadType roadType) {
        return super.calculateHydroRiskScore(waterCm, roadType) * 0.75;
    }
}