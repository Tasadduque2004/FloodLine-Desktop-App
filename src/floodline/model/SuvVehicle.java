package floodline.model;

public class SuvVehicle extends FourWheeler {
    public SuvVehicle() { super("SUV", "SUV / Crossover", 21.0); }

    @Override
    public double getMaxSafeWaterCm() { return groundClearanceCm + 1.0; }
}