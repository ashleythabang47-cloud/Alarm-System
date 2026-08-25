import javax.sound.sampled.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.plaf.basic.BasicScrollBarUI;
import java.awt.*;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.StringSelection;
import java.awt.datatransfer.Transferable;
import java.awt.dnd.DnDConstants;
import java.awt.event.ActionEvent;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class Main extends JFrame {
    private final JLabel currentTimeLabel = new JLabel("--:--:--");
    private final JLabel nextAlarmLabel = new JLabel("Next alarm: none");
    private final JLabel alarmStatusLabel = new JLabel("Alarm ready");
    private final JTextField hourField = new JTextField("07", 2);
    private final JTextField minuteField = new JTextField("30", 2);
    private final JCheckBox[] dayCheckBoxes = new JCheckBox[7];
    private final DefaultListModel<String> savedAlarmsModel = new DefaultListModel<>();
    private final JList<String> savedAlarmsList = new JList<>(savedAlarmsModel);
    private final JPanel dropZone = new JPanel();
    private final JComboBox<String> toneSelector = new JComboBox<>(new String[] {
            "Morning Chime",
            "Soft Beep",
            "Classic Alarm",
            "Custom File"
    });

    private final List<AlarmEntry> alarms = new ArrayList<>();
    private File customToneFile;
    private Clip activeClip;

    private static final Color BACKGROUND = new Color(26, 33, 52);
    private static final Color PANEL = new Color(40, 52, 76);
    private static final Color ACCENT = new Color(255, 162, 77);
    private static final Color ACCENT_SOFT = new Color(255, 208, 146);
    private static final Color TEXT = new Color(245, 246, 250);
    private static final Color MUTED = new Color(178, 192, 215);
    private static final Color SUCCESS = new Color(69, 188, 165);

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Main::new);
    }

    public Main() {
        setTitle("Smart Alarm System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(980, 680);
        setMinimumSize(new Dimension(860, 620));
        setLocationRelativeTo(null);
        setResizable(true);
        setContentPane(buildMainPanel());
        setLookAndFeel();
        installClockTimer();
        installAlarmChecker();
        installDragTargets();
        setVisible(true);
    }

    private JPanel buildMainPanel() {
        JPanel root = new JPanel(new BorderLayout(18, 18));
        root.setBackground(BACKGROUND);
        root.setBorder(new EmptyBorder(22, 22, 22, 22));

        JPanel leftPanel = new JPanel();
        leftPanel.setLayout(new BoxLayout(leftPanel, BoxLayout.Y_AXIS));
        leftPanel.setBackground(BACKGROUND);
        leftPanel.setBorder(new EmptyBorder(10, 0, 0, 0));

        leftPanel.add(createClockCard());
        leftPanel.add(Box.createVerticalStrut(16));
        leftPanel.add(createDayPickerCard());
        leftPanel.add(Box.createVerticalStrut(16));
        leftPanel.add(createDropCard());

        JPanel rightPanel = new JPanel();
        rightPanel.setLayout(new BoxLayout(rightPanel, BoxLayout.Y_AXIS));
        rightPanel.setBackground(BACKGROUND);
        rightPanel.setBorder(new EmptyBorder(10, 0, 0, 0));

        rightPanel.add(createAlarmCard());
        rightPanel.add(Box.createVerticalStrut(18));
        rightPanel.add(createQuickTimeCard());
        rightPanel.add(Box.createVerticalStrut(18));
        rightPanel.add(createSavedAlarmCard());

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, leftPanel, rightPanel);
        splitPane.setBorder(null);
        splitPane.setBackground(BACKGROUND);
        splitPane.setDividerSize(10);
        splitPane.setDividerLocation(470);
        splitPane.setEnabled(false);
        root.add(splitPane, BorderLayout.CENTER);
        return root;
    }

    private JPanel createClockCard() {
        JPanel panel = new JPanel();
        panel.setBackground(PANEL);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(104, 121, 158), 1),
                new EmptyBorder(18, 18, 18, 18)
        ));
        panel.setLayout(new BorderLayout(12, 12));

        JLabel title = createTitleLabel("Current time");
        currentTimeLabel.setFont(new Font("Segoe UI", Font.BOLD, 42));
        currentTimeLabel.setForeground(TEXT);
        currentTimeLabel.setHorizontalAlignment(SwingConstants.CENTER);

        JPanel statusPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        statusPanel.setOpaque(false);
        statusPanel.add(alarmStatusLabel);
        alarmStatusLabel.setForeground(SUCCESS);
        alarmStatusLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));

        panel.add(title, BorderLayout.NORTH);
        panel.add(currentTimeLabel, BorderLayout.CENTER);
        panel.add(statusPanel, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel createDayPickerCard() {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setLayout(new BorderLayout(10, 10));

        JLabel title = createTitleLabel("Repeat on");
        JPanel dayGrid = new JPanel(new GridLayout(2, 4, 10, 10));
        dayGrid.setOpaque(false);

        String[] dayNames = {"Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"};
        int[] calendarDays = {Calendar.MONDAY, Calendar.TUESDAY, Calendar.WEDNESDAY, Calendar.THURSDAY,
                Calendar.FRIDAY, Calendar.SATURDAY, Calendar.SUNDAY};

        for (int i = 0; i < dayNames.length; i++) {
            JCheckBox checkBox = new JCheckBox(dayNames[i]);
            checkBox.setForeground(TEXT);
            checkBox.setBackground(PANEL);
            checkBox.setFocusPainted(false);
            checkBox.setOpaque(false);
            checkBox.setFont(new Font("Segoe UI", Font.PLAIN, 15));
            dayCheckBoxes[i] = checkBox;
            dayCheckBoxes[i].setSelected(i == 0 || i == 4);
            dayGrid.add(dayCheckBoxes[i]);
            dayCheckBoxes[i].setActionCommand(String.valueOf(calendarDays[i]));
        }

        panel.add(title, BorderLayout.NORTH);
        panel.add(dayGrid, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createDropCard() {
        JPanel panel = new JPanel();
        panel.setBackground(PANEL);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(104, 121, 158), 1),
                new EmptyBorder(18, 18, 18, 18)
        ));
        panel.setLayout(new BorderLayout(12, 12));

        JLabel title = createTitleLabel("Drag a time here");
        dropZone.setBackground(new Color(68, 85, 108));
        dropZone.setBorder(new LineBorder(new Color(131, 153, 188), 1, true));
        dropZone.setPreferredSize(new Dimension(300, 120));
        dropZone.setLayout(new BorderLayout());
        dropZone.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JLabel dropLabel = new JLabel("Drop alarm time", SwingConstants.CENTER);
        dropLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        dropLabel.setForeground(ACCENT_SOFT);
        dropZone.add(dropLabel, BorderLayout.CENTER);

        dropZone.setTransferHandler(new TransferHandler() {
            @Override
            public boolean canImport(TransferSupport support) {
                return support.isDataFlavorSupported(DataFlavor.stringFlavor) && support.getComponent() == dropZone;
            }

            @Override
            public boolean importData(TransferSupport support) {
                if (!canImport(support)) {
                    return false;
                }
                try {
                    String data = (String) support.getTransferable().getTransferData(DataFlavor.stringFlavor);
                    applyTimeFromString(data);
                    return true;
                } catch (Exception ex) {
                    return false;
                }
            }
        });

        panel.add(title, BorderLayout.NORTH);
        panel.add(dropZone, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createAlarmCard() {
        JPanel panel = new JPanel();
        panel.setBackground(PANEL);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(104, 121, 158), 1),
                new EmptyBorder(18, 18, 18, 18)
        ));
        panel.setLayout(new BorderLayout(12, 12));

        JLabel title = createTitleLabel("Set alarm time");

        JPanel fieldPanel = new JPanel(new GridLayout(1, 2, 12, 0));
        fieldPanel.setOpaque(false);
        fieldPanel.add(createClockField("Hour", hourField));
        fieldPanel.add(createClockField("Minute", minuteField));

        JPanel tonePanel = new JPanel(new BorderLayout(8, 8));
        tonePanel.setOpaque(false);
        JLabel toneLabel = new JLabel("Ringtone");
        toneLabel.setForeground(MUTED);
        toneLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        toneSelector.setBackground(new Color(52, 68, 93));
        toneSelector.setForeground(TEXT);
        toneSelector.setFocusable(false);
        tonePanel.add(toneLabel, BorderLayout.NORTH);
        tonePanel.add(toneSelector, BorderLayout.CENTER);

        JButton setAlarmButton = new JButton("Set Alarm");
        setAlarmButton.setBackground(ACCENT);
        setAlarmButton.setForeground(new Color(34, 32, 41));
        setAlarmButton.setFocusPainted(false);
        setAlarmButton.setFont(new Font("Segoe UI", Font.BOLD, 16));
        setAlarmButton.addActionListener(this::addAlarmFromFields);

        JPanel actions = new JPanel();
        actions.setOpaque(false);
        actions.setLayout(new BoxLayout(actions, BoxLayout.Y_AXIS));
        actions.add(tonePanel);
        actions.add(Box.createVerticalStrut(8));
        actions.add(setAlarmButton);

        nextAlarmLabel.setForeground(ACCENT_SOFT);
        nextAlarmLabel.setFont(new Font("Segoe UI", Font.BOLD, 15));
        nextAlarmLabel.setHorizontalAlignment(SwingConstants.CENTER);

        panel.add(title, BorderLayout.NORTH);
        panel.add(fieldPanel, BorderLayout.CENTER);
        panel.add(actions, BorderLayout.SOUTH);
        panel.add(nextAlarmLabel, BorderLayout.EAST);
        return panel;
    }

    private JPanel createQuickTimeCard() {
        JPanel panel = new JPanel();
        panel.setBackground(PANEL);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(104, 121, 158), 1),
                new EmptyBorder(18, 18, 18, 18)
        ));
        panel.setLayout(new BorderLayout(12, 10));

        JLabel title = createTitleLabel("Preset times");
        JPanel quickWrap = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        quickWrap.setOpaque(false);

        String[] presets = {"06:30", "07:00", "07:30", "08:00", "09:00", "10:15"};
        for (String preset : presets) {
            JLabel chip = new JLabel(preset, SwingConstants.CENTER);
            chip.setOpaque(true);
            chip.setBackground(new Color(90, 119, 161));
            chip.setForeground(TEXT);
            chip.setBorder(new EmptyBorder(8, 16, 8, 16));
            chip.setFont(new Font("Segoe UI", Font.BOLD, 14));
            chip.setCursor(Cursor.getPredefinedCursor(Cursor.MOVE_CURSOR));
            chip.setTransferHandler(new TransferHandler() {
                @Override
                protected Transferable createTransferable(JComponent c) {
                    return new StringSelection(preset);
                }

                @Override
                public int getSourceActions(JComponent c) {
                    return DnDConstants.ACTION_COPY;
                }
            });
            chip.addMouseListener(new java.awt.event.MouseAdapter() {
                public void mousePressed(java.awt.event.MouseEvent e) {
                    JComponent c = (JComponent) e.getSource();
                    c.getTransferHandler().exportAsDrag(c, e, TransferHandler.COPY);
                }
            });
            quickWrap.add(chip);
        }

        panel.add(title, BorderLayout.NORTH);
        panel.add(quickWrap, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createSavedAlarmCard() {
        JPanel panel = new JPanel();
        panel.setBackground(PANEL);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(104, 121, 158), 1),
                new EmptyBorder(18, 18, 18, 18)
        ));
        panel.setLayout(new BorderLayout(10, 10));

        JLabel title = createTitleLabel("Stored times");
        savedAlarmsList.setBackground(new Color(52, 68, 93));
        savedAlarmsList.setForeground(TEXT);
        savedAlarmsList.setSelectionBackground(ACCENT);
        savedAlarmsList.setSelectionForeground(new Color(40, 44, 52));
        savedAlarmsList.setBorder(new EmptyBorder(8, 8, 8, 8));
        savedAlarmsList.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean isSelected, boolean cellHasFocus) {
                JLabel label = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                label.setBackground(new Color(52, 68, 93));
                label.setBorder(new EmptyBorder(6, 10, 6, 10));
                label.setFont(new Font("Segoe UI", Font.PLAIN, 15));
                return label;
            }
        });

        JScrollPane scrollPane = new JScrollPane(savedAlarmsList);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setBackground(new Color(52, 68, 93));
        scrollPane.getVerticalScrollBar().setUI(new BasicScrollBarUI() {
            @Override
            protected void configureScrollBarColors() {
                this.thumbColor = new Color(122, 147, 189);
                this.trackColor = new Color(52, 68, 93);
            }
        });

        JButton removeButton = new JButton("Remove selected");
        removeButton.setBackground(new Color(238, 111, 111));
        removeButton.setForeground(new Color(30, 25, 37));
        removeButton.setFocusPainted(false);
        removeButton.addActionListener(e -> removeSelectedAlarm());

        panel.add(title, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(removeButton, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel createClockField(String labelText, JTextField field) {
        JPanel panel = new JPanel();
        panel.setLayout(new BorderLayout(6, 3));
        panel.setBackground(new Color(30, 42, 62));
        panel.setBorder(new EmptyBorder(8, 8, 8, 8));

        JLabel label = new JLabel(labelText, SwingConstants.CENTER);
        label.setForeground(MUTED);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        field.setBackground(new Color(62, 82, 111));
        field.setForeground(TEXT);
        field.setCaretColor(TEXT);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(120, 142, 181), 1),
                new EmptyBorder(8, 8, 8, 8)
        ));
        field.setHorizontalAlignment(SwingConstants.CENTER);
        field.setFont(new Font("Segoe UI", Font.BOLD, 24));

        panel.add(label, BorderLayout.NORTH);
        panel.add(field, BorderLayout.CENTER);
        return panel;
    }

    private JLabel createTitleLabel(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(TEXT);
        label.setFont(new Font("Segoe UI", Font.BOLD, 18));
        return label;
    }

    private void setLookAndFeel() {
        UIManager.put("Label.foreground", TEXT);
        UIManager.put("Panel.background", PANEL);
        UIManager.put("Button.background", ACCENT);
        UIManager.put("Button.foreground", new Color(34, 32, 41));
        UIManager.put("CheckBox.foreground", TEXT);
        UIManager.put("ComboBox.background", new Color(52, 68, 93));
        UIManager.put("ComboBox.foreground", TEXT);
        UIManager.put("ComboBox.selectionBackground", ACCENT);
        UIManager.put("ComboBox.selectionForeground", new Color(28, 25, 32));
    }

    private void installClockTimer() {
        Timer timer = new Timer(1000, e -> {
            Calendar now = Calendar.getInstance();
            String timeText = String.format("%02d:%02d:%02d",
                    now.get(Calendar.HOUR_OF_DAY),
                    now.get(Calendar.MINUTE),
                    now.get(Calendar.SECOND));
            currentTimeLabel.setText(timeText);
        });
        timer.start();
    }

    private void installAlarmChecker() {
        Timer checker = new Timer(2000, e -> checkForMatchingAlarm());
        checker.start();
    }

    private void addAlarmFromFields(ActionEvent e) {
        try {
            int hour = Integer.parseInt(hourField.getText().trim());
            int minute = Integer.parseInt(minuteField.getText().trim());
            if (hour < 0 || hour > 23 || minute < 0 || minute > 59) {
                JOptionPane.showMessageDialog(this, "Please enter a valid time between 00:00 and 23:59.");
                return;
            }

            Set<Integer> selectedDays = new HashSet<>();
            for (int i = 0; i < dayCheckBoxes.length; i++) {
                if (dayCheckBoxes[i].isSelected()) {
                    selectedDays.add(dayIndexToCalendarValue(i));
                }
            }

            if (selectedDays.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Select at least one day for the alarm.");
                return;
            }

            String label = formatAlarmLabel(hour, minute, selectedDays);
            AlarmEntry entry = new AlarmEntry(hour, minute, selectedDays, label);
            alarms.add(entry);
            savedAlarmsModel.addElement(label);
            updateNextAlarmText();
            JOptionPane.showMessageDialog(this, "Alarm set for " + label);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Time fields should contain numbers only.");
        }
    }

    private void removeSelectedAlarm() {
        int selectedIndex = savedAlarmsList.getSelectedIndex();
        if (selectedIndex >= 0) {
            alarms.remove(selectedIndex);
            savedAlarmsModel.remove(selectedIndex);
            updateNextAlarmText();
        }
    }

    private void applyTimeFromString(String value) {
        try {
            String[] parts = value.trim().split(":");
            if (parts.length != 2) {
                return;
            }
            int hour = Integer.parseInt(parts[0]);
            int minute = Integer.parseInt(parts[1]);
            if (hour < 0 || hour > 23 || minute < 0 || minute > 59) {
                return;
            }
            hourField.setText(String.format("%02d", hour));
            minuteField.setText(String.format("%02d", minute));
            dropZone.removeAll();
            JLabel doneLabel = new JLabel("Time set: " + String.format("%02d:%02d", hour, minute), SwingConstants.CENTER);
            doneLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
            doneLabel.setForeground(ACCENT_SOFT);
            dropZone.add(doneLabel, BorderLayout.CENTER);
            dropZone.revalidate();
            dropZone.repaint();
        } catch (Exception ignored) {
        }
    }

    private void checkForMatchingAlarm() {
        Calendar now = Calendar.getInstance();
        int currentHour = now.get(Calendar.HOUR_OF_DAY);
        int currentMinute = now.get(Calendar.MINUTE);
        int currentDay = now.get(Calendar.DAY_OF_WEEK);

        for (AlarmEntry alarm : alarms) {
            if (!alarm.days.contains(currentDay)) {
                continue;
            }
            if (alarm.hour == currentHour && alarm.minute == currentMinute && now.get(Calendar.SECOND) == 0) {
                ringAlarm(alarm);
                return;
            }
        }
    }

    private void ringAlarm(AlarmEntry alarm) {
        alarmStatusLabel.setText("Alarm ringing: " + alarm.label);
        alarmStatusLabel.setForeground(new Color(255, 205, 94));
        playSelectedTone();
        JOptionPane.showMessageDialog(this,
                "Alarm triggered for " + alarm.label + "!",
                "Wake up!",
                JOptionPane.INFORMATION_MESSAGE);
        stopAlarmSound();
        alarmStatusLabel.setText("Alarm ready");
        alarmStatusLabel.setForeground(SUCCESS);
    }

    private void updateNextAlarmText() {
        if (alarms.isEmpty()) {
            nextAlarmLabel.setText("Next alarm: none");
            return;
        }

        AlarmEntry next = alarms.get(0);
        Calendar now = Calendar.getInstance();
        int today = now.get(Calendar.DAY_OF_WEEK);
        int nextDay = findNearestDay(next.days, today);
        String label = String.format("Next alarm: %s on %s", formatTime(next.hour, next.minute), dayCode(nextDay));
        nextAlarmLabel.setText(label);
    }

    private void playSelectedTone() {
        stopAlarmSound();
        String chosenTone = (String) toneSelector.getSelectedItem();
        try {
            if (chosenTone != null && chosenTone.equals("Custom File") && customToneFile != null && customToneFile.exists()) {
                playAudioFile(customToneFile);
                return;
            }
            playSynthTone(chosenTone);
        } catch (Exception ex) {
            playSynthTone("Morning Chime");
        }
    }

    private void playSynthTone(String toneName) {
        int frequency = 880;
        int durationMs = 1200;

        switch (toneName) {
            case "Soft Beep" -> { frequency = 660; durationMs = 900; }
            case "Classic Alarm" -> { frequency = 1040; durationMs = 1500; }
            default -> { frequency = 784; durationMs = 1100; }
        }

        try {
            AudioFormat format = new AudioFormat(44100f, 16, 1, true, false);
            byte[] data = generateToneData(frequency, durationMs, format);
            DataLine.Info info = new DataLine.Info(SourceDataLine.class, format);
            SourceDataLine line = (SourceDataLine) AudioSystem.getLine(info);
            line.open(format);
            line.start();
            line.write(data, 0, data.length);
            line.drain();
            line.stop();
            line.close();
        } catch (LineUnavailableException ex) {
            ex.printStackTrace();
        }
    }

    private byte[] generateToneData(int frequency, int durationMs, AudioFormat format) {
        int sampleRate = (int) format.getSampleRate();
        int totalSamples = (int) ((durationMs / 1000.0) * sampleRate);
        byte[] buf = new byte[totalSamples * 2];
        double amplitude = 0.6;
        for (int i = 0; i < totalSamples; i++) {
            double time = (double) i / sampleRate;
            double sine = Math.sin(2.0 * Math.PI * frequency * time) * amplitude;
            short sample = (short) (sine * 32767);
            buf[i * 2] = (byte) (sample & 0xff);
            buf[i * 2 + 1] = (byte) ((sample >> 8) & 0xff);
        }
        return buf;
    }

    private void playAudioFile(File audioFile) {
        try {
            AudioInputStream audioStream = AudioSystem.getAudioInputStream(audioFile);
            activeClip = AudioSystem.getClip();
            activeClip.open(audioStream);
            activeClip.start();
        } catch (UnsupportedAudioFileException | IOException | LineUnavailableException ex) {
            playSynthTone("Morning Chime");
        }
    }

    private void stopAlarmSound() {
        if (activeClip != null && activeClip.isRunning()) {
            activeClip.stop();
        }
        if (activeClip != null) {
            activeClip.close();
            activeClip = null;
        }
    }

    private int dayIndexToCalendarValue(int index) {
        return switch (index) {
            case 0 -> Calendar.MONDAY;
            case 1 -> Calendar.TUESDAY;
            case 2 -> Calendar.WEDNESDAY;
            case 3 -> Calendar.THURSDAY;
            case 4 -> Calendar.FRIDAY;
            case 5 -> Calendar.SATURDAY;
            default -> Calendar.SUNDAY;
        };
    }

    private String formatAlarmLabel(int hour, int minute, Set<Integer> days) {
        StringBuilder daysText = new StringBuilder();
        for (int i = 0; i < dayCheckBoxes.length; i++) {
            if (days.contains(dayIndexToCalendarValue(i))) {
                if (daysText.length() > 0) {
                    daysText.append(", ");
                }
                daysText.append(dayCheckBoxes[i].getText());
            }
        }
        return formatTime(hour, minute) + " on " + daysText;
    }

    private String formatTime(int hour, int minute) {
        return String.format("%02d:%02d", hour, minute);
    }

    private String dayCode(int calendarDay) {
        return switch (calendarDay) {
            case Calendar.MONDAY -> "Mon";
            case Calendar.TUESDAY -> "Tue";
            case Calendar.WEDNESDAY -> "Wed";
            case Calendar.THURSDAY -> "Thu";
            case Calendar.FRIDAY -> "Fri";
            case Calendar.SATURDAY -> "Sat";
            default -> "Sun";
        };
    }

    private int findNearestDay(Set<Integer> days, int currentDay) {
        for (int i = 0; i < 7; i++) {
            int candidate = ((currentDay - Calendar.SUNDAY + i) % 7) + Calendar.SUNDAY;
            if (days.contains(candidate)) {
                return candidate;
            }
        }
        return currentDay;
    }

    private void installDragTargets() {
        toneSelector.addActionListener(e -> {
            if ("Custom File".equals(toneSelector.getSelectedItem())) {
                JFileChooser chooser = new JFileChooser();
                chooser.setFileFilter(new FileNameExtensionFilter("Audio Files", "wav", "au", "aiff"));
                int result = chooser.showOpenDialog(this);
                if (result == JFileChooser.APPROVE_OPTION) {
                    customToneFile = chooser.getSelectedFile();
                } else {
                    toneSelector.setSelectedItem("Morning Chime");
                }
            }
        });
    }

    private static class AlarmEntry {
        private final int hour;
        private final int minute;
        private final Set<Integer> days;
        private final String label;

        private AlarmEntry(int hour, int minute, Set<Integer> days, String label) {
            this.hour = hour;
            this.minute = minute;
            this.days = days;
            this.label = label;
        }
    }
}
