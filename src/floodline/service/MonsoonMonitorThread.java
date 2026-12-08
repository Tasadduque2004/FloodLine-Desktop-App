package floodline.service;

public class MonsoonMonitorThread extends Thread {
    private final RoadGraph graph;
    private final Runnable onPulse;
    private volatile boolean running = true;

    public MonsoonMonitorThread(RoadGraph graph, Runnable onPulse) {
        super("Monsoon-Radar-Thread");
        this.graph = graph;
        this.onPulse = onPulse;
        setDaemon(true);
        setPriority(Thread.NORM_PRIORITY + 1);
    }

    @Override
    public void run() {
        while (running) {
            try {
                Thread.sleep(2500);
                if (graph.isAutoRainEnabled()) {
                    graph.applyRainfallPulse();
                    if (onPulse != null) onPulse.run();
                }
            } catch (InterruptedException e) {
                running = false;
                Thread.currentThread().interrupt();
            }
        }
    }

    public void shutdown() {
        running = false;
        interrupt();
    }
}