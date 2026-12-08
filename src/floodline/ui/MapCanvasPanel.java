package floodline.ui;

import floodline.model.RoadNode;
import floodline.model.RoadSegment;
import floodline.model.RoutePlan;
import floodline.model.VehicleProfile;
import floodline.service.RoadGraph;
import floodline.util.GenericRegistry;
import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Line2D;
import java.util.HashSet;
import java.util.Set;
import java.util.function.Consumer;

public class MapCanvasPanel extends JPanel {
    private final RoadGraph graph;
    private VehicleProfile vehicle;
    private RoutePlan safeRoute;
    private RoutePlan naiveRoute;
    private String startNodeId = "N1";
    private String endNodeId = "N8";

    public MapCanvasPanel(RoadGraph graph, VehicleProfile initialVehicle, Consumer<String> onRoadClicked) {
        this.graph = graph;
        this.vehicle = initialVehicle;
        setBackground(new Color(11, 18, 32));
        setBorder(BorderFactory.createLineBorder(new Color(35, 50, 77), 1));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                double sx = Math.max(0.2, getWidth() / 800.0);
                double sy = Math.max(0.2, getHeight() / 430.0);
                double vx = e.getX() / sx;
                double vy = e.getY() / sy;

                GenericRegistry<RoadSegment> segs = graph.getSegments();
                RoadSegment closest = null;
                double bestDist = 22.0;
                for (int i = 0; i < segs.size(); i++) {
                    RoadSegment s = segs.get(i);
                    double d = Line2D.ptSegDist(
                            s.getFrom().getX(), s.getFrom().getY(),
                            s.getTo().getX(), s.getTo().getY(), vx, vy);
                    if (d < bestDist) {
                        bestDist = d;
                        closest = s;
                    }
                }
                if (closest != null && onRoadClicked != null) {
                    onRoadClicked.accept(closest.getId());
                }
            }
        });
    }

    public void updateState(VehicleProfile vehicle, RoutePlan safeRoute, RoutePlan naiveRoute,
                            String startNodeId, String endNodeId) {
        this.vehicle = vehicle;
        this.safeRoute = safeRoute;
        this.naiveRoute = naiveRoute;
        this.startNodeId = startNodeId;
        this.endNodeId = endNodeId;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        double sx = getWidth() / 800.0;
        double sy = getHeight() / 430.0;

        g2.setColor(new Color(22, 34, 56));
        for (int gx = 0; gx < getWidth(); gx += 45) g2.drawLine(gx, 0, gx, getHeight());
        for (int gy = 0; gy < getHeight(); gy += 45) g2.drawLine(0, gy, getWidth(), gy);

        Set<String> safeSegIds = new HashSet<>();
        if (safeRoute != null) {
            for (RoadSegment s : safeRoute.getSegments()) safeSegIds.add(s.getId());
        }
        Set<String> naiveSegIds = new HashSet<>();
        if (naiveRoute != null) {
            for (RoadSegment s : naiveRoute.getSegments()) naiveSegIds.add(s.getId());
        }

        GenericRegistry<RoadSegment> segs = graph.getSegments();
        for (int i = 0; i < segs.size(); i++) {
            RoadSegment seg = segs.get(i);
            int x1 = (int) (seg.getFrom().getX() * sx);
            int y1 = (int) (seg.getFrom().getY() * sy);
            int x2 = (int) (seg.getTo().getX() * sx);
            int y2 = (int) (seg.getTo().getY() * sy);

            boolean submerged = !seg.isPassable(vehicle);
            boolean isSafe = safeSegIds.contains(seg.getId());
            boolean isNaive = naiveSegIds.contains(seg.getId());

            if (isSafe) {
                g2.setColor(new Color(16, 185, 129));
                g2.setStroke(new BasicStroke(6.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            } else if (submerged) {
                g2.setColor(new Color(239, 68, 68));
                g2.setStroke(new BasicStroke(4.2f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND,
                        0, new float[]{8f, 6f}, 0));
            } else if (isNaive) {
                g2.setColor(new Color(245, 158, 11));
                g2.setStroke(new BasicStroke(4.2f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND,
                        0, new float[]{6f, 5f}, 0));
            } else {
                g2.setColor(new Color(71, 85, 105));
                g2.setStroke(new BasicStroke(3.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            }
            g2.drawLine(x1, y1, x2, y2);

            int mx = (x1 + x2) / 2;
            int my = (y1 + y2) / 2;
            String label = String.format("%.0f cm", seg.getWaterDepthCm());
            g2.setFont(new Font("SansSerif", Font.BOLD, 11));
            g2.setColor(new Color(11, 19, 34));
            g2.fillRoundRect(mx - 24, my - 10, 48, 20, 8, 8);
            g2.setColor(submerged ? new Color(239, 68, 68) : new Color(51, 65, 85));
            g2.setStroke(new BasicStroke(1.2f));
            g2.drawRoundRect(mx - 24, my - 10, 48, 20, 8, 8);
            g2.setColor(submerged ? new Color(254, 202, 202) : new Color(226, 232, 240));
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(label, mx - fm.stringWidth(label) / 2, my + 4);
        }

        GenericRegistry<RoadNode> nodes = graph.getNodes();
        for (int i = 0; i < nodes.size(); i++) {
            RoadNode n = nodes.get(i);
            int nx = (int) (n.getX() * sx);
            int ny = (int) (n.getY() * sy);
            boolean isStart = n.getId().equals(startNodeId);
            boolean isEnd = n.getId().equals(endNodeId);

            int r = (isStart || isEnd) ? 12 : 9;
            g2.setColor(isStart ? new Color(56, 189, 248) : (isEnd ? new Color(16, 185, 129) : new Color(30, 41, 59)));
            g2.fillOval(nx - r, ny - r, r * 2, r * 2);
            g2.setColor(new Color(241, 245, 249));
            g2.setStroke(new BasicStroke(2f));
            g2.drawOval(nx - r, ny - r, r * 2, r * 2);

            g2.setFont(new Font("SansSerif", Font.BOLD, 12));
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(n.getName(), nx - fm.stringWidth(n.getName()) / 2, ny - 15);
            g2.setFont(new Font("SansSerif", Font.PLAIN, 10));
            g2.setColor(new Color(148, 163, 184));
            String elev = n.getElevationMeters() + "m";
            g2.drawString(elev, nx - g2.getFontMetrics().stringWidth(elev) / 2, ny + 24);
        }

        g2.setFont(new Font("SansSerif", Font.BOLD, 11));
        g2.setColor(new Color(16, 185, 129));  g2.drawString("SAFE RIDGE ROUTE", 16, 22);
        g2.setColor(new Color(239, 68, 68));   g2.drawString("SUBMERGED (BLOCKED)", 155, 22);
        g2.setColor(new Color(245, 158, 11));  g2.drawString("RISKY SHORTEST", 315, 22);
        g2.setColor(new Color(148, 163, 184)); g2.drawString("Click any road to report +12cm Flood", 455, 22);

        g2.dispose();
    }
}