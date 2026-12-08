package floodline.model;

public class RoadNode {
    private final String id;
    private final String name;
    private final int x;
    private final int y;
    private final int elevationMeters;

    public RoadNode(String id, String name, int x, int y, int elevationMeters) {
        this.id = id;
        this.name = name;
        this.x = x;
        this.y = y;
        this.elevationMeters = elevationMeters;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public int getX() { return x; }
    public int getY() { return y; }
    public int getElevationMeters() { return elevationMeters; }

    @Override
    public String toString() { return name + " (" + elevationMeters + "m)"; }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof RoadNode)) return false;
        return this.id.equals(((RoadNode) obj).id);
    }
}