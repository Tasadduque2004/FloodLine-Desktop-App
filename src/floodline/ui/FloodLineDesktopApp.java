package floodline.ui;

import floodline.exception.NoSafeRouteException;
import floodline.model.*;
import floodline.service.DrainageAuditTask;
import floodline.service.MonsoonMonitorThread;
import floodline.service.RoadGraph;
import floodline.util.GenericRegistry;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class FloodLineDesktopApp extends JFrame {
    private final RoadGraph graph = new RoadGraph();
    private final MonsoonMonitorThread radarThread;

    private final JComboBox<RoadNode> startCombo = new JComboBox<>();
    private final JComboBox<RoadNode> endCombo = new JComboBox<>();
    private final JLabel specLabel = new JLabel();
    private final JLabel threadStatusBadge = new JLabel();
    private final JSlider rainSlider = new JSlider(0, 10, 3);
    private final JToggleButton liveRainToggle = new JToggleButton("Start Live Rain Thread");
    private final JTextArea routeOutputArea = new JTextArea();
    private final JTextArea logArea = new JTextArea();
    private final MapCanvasPanel mapCanvas;

    private String selectedVehicleCode = "SCOOTER";

    public FloodLineDesktopApp() {
        super("FloodLine — Monsoon Water-Depth & Vehicle Ground-Clearance Router (1BCS302)");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 740);
        setLocationRelativeTo(null);
        getContentPane().setBackground(new Color(11, 18, 32));
        setLayout(new BorderLayout(10, 10));

        radarThread = new MonsoonMonitorThread(graph, () -> SwingUtilities.invokeLater(this::refreshAll));
        radarThread.start();

        mapCanvas = new MapCanvasPanel(graph, RoadGraph.createVehicleByCode(selectedVehicleCode), roadId -> {
            graph.reportWaterSurge(roadId, 12.0);
            refreshAll();
        });

        add(buildHeader(), BorderLayout.NORTH);
        add(buildLeftSidebar(), BorderLayout.WEST);
        add(buildCenterArea(), BorderLayout.CENTER);

        seedNodeDropdowns();
        startCombo.addActionListener(e -> refreshAll());
        endCombo.addActionListener(e -> refreshAll());
        refreshAll();
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(15, 23, 42));
        header.setBorder(new EmptyBorder(12, 16, 12, 16));

        JLabel title = new JLabel("FloodLine Desktop — Water-Depth & Vehicle Ground-Clearance Navigator");
        title.setForeground(new Color(56, 189, 248));
        title.setFont(new Font("SansSerif", Font.BOLD, 17));

        threadStatusBadge.setForeground(new Color(16, 185, 129));
        threadStatusBadge.setFont(new Font("Monospaced", Font.BOLD, 12));

        header.add(title, BorderLayout.WEST);
        header.add(threadStatusBadge, BorderLayout.EAST);
        return header;
    }

    private JPanel buildLeftSidebar() {
        JPanel side = new JPanel();
        side.setPreferredSize(new Dimension(320, 0));
        side.setBackground(new Color(18, 28, 47));
        side.setBorder(new EmptyBorder(14, 14, 14, 14));
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));

        side.add(makeSectionLabel("1. VEHICLE PROFILE (DYNAMIC DISPATCH)"));
        side.add(Box.createVerticalStrut(6));

        ButtonGroup bg = new ButtonGroup();
        String[][] vehicles = {
            {"SCOOTER", "Scooter / Bike (Safe Water: 12 cm)"},
            {"SEDAN", "Sedan / Hatch (Safe Water: 15 cm)"},
            {"SUV", "SUV / Crossover (Safe Water: 22 cm)"},
            {"AMBULANCE", "Ambulance (Safe Water: 26 cm)"}
        };
        for (String[] v : vehicles) {
            JRadioButton rb = new JRadioButton(v[1], v[0].equals(selectedVehicleCode));
            rb.setBackground(new Color(18, 28, 47));
            rb.setForeground(new Color(226, 232, 240));
            rb.setFont(new Font("SansSerif", Font.PLAIN, 12));
            rb.setAlignmentX(Component.LEFT_ALIGNMENT);
            rb.addActionListener(e -> {
                selectedVehicleCode = v[0];
                refreshAll();
            });
            bg.add(rb);
            side.add(rb);
        }

        specLabel.setForeground(new Color(147, 197, 253));
        specLabel.setFont(new Font("SansSerif", Font.ITALIC, 11));
        specLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        side.add(Box.createVerticalStrut(6));
        side.add(specLabel);

        side.add(Box.createVerticalStrut(14));
        side.add(makeSectionLabel("2. ROUTE JUNCTIONS"));
        side.add(Box.createVerticalStrut(6));

        startCombo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        endCombo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        startCombo.setAlignmentX(Component.LEFT_ALIGNMENT);
        endCombo.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel sLbl = new JLabel("Start Junction:");
        sLbl.setForeground(Color.LIGHT_GRAY);
        sLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        side.add(sLbl);
        side.add(startCombo);
        side.add(Box.createVerticalStrut(8));

        JLabel eLbl = new JLabel("Destination Junction:");
        eLbl.setForeground(Color.LIGHT_GRAY);
        eLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        side.add(eLbl);
        side.add(endCombo);

        side.add(Box.createVerticalStrut(10));
        JButton computeBtn = styledButton("Compute Safe Ridge Route", new Color(2, 132, 199));
        computeBtn.addActionListener(e -> refreshAll());
        side.add(computeBtn);

        side.add(Box.createVerticalStrut(16));
        side.add(makeSectionLabel("3. MONSOON RAINFALL SIMULATOR"));
        side.add(Box.createVerticalStrut(6));

        rainSlider.setBackground(new Color(18, 28, 47));
        rainSlider.setForeground(Color.WHITE);
        rainSlider.setMajorTickSpacing(2);
        rainSlider.setPaintTicks(true);
        rainSlider.setPaintLabels(true);
        rainSlider.setAlignmentX(Component.LEFT_ALIGNMENT);
        rainSlider.addChangeListener(e -> {
            if (!rainSlider.getValueIsAdjusting()) {
                graph.setRainConfig(rainSlider.getValue(), liveRainToggle.isSelected());
                graph.applyRainfallPulse();
                refreshAll();
            }
        });
        side.add(rainSlider);
        side.add(Box.createVerticalStrut(8));

        liveRainToggle.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        liveRainToggle.setAlignmentX(Component.LEFT_ALIGNMENT);
        liveRainToggle.setBackground(new Color(180, 83, 9));
        liveRainToggle.setForeground(Color.WHITE);
        liveRainToggle.setFocusPainted(false);
        liveRainToggle.addActionListener(e -> {
            boolean active = liveRainToggle.isSelected();
            liveRainToggle.setText(active ? "Stop Live Rain Thread" : "Start Live Rain Thread");
            graph.setRainConfig(rainSlider.getValue(), active);
            refreshAll();
        });
        side.add(liveRainToggle);

        side.add(Box.createVerticalStrut(8));
        JButton auditBtn = styledButton("Run Drainage Audit Thread (join)", new Color(51, 65, 85));
        auditBtn.addActionListener(e -> {
            VehicleProfile vp = RoadGraph.createVehicleByCode(selectedVehicleCode);
            DrainageAuditTask task = new DrainageAuditTask(graph, vp);
            Thread t = new Thread(task, "Audit-Worker");
            t.start();
            try { t.join(); } catch (InterruptedException ex) { Thread.currentThread().interrupt(); }
            refreshAll();
        });
        side.add(auditBtn);

        side.add(Box.createVerticalStrut(8));
        JButton resetBtn = styledButton("Reset Water Sensors", new Color(30, 41, 59));
        resetBtn.addActionListener(e -> {
            graph.resetAllWaterLevels();
            rainSlider.setValue(3);
            liveRainToggle.setSelected(false);
            liveRainToggle.setText("Start Live Rain Thread");
            refreshAll();
        });
        side.add(resetBtn);

        return side;
    }

    private JPanel buildCenterArea() {
        JPanel center = new JPanel(new BorderLayout(10, 10));
        center.setBackground(new Color(11, 18, 32));
        center.setBorder(new EmptyBorder(0, 0, 10, 10));

        mapCanvas.setPreferredSize(new Dimension(800, 420));
        center.add(mapCanvas, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new GridLayout(1, 2, 10, 0));
        bottom.setPreferredSize(new Dimension(0, 195));
        bottom.setBackground(new Color(11, 18, 32));

        routeOutputArea.setEditable(false);
        routeOutputArea.setLineWrap(true);
        routeOutputArea.setWrapStyleWord(true);
        routeOutputArea.setBackground(new Color(15, 23, 42));
        routeOutputArea.setForeground(new Color(226, 232, 240));
        routeOutputArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        routeOutputArea.setBorder(new EmptyBorder(8, 8, 8, 8));

        logArea.setEditable(false);
        logArea.setLineWrap(true);
        logArea.setWrapStyleWord(true);
        logArea.setBackground(new Color(9, 14, 26));
        logArea.setForeground(new Color(147, 197, 253));
        logArea.setFont(new Font("Monospaced", Font.PLAIN, 11));
        logArea.setBorder(new EmptyBorder(8, 8, 8, 8));

        JScrollPane sp1 = new JScrollPane(routeOutputArea);
        sp1.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(35, 50, 77)),
                "Route Breakdown & SubmergedRoadException Alerts",
                0, 0, new Font("SansSerif", Font.BOLD, 11), new Color(16, 185, 129)));
        sp1.setBackground(new Color(15, 23, 42));

        JScrollPane sp2 = new JScrollPane(logArea);
        sp2.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(35, 50, 77)),
                "Multithreading & Engine Logs",
                0, 0, new Font("SansSerif", Font.BOLD, 11), new Color(56, 189, 248)));
        sp2.setBackground(new Color(9, 14, 26));

        bottom.add(sp1);
        bottom.add(sp2);
        center.add(bottom, BorderLayout.SOUTH);
        return center;
    }

    private void seedNodeDropdowns() {
        GenericRegistry<RoadNode> nodes = graph.getNodes();
        for (int i = 0; i < nodes.size(); i++) {
            startCombo.addItem(nodes.get(i));
            endCombo.addItem(nodes.get(i));
        }
        if (nodes.size() > 1) {
            startCombo.setSelectedIndex(0);
            endCombo.setSelectedIndex(nodes.size() - 1);
        }
    }

    private void refreshAll() {
        VehicleProfile vp = RoadGraph.createVehicleByCode(selectedVehicleCode);
        VehicleProfile.ClearanceSpec spec = vp.new ClearanceSpec();
        specLabel.setText(spec.describe());

        threadStatusBadge.setText(radarThread.getName() + " [" + radarThread.getState() + "] | Alive: " + radarThread.isAlive());

        RoadNode sNode = (RoadNode) startCombo.getSelectedItem();
        RoadNode eNode = (RoadNode) endCombo.getSelectedItem();
        if (sNode == null || eNode == null) return;

        RoutePlan naive = graph.findNaiveShortestRoute(sNode.getId(), eNode.getId(), vp);
        RoutePlan safe = null;
        StringBuilder sb = new StringBuilder();
        try {
            safe = graph.findSafeRoute(sNode.getId(), eNode.getId(), vp, true);
            sb.append("SAFE ROUTE FOUND (").append(vp.getDisplayName()).append("):\n");
            for (int i = 0; i < safe.getNodes().length; i++) {
                sb.append(safe.getNodes()[i].getName());
                if (i < safe.getNodes().length - 1) sb.append(" -> ");
            }
            sb.append(String.format("\nDistance: %.2f km | Max Water: %.1f cm\n",
                    safe.getTotalDistanceKm(), safe.getMaxWaterCm()));
            if (naive != null) {
                sb.append(String.format("Standard Shortest Path: %.2f km (Max Water: %.1f cm)\n",
                        naive.getTotalDistanceKm(), naive.getMaxWaterCm()));
            }
            if (safe.getBlockedWarnings().length > 0) {
                sb.append("\nAvoided Flooded Roads:\n");
                for (String w : safe.getBlockedWarnings()) {
                    sb.append(" - SubmergedRoadException: ").append(w).append("\n");
                }
            }
            routeOutputArea.setForeground(new Color(167, 243, 208));
        } catch (NoSafeRouteException ex) {
            sb.append("CRITICAL ALERT (NoSafeRouteException):\n").append(ex.getMessage())
              .append("\n\nSwitch to SUV / Ambulance or Reset Sensors.");
            routeOutputArea.setForeground(new Color(254, 202, 202));
        }
        routeOutputArea.setText(sb.toString());
        routeOutputArea.setCaretPosition(0);

        StringBuilder logsSb = new StringBuilder();
        GenericRegistry<String> logs = graph.getEventLogs();
        for (int i = logs.size() - 1; i >= 0; i--) {
            logsSb.append("> ").append(logs.get(i)).append("\n");
        }
        logArea.setText(logsSb.toString());
        logArea.setCaretPosition(0);

        mapCanvas.updateState(vp, safe, naive, sNode.getId(), eNode.getId());
    }

    private JLabel makeSectionLabel(String txt) {
        JLabel l = new JLabel(txt);
        l.setForeground(new Color(148, 163, 184));
        l.setFont(new Font("SansSerif", Font.BOLD, 11));
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    private JButton styledButton(String text, Color bg) {
        JButton b = new JButton(text);
        b.setBackground(bg);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        b.setAlignmentX(Component.LEFT_ALIGNMENT);
        return b;
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) {}
        SwingUtilities.invokeLater(() -> new FloodLineDesktopApp().setVisible(true));
    }
}