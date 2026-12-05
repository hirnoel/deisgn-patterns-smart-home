
package com.smarthome.gui;
import com.smarthome.core.SmartDevice;
import com.smarthome.commands.Command;
import com.smarthome.commands.TurnOnCommand;
import com.smarthome.commands.TurnOffCommand;
import com.smarthome.factories.DeviceFactory;
import com.smarthome.hub.SmartHomeHub;
import com.smarthome.rules.AutomationRule;
import com.smarthome.security.SecuritySystem;
import com.smarthome.sensors.SmartHeatSensor;
import com.smarthome.sensors.SmartLightSensor;
import com.smarthome.sensors.SmartMotionSensor;
import com.smarthome.sensors.SmartSmokeDetector;
import com.smarthome.simulation.EnvironmentSimulator;
import com.smarthome.simulation.RoomEnvironment;
import com.smarthome.rules.TimeRule;

import javax.swing.*;
import java.awt.*;
import java.util.function.Predicate;

public class SmartHomeDashboard extends JFrame {
    private static final Color NAVY = new Color(20, 32, 54);
    private static final Color BACKGROUND = new Color(242, 245, 250);
    private static final Color SURFACE = Color.WHITE;
    private static final Color TEXT = new Color(36, 48, 66);
    private static final Color MUTED = new Color(111, 124, 143);
    private static final Color BLUE = new Color(63, 111, 232);
    private static final Color GREEN = new Color(29, 135, 95);
    private static final Color RED = new Color(190, 62, 67);
    private static final Color BORDER = new Color(225, 231, 239);

    private EnvironmentSimulator simulator;
    private SmartHomeHub hub;
    private SecuritySystem security;
    private JLabel timeLabel;
    private JLabel alertLabel;
    private JPanel roomsPanel;
    private JPanel smokeAlertsPanel;
    private JPanel securityAlertPanel;
    private JComboBox<String> securityModeBox;
    private JButton undoButton;

    public SmartHomeDashboard(EnvironmentSimulator simulator, SmartHomeHub hub, SecuritySystem security) {
        this.simulator = simulator;
        this.hub = hub;
        this.security = security;

        setTitle("Smart Home & IoT Hub");
        setSize(1120, 780);
        setMinimumSize(new Dimension(850, 620));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(BACKGROUND);
        setLayout(new BorderLayout());

        JPanel header = new JPanel(new BorderLayout(24, 0));
        header.setBackground(NAVY);
        header.setBorder(BorderFactory.createEmptyBorder(20, 26, 20, 26));

        JPanel brand = new JPanel();
        brand.setOpaque(false);
        brand.setLayout(new BoxLayout(brand, BoxLayout.Y_AXIS));
        JLabel title = new JLabel("SMART HOME   /   CONTROL CENTER");
        title.setFont(new Font("SansSerif", Font.BOLD, 19));
        title.setForeground(Color.WHITE);
        JLabel subtitle = new JLabel("Your home, at a glance");
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 12));
        subtitle.setForeground(new Color(174, 188, 208));
        brand.add(title);
        brand.add(Box.createVerticalStrut(5));
        brand.add(subtitle);
        header.add(brand, BorderLayout.WEST);

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        controls.setOpaque(false);
        timeLabel = new JLabel("12:00");
        timeLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        timeLabel.setForeground(Color.WHITE);
        timeLabel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(73, 89, 115), 1, true),
                BorderFactory.createEmptyBorder(9, 12, 9, 12)));
        controls.add(timeLabel);

        String[] securityModes = {"Disarmed", "Armed Home", "Armed Away"};
        securityModeBox = new JComboBox<>(securityModes);
        securityModeBox.setFont(new Font("SansSerif", Font.PLAIN, 12));
        securityModeBox.setBackground(Color.WHITE);
        securityModeBox.setForeground(TEXT);
        securityModeBox.addActionListener(e -> changeSecurityState());
        controls.add(securityModeBox);

        JButton addDeviceBtn = new JButton("Add Equipment");
        addDeviceBtn.addActionListener(e -> openAddDeviceDialog());
        styleButton(addDeviceBtn, new Color(48, 65, 91), Color.WHITE);
        controls.add(addDeviceBtn);

        JButton addRuleBtn = new JButton("Add Rule");
        addRuleBtn.addActionListener(e -> openAddRuleDialog());
        styleButton(addRuleBtn, BLUE, Color.WHITE);
        controls.add(addRuleBtn);

        JButton addScheduleBtn = new JButton("Add Schedule");
        addScheduleBtn.addActionListener(e -> openAddScheduleDialog());
        styleButton(addScheduleBtn, new Color(48, 65, 91), Color.WHITE);
        controls.add(addScheduleBtn);

        JButton manageRulesBtn = new JButton("Manage Rules");
        manageRulesBtn.addActionListener(e -> openManageRulesDialog());
        styleButton(manageRulesBtn, new Color(48, 65, 91), Color.WHITE);
        controls.add(manageRulesBtn);

        header.add(controls, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        JPanel alertsPanel = new JPanel();
        alertsPanel.setLayout(new BoxLayout(alertsPanel, BoxLayout.Y_AXIS));
        alertsPanel.setBackground(BACKGROUND);
        alertsPanel.setBorder(BorderFactory.createEmptyBorder(0, 22, 18, 22));

        securityAlertPanel = new JPanel(new BorderLayout(12, 0));
        securityAlertPanel.setBackground(new Color(255, 247, 235));
        securityAlertPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(246, 222, 188), 1, true),
                BorderFactory.createEmptyBorder(11, 14, 11, 14)));
        alertLabel = new JLabel(security.getAlertMessage());
        alertLabel.setForeground(new Color(145, 88, 30));
        alertLabel.setFont(new Font("SansSerif", Font.BOLD, 13));
        securityAlertPanel.add(alertLabel, BorderLayout.CENTER);

        JButton dismissBtn = new JButton("Dismiss Alert");
        dismissBtn.addActionListener(e -> {
            security.clearAlert();
            refreshUI();
        });
        styleButton(dismissBtn, new Color(255, 235, 210), new Color(120, 74, 25));
        securityAlertPanel.add(dismissBtn, BorderLayout.EAST);
        alertsPanel.add(securityAlertPanel);
        alertsPanel.add(Box.createVerticalStrut(8));

        smokeAlertsPanel = new JPanel();
        smokeAlertsPanel.setLayout(new FlowLayout(FlowLayout.LEFT, 8, 5));
        smokeAlertsPanel.setBackground(SURFACE);
        smokeAlertsPanel.setBorder(BorderFactory.createEmptyBorder(3, 8, 3, 8));
        JScrollPane smokeAlertsScrollPane = new JScrollPane(smokeAlertsPanel);
        smokeAlertsScrollPane.setBorder(BorderFactory.createLineBorder(BORDER));
        smokeAlertsScrollPane.getViewport().setBackground(SURFACE);
        smokeAlertsScrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        smokeAlertsScrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        smokeAlertsScrollPane.setPreferredSize(new Dimension(960, 78));
        alertsPanel.add(smokeAlertsScrollPane);
        add(alertsPanel, BorderLayout.SOUTH);

        JPanel mainPanel = new JPanel(new BorderLayout(0, 12));
        mainPanel.setBackground(BACKGROUND);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(18, 22, 12, 22));
        JPanel sectionHeader = new JPanel(new BorderLayout());
        sectionHeader.setOpaque(false);
        JLabel roomsTitle = new JLabel("YOUR SPACES");
        roomsTitle.setFont(new Font("SansSerif", Font.BOLD, 12));
        roomsTitle.setForeground(MUTED);
        sectionHeader.add(roomsTitle, BorderLayout.WEST);
        undoButton = new JButton("Undo last command");
        undoButton.setEnabled(false);
        undoButton.setToolTipText("Undo the most recently executed manual or automated command.");
        undoButton.addActionListener(e -> {
            hub.undoLastCommand();
            refreshUI();
        });
        styleButton(undoButton, new Color(239, 243, 251), new Color(55, 82, 133));
        sectionHeader.add(undoButton, BorderLayout.EAST);
        mainPanel.add(sectionHeader, BorderLayout.NORTH);

        roomsPanel = new JPanel();
        roomsPanel.setLayout(new GridLayout(0, 2, 14, 14));
        roomsPanel.setBackground(BACKGROUND);
        roomsPanel.setBorder(BorderFactory.createEmptyBorder(2, 2, 8, 2));
        JScrollPane roomsScrollPane = new JScrollPane(roomsPanel);
        roomsScrollPane.setBorder(BorderFactory.createEmptyBorder());
        roomsScrollPane.getViewport().setBackground(BACKGROUND);
        roomsScrollPane.getVerticalScrollBar().setUnitIncrement(16);
        mainPanel.add(roomsScrollPane, BorderLayout.CENTER);
        add(mainPanel, BorderLayout.CENTER);
    }

    private void styleButton(JButton button, Color background, Color foreground) {
        button.setFont(new Font("SansSerif", Font.BOLD, 11));
        button.setForeground(foreground);
        button.setBackground(background);
        button.setOpaque(true);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(background, 1, true),
                BorderFactory.createEmptyBorder(8, 11, 8, 11)));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    private JPanel createCard() {
        return createCard(null);
    }

    private JPanel createCard(LayoutManager layout) {
        JPanel card = new JPanel(layout);
        card.setBackground(SURFACE);
        return card;
    }

    private JLabel createStatusPill(String text, Color background, Color foreground) {
        JLabel label = new JLabel(text);
        label.setOpaque(true);
        label.setBackground(background);
        label.setForeground(foreground);
        label.setFont(new Font("SansSerif", Font.BOLD, 10));
        label.setBorder(BorderFactory.createEmptyBorder(5, 8, 5, 8));
        return label;
    }

    private void changeSecurityState() {
        String mode = (String) securityModeBox.getSelectedItem();
        if (mode.equals("Disarmed")) security.disarm();
        else if (mode.equals("Armed Home")) security.armHome();
        else if (mode.equals("Armed Away")) security.armAway();
        security.clearAlert();
    }

    private void openAddDeviceDialog() {
        JTextField roomNameField = new JTextField();
        JTextField deviceNameField = new JTextField();
        String[] types = {"Light", "AC", "Blinds", "Heat Sensor", "Light Sensor", "Motion Sensor", "Smoke Detector"};
        JComboBox<String> typeBox = new JComboBox<>(types);

        Object[] message = { "Room Name:", roomNameField, "Custom Name (Devices):", deviceNameField, "Type:", typeBox };

        if (JOptionPane.showConfirmDialog(this, message, "Add Equipment", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            String roomName = roomNameField.getText().trim();
            String deviceName = deviceNameField.getText().trim();
            String type = typeBox.getSelectedItem().toString();

            if (!roomName.isEmpty()) {
                RoomEnvironment room = simulator.getOrCreateRoom(roomName);

                if (type.equals("Heat Sensor") && !room.hasHeatSensor()) {
                    room.setHeatSensor(new SmartHeatSensor(roomName));
                } else if (type.equals("Light Sensor") && !room.hasLightSensor()) {
                    room.setLightSensor(new SmartLightSensor(roomName));
                } else if (type.equals("Motion Sensor") && !room.hasMotionSensor()) {
                    room.setMotionSensor(new SmartMotionSensor(roomName, security));
                } else if (type.equals("Smoke Detector") && !room.hasSmokeDetector()) {
                    room.setSmokeDetector(new SmartSmokeDetector(roomName));
                } else if (!type.contains("Sensor")) {
                    if (deviceName.isEmpty()) deviceName = type;
                    room.addDevice(DeviceFactory.createDevice(type.toLowerCase(), deviceName, roomName));
                } else {
                    JOptionPane.showMessageDialog(this, "Room already has this sensor type.");
                }
                refreshUI();
            }
        }
    }

    private void openAddRuleDialog() {
        if (simulator.getRooms().isEmpty()) return;

        JComboBox<String> roomBox = new JComboBox<>();
        for (RoomEnvironment room : simulator.getRooms()) roomBox.addItem(room.getRoomName());

        JComboBox<String> sensorBox = new JComboBox<>(new String[]{"Temperature", "Light Level"});
        JComboBox<String> operatorBox = new JComboBox<>(new String[]{">=", "<"});
        JTextField thresholdField = new JTextField("25.0");
        JTextField targetDeviceNameField = new JTextField();
        JComboBox<String> actionBox = new JComboBox<>(new String[]{"Turn ON", "Turn OFF"});

        Object[] message = { "Room:", roomBox, "Sensor:", sensorBox, "Condition:", operatorBox,
                "Value:", thresholdField, "Target Device Name:", targetDeviceNameField, "Action:", actionBox };

        if (JOptionPane.showConfirmDialog(this, message, "Add Rule", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            RoomEnvironment room = simulator.getOrCreateRoom((String) roomBox.getSelectedItem());
            String targetName = targetDeviceNameField.getText().trim();

            SmartDevice targetDevice = room.getDevices().stream()
                    .filter(d -> d.getName().equalsIgnoreCase(targetName)).findFirst().orElse(null);

            if (targetDevice == null) {
                JOptionPane.showMessageDialog(this, "Device '" + targetName + "' not found.");
                return;
            }

            try {
                double threshold = Double.parseDouble(thresholdField.getText());
                boolean isGreater = operatorBox.getSelectedItem().equals(">=");
                Predicate<Double> condition = val -> isGreater ? val >= threshold : val < threshold;

                Command cmd = actionBox.getSelectedItem().equals("Turn ON") ?
                        new TurnOnCommand(targetDevice) : new TurnOffCommand(targetDevice);

                AutomationRule rule = new AutomationRule("GUI Rule: " + targetName, condition, cmd, hub);

                if (sensorBox.getSelectedItem().equals("Temperature") && room.hasHeatSensor()) {
                    room.getHeatSensor().subscribe(rule);
                } else if (sensorBox.getSelectedItem().equals("Light Level") && room.hasLightSensor()) {
                    room.getLightSensor().subscribe(rule);
                } else {
                    JOptionPane.showMessageDialog(this, "Room missing required sensor.");
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Invalid threshold.");
            }
        }
    }

    private JPanel createTimeRuleItem(TimeRule rule, JDialog dialog) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT));
        p.add(new JLabel(rule.getRuleName()));
        JButton delBtn = new JButton("Delete");
        delBtn.addActionListener(e -> {
            simulator.getScheduler().removeRule(rule);
            dialog.dispose();
            openManageRulesDialog();
        });
        p.add(delBtn);
        return p;
    }

    private void openManageRulesDialog() {
        JDialog dialog = new JDialog(this, "Manage Rules", true);
        dialog.setSize(400, 400);
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        for (RoomEnvironment room : simulator.getRooms()) {
            if (room.hasHeatSensor()) {
                for (AutomationRule rule : room.getHeatSensor().getObservers()) {
                    panel.add(createRuleItem(rule, room.getHeatSensor(), dialog));
                }
            }
            if (room.hasLightSensor()) {
                for (AutomationRule rule : room.getLightSensor().getObservers()) {
                    panel.add(createRuleItem(rule, room.getLightSensor(), dialog));
                }
            }
        }

        for (TimeRule rule : simulator.getScheduler().getRules()) {
            panel.add(createTimeRuleItem(rule, dialog));
        }

        dialog.add(new JScrollPane(panel));
        dialog.setVisible(true);
    }

    private void openAddScheduleDialog() {
    if (simulator.getRooms().isEmpty()) return;

    JComboBox<String> roomBox = new JComboBox<>();
    for (RoomEnvironment room : simulator.getRooms()) roomBox.addItem(room.getRoomName());

    JTextField timeField = new JTextField("08:00");
    JTextField targetDeviceNameField = new JTextField();
    JComboBox<String> actionBox = new JComboBox<>(new String[]{"Turn ON", "Turn OFF"});

    Object[] message = {
        "Room:", roomBox,
        "Time (HH:MM, 10-min steps):", timeField,
        "Target Device Name:", targetDeviceNameField,
        "Action:", actionBox
    };

    if (JOptionPane.showConfirmDialog(this, message, "Add Schedule", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
        RoomEnvironment room = simulator.getOrCreateRoom((String) roomBox.getSelectedItem());
        String targetName = targetDeviceNameField.getText().trim();
        String targetTime = timeField.getText().trim();

        SmartDevice targetDevice = room.getDevices().stream()
                .filter(d -> d.getName().equalsIgnoreCase(targetName)).findFirst().orElse(null);

        if (targetDevice == null) {
            JOptionPane.showMessageDialog(this, "Device '" + targetName + "' not found.");
            return;
        }

        Command cmd = actionBox.getSelectedItem().equals("Turn ON") ?
                new TurnOnCommand(targetDevice) : new TurnOffCommand(targetDevice);

        String ruleName = "Schedule [" + targetTime + "]: " + room.getRoomName() + " " + targetName;
        TimeRule rule = new TimeRule(ruleName, targetTime, cmd, hub);
        simulator.getScheduler().addRule(rule);
    }
}

    private JPanel createRuleItem(AutomationRule rule, Object sensor, JDialog dialog) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT));
        p.add(new JLabel(rule.getRuleName()));
        JButton delBtn = new JButton("Delete");
        delBtn.addActionListener(e -> {
            if (sensor instanceof SmartHeatSensor) ((SmartHeatSensor)sensor).unsubscribe(rule);
            if (sensor instanceof SmartLightSensor) ((SmartLightSensor)sensor).unsubscribe(rule);
            dialog.dispose();
            openManageRulesDialog();
        });
        p.add(delBtn);
        return p;
    }

    public void refreshUI() {
        SwingUtilities.invokeLater(() -> {
            timeLabel.setText(simulator.getFormattedTime());
            undoButton.setEnabled(hub.canUndo());
            String securityMessage = security.getAlertMessage();
            alertLabel.setText(securityMessage);
            boolean hasSecurityAlert = !"No Alerts".equalsIgnoreCase(securityMessage);
            securityAlertPanel.setBackground(hasSecurityAlert
                    ? new Color(255, 239, 238)
                    : new Color(239, 248, 243));
            securityAlertPanel.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(hasSecurityAlert
                            ? new Color(245, 204, 201)
                            : new Color(205, 231, 215), 1, true),
                    BorderFactory.createEmptyBorder(11, 14, 11, 14)));
            alertLabel.setForeground(hasSecurityAlert
                    ? new Color(161, 52, 57)
                    : new Color(38, 112, 78));

            smokeAlertsPanel.removeAll();

            boolean smokeDetected = false;
            for (RoomEnvironment room : simulator.getRooms()) {
                if (room.hasSmokeDetector() && room.getSmokeDetector().getDetectorStatus()) {
                    smokeDetected = true;
                    JPanel smokeAlertPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
                    smokeAlertPanel.setBackground(new Color(255, 239, 238));
                    smokeAlertPanel.setBorder(BorderFactory.createCompoundBorder(
                            BorderFactory.createLineBorder(new Color(245, 204, 201), 1, true),
                            BorderFactory.createEmptyBorder(4, 8, 4, 8)));
                    JLabel smokeLabel = new JLabel("Smoke detected in " + room.getRoomName());
                    smokeLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
                    smokeLabel.setForeground(RED);
                    smokeAlertPanel.add(smokeLabel);

                    JButton turnOffSmokeAlertBtn = new JButton("Turn Off");
                    turnOffSmokeAlertBtn.addActionListener(e -> {
                        room.getSmokeDetector().setDetectorStatus(false);
                        refreshUI();
                    });
                    styleButton(turnOffSmokeAlertBtn, RED, Color.WHITE);
                    smokeAlertPanel.add(turnOffSmokeAlertBtn);
                    smokeAlertsPanel.add(smokeAlertPanel);
                }
            }

            if (!smokeDetected) {
                JLabel safeLabel = new JLabel("No smoke detected");
                safeLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
                safeLabel.setForeground(MUTED);
                smokeAlertsPanel.add(safeLabel);
            }
            smokeAlertsPanel.revalidate();
            smokeAlertsPanel.repaint();

            roomsPanel.removeAll();

            if (simulator.getRooms().isEmpty()) {
                JPanel emptyState = createCard(new BorderLayout());
                emptyState.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(BORDER, 1, true),
                        BorderFactory.createEmptyBorder(24, 22, 24, 22)));
                JLabel emptyMessage = new JLabel(
                        "<html><b>Your home is ready to set up</b><br><span style='color:#6f7c8f'>"
                                + "Add equipment to create your first room.</span></html>");
                emptyMessage.setFont(new Font("SansSerif", Font.PLAIN, 14));
                emptyMessage.setForeground(TEXT);
                emptyState.add(emptyMessage, BorderLayout.CENTER);
                roomsPanel.add(emptyState);
            }

            for (RoomEnvironment room : simulator.getRooms()) {
                JPanel roomBox = createCard();
                roomBox.setLayout(new BoxLayout(roomBox, BoxLayout.Y_AXIS));
                roomBox.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(BORDER, 1, true),
                        BorderFactory.createEmptyBorder(16, 16, 14, 16)));

                JPanel roomHeader = new JPanel(new BorderLayout(8, 0));
                roomHeader.setOpaque(false);
                JLabel roomName = new JLabel(room.getRoomName());
                roomName.setFont(new Font("SansSerif", Font.BOLD, 17));
                roomName.setForeground(TEXT);
                roomHeader.add(roomName, BorderLayout.WEST);
                JLabel deviceCount = new JLabel(room.getDevices().size() + " device"
                        + (room.getDevices().size() == 1 ? "" : "s"));
                deviceCount.setFont(new Font("SansSerif", Font.PLAIN, 11));
                deviceCount.setForeground(MUTED);
                roomHeader.add(deviceCount, BorderLayout.EAST);
                roomBox.add(roomHeader);
                roomBox.add(Box.createVerticalStrut(12));

                if (room.hasHeatSensor()) {
                    JPanel temperatureRow = new JPanel(new BorderLayout());
                    temperatureRow.setOpaque(false);
                    JLabel temperatureTitle = new JLabel("TEMPERATURE");
                    temperatureTitle.setFont(new Font("SansSerif", Font.BOLD, 10));
                    temperatureTitle.setForeground(MUTED);
                    JLabel temperatureValue = new JLabel(String.format("%.1f°C", room.getCurrentTemp()));
                    temperatureValue.setFont(new Font("SansSerif", Font.BOLD, 17));
                    temperatureValue.setForeground(TEXT);
                    temperatureRow.add(temperatureTitle, BorderLayout.WEST);
                    temperatureRow.add(temperatureValue, BorderLayout.EAST);
                    roomBox.add(temperatureRow);
                    roomBox.add(Box.createVerticalStrut(10));
                }

                JPanel sensorTags = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
                sensorTags.setOpaque(false);
                if (room.hasHeatSensor()) sensorTags.add(createStatusPill("HEAT", new Color(255, 242, 226), new Color(160, 101, 34)));
                if (room.hasLightSensor()) sensorTags.add(createStatusPill("LIGHT", new Color(255, 248, 218), new Color(139, 112, 24)));
                if (room.hasMotionSensor()) sensorTags.add(createStatusPill("MOTION", new Color(234, 240, 255), new Color(64, 92, 163)));
                if (room.hasSmokeDetector()) sensorTags.add(createStatusPill("SMOKE", new Color(255, 235, 235), RED));
                if (sensorTags.getComponentCount() > 0) {
                    roomBox.add(sensorTags);
                    roomBox.add(Box.createVerticalStrut(12));
                }

                if (!room.getDevices().isEmpty()) {
                    JSeparator separator = new JSeparator();
                    separator.setForeground(BORDER);
                    roomBox.add(separator);
                    roomBox.add(Box.createVerticalStrut(8));
                }

                for (SmartDevice device : room.getDevices()) {
                    JPanel devicePanel = new JPanel(new BorderLayout(8, 0));
                    devicePanel.setOpaque(false);
                    devicePanel.setBorder(BorderFactory.createEmptyBorder(5, 0, 5, 0));
                    JLabel deviceName = new JLabel(device.getName());
                    deviceName.setFont(new Font("SansSerif", Font.PLAIN, 13));
                    deviceName.setForeground(TEXT);
                    devicePanel.add(deviceName, BorderLayout.CENTER);

                    boolean deviceIsOn = device.getStatus().equals("ON") || device.getStatus().contains("ON");
                    JLabel status = createStatusPill(device.getStatus(),
                            deviceIsOn ? new Color(228, 246, 237) : new Color(238, 241, 245),
                            deviceIsOn ? GREEN : MUTED);
                    JPanel deviceActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
                    deviceActions.setOpaque(false);
                    deviceActions.add(status);

                    JButton toggleBtn = new JButton("Toggle");
                    styleButton(toggleBtn, new Color(239, 243, 251), new Color(55, 82, 133));
                    toggleBtn.addActionListener(e -> {
                        if (device.getStatus().equals("ON") || device.getStatus().contains("ON")) {
                            hub.executeCommand(new TurnOffCommand(device));
                        } else {
                            hub.executeCommand(new TurnOnCommand(device));
                        }
                        refreshUI();
                    });
                    deviceActions.add(toggleBtn);
                    devicePanel.add(deviceActions, BorderLayout.EAST);
                    roomBox.add(devicePanel);
                }
                roomsPanel.add(roomBox);
            }
            roomsPanel.revalidate();
            roomsPanel.repaint();
        });
    }
}