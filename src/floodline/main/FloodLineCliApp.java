package floodline.main;

import floodline.exception.NoSafeRouteException;
import floodline.model.*;
import floodline.service.DrainageAuditTask;
import floodline.service.MonsoonMonitorThread;
import floodline.service.RoadGraph;
import java.util.Scanner;

public class FloodLineCliApp {
    public static void main(String[] args) {
        RoadGraph graph = new RoadGraph();
        MonsoonMonitorThread radar = new MonsoonMonitorThread(graph, null);
        radar.start();
        Scanner sc = new Scanner(System.in);

        boolean run = true;
        while (run) {
            System.out.println("\n===== FLOODLINE CONSOLE ENGINE (1BCS302) =====");
            System.out.println("1. Find Safe Route | 2. Rain Surge | 3. Report Flood | 4. Audit Thread | 0. Exit");
            System.out.print("Choice: ");
            int ch;
            try { ch = Integer.parseInt(sc.nextLine().trim()); }
            catch (NumberFormatException e) { continue; }

            switch (ch) {
                case 1:
                    System.out.print("Vehicle (SCOOTER/SEDAN/SUV/AMBULANCE): ");
                    VehicleProfile vp = RoadGraph.createVehicleByCode(sc.nextLine());
                    try {
                        RoutePlan p = graph.findSafeRoute("N1", "N8", vp, true);
                        for (int i = 0; i < p.getNodes().length; i++)
                            System.out.print(p.getNodes()[i].getName() + (i < p.getNodes().length - 1 ? " -> " : ""));
                        System.out.printf("\nDist: %.2f km | Max Water: %.1f cm\n", p.getTotalDistanceKm(), p.getMaxWaterCm());
                    } catch (NoSafeRouteException ex) { System.out.println(ex.getMessage()); }
                    break;
                case 2:
                    graph.setRainConfig(8, false); graph.applyRainfallPulse();
                    System.out.println("Heavy rain pulse applied.");
                    break;
                case 3:
                    System.out.print("Road ID (R1..R13): ");
                    graph.reportWaterSurge(sc.nextLine().trim(), 15.0);
                    break;
                case 4:
                    Thread t = new Thread(new DrainageAuditTask(graph, new TwoWheeler()), "Audit-Thread");
                    t.start();
                    try { t.join(); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
                    System.out.println("Radar alive: " + radar.isAlive() + " | State: " + radar.getState());
                    break;
                case 0:
                    run = false; radar.shutdown(); break;
            }
        }
        sc.close();
    }
}