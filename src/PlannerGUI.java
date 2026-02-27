import java.awt.*;
import java.time.LocalDate;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class PlannerGUI extends JFrame {

    private final Planner planner = new Planner();
    private static final String DATA_FILE = "planner_data.txt";

    // 🔥 DARK PURPLE THEME
    private static final Color BG = new Color(38, 18, 68);
    private static final Color CARD = new Color(58, 28, 113);
    private static final Color INPUT = new Color(75, 40, 140);
    private static final Color PURPLE = new Color(139, 92, 246);
    private static final Color PURPLE_DARK = new Color(91, 33, 182);
    private static final Color PINK = new Color(236, 72, 153);
    private static final Color TEXT_LIGHT = new Color(240, 230, 255);

    private final DefaultListModel<String> subjectListModel = new DefaultListModel<>();
    private final JList<String> subjectList = new JList<>(subjectListModel);
    private final JComboBox<String> subjectDropdown = new JComboBox<>();

    private final JTextField subjectNameField = new JTextField();
    private final JTextField targetHoursField = new JTextField();
    private final JTextField minutesField = new JTextField();
    private final JTextField dateField = new JTextField();

    private final JTextArea reportArea = new JTextArea();

    public PlannerGUI() {
        super("💜 Smart Study Planner");

        try { planner.load(DATA_FILE); } catch (Exception ignored) {}

        buildUI();
        refreshSubjects();
        refreshReport();

        setSize(950, 560);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setVisible(true);
    }

    private void buildUI() {

        JPanel root = new JPanel(new BorderLayout(15, 15));
        root.setBorder(new EmptyBorder(15, 15, 15, 15));
        root.setBackground(BG);
        add(root);

        // LEFT PANEL
        JPanel left = cardPanel(new BorderLayout(10, 10));
        JLabel leftTitle = new JLabel("📚 Subjects");
        leftTitle.setForeground(TEXT_LIGHT);
        left.add(leftTitle, BorderLayout.NORTH);

        styleList(subjectList);
        left.add(new JScrollPane(subjectList), BorderLayout.CENTER);

        JPanel addPanel = new JPanel(new GridLayout(0, 1, 8, 8));
        addPanel.setBackground(CARD);

        addPanel.add(styledLabel("Subject name:"));
        styleField(subjectNameField);
        addPanel.add(subjectNameField);

        addPanel.add(styledLabel("Target hours/week:"));
        styleField(targetHoursField);
        addPanel.add(targetHoursField);

        JButton addBtn = styledButton("Add Subject", PURPLE);
        addBtn.addActionListener(e -> onAddSubject());
        addPanel.add(addBtn);

        JButton removeBtn = styledButton("Remove Selected", PINK);
        removeBtn.addActionListener(e -> onRemoveSelected());
        addPanel.add(removeBtn);

        JButton clearBtn = styledButton("Clear All", PURPLE_DARK);
        clearBtn.addActionListener(e -> onClearAll());
        addPanel.add(clearBtn);

        left.add(addPanel, BorderLayout.SOUTH);

        // CENTER PANEL
        JPanel center = cardPanel(new BorderLayout(10, 10));
        JLabel centerTitle = new JLabel("⏱ Log Study Session");
        centerTitle.setForeground(TEXT_LIGHT);
        center.add(centerTitle, BorderLayout.NORTH);

        JPanel logPanel = new JPanel(new GridLayout(0, 1, 8, 8));
        logPanel.setBackground(CARD);

        logPanel.add(styledLabel("Subject:"));
        styleDropdown(subjectDropdown);
        logPanel.add(subjectDropdown);

        logPanel.add(styledLabel("Minutes studied:"));
        styleField(minutesField);
        logPanel.add(minutesField);

        logPanel.add(styledLabel("Date (YYYY-MM-DD) or blank:"));
        styleField(dateField);
        logPanel.add(dateField);

        JButton logBtn = styledButton("Log Session", PURPLE);
        logBtn.addActionListener(e -> onLogSession());
        logPanel.add(logBtn);

        JButton saveBtn = styledButton("Save Now", PURPLE_DARK);
        saveBtn.addActionListener(e -> onSave());
        logPanel.add(saveBtn);

        center.add(logPanel);

        // RIGHT PANEL
        JPanel right = cardPanel(new BorderLayout(10, 10));
        JLabel rightTitle = new JLabel("📊 Weekly Report");
        rightTitle.setForeground(TEXT_LIGHT);
        right.add(rightTitle, BorderLayout.NORTH);

        styleReport(reportArea);
        right.add(new JScrollPane(reportArea), BorderLayout.CENTER);

        JPanel reportButtons = new JPanel();
        reportButtons.setBackground(CARD);

        JButton refreshBtn = styledButton("Refresh", PURPLE);
        refreshBtn.addActionListener(e -> refreshReport());

        JButton suggestBtn = styledButton("Suggestion", PINK);
        suggestBtn.addActionListener(e -> showSuggestion());

        reportButtons.add(refreshBtn);
        reportButtons.add(suggestBtn);

        right.add(reportButtons, BorderLayout.SOUTH);

        root.add(left, BorderLayout.WEST);
        root.add(center, BorderLayout.CENTER);
        root.add(right, BorderLayout.EAST);

        left.setPreferredSize(new Dimension(280, 0));
        center.setPreferredSize(new Dimension(320, 0));
        right.setPreferredSize(new Dimension(340, 0));

        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override public void windowClosing(java.awt.event.WindowEvent e) {
                onSave();
            }
        });
    }

    private JPanel cardPanel(LayoutManager layout) {
        JPanel p = new JPanel(layout);
        p.setBackground(CARD);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(120, 80, 200), 1),
                new EmptyBorder(15, 15, 15, 15)
        ));
        return p;
    }

    private JLabel styledLabel(String text) {
        JLabel l = new JLabel(text);
        l.setForeground(TEXT_LIGHT);
        return l;
    }

    private JButton styledButton(String text, Color bg) {
        JButton b = new JButton(text);
        b.setBackground(bg);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return b;
    }

    private void styleField(JTextField field) {
        field.setBackground(INPUT);
        field.setForeground(TEXT_LIGHT);
        field.setCaretColor(TEXT_LIGHT);
        field.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
    }

    private void styleDropdown(JComboBox<String> box) {
        box.setBackground(INPUT);
        box.setForeground(TEXT_LIGHT);
    }

    private void styleList(JList<String> list) {
        list.setBackground(INPUT);
        list.setForeground(TEXT_LIGHT);
    }

    private void styleReport(JTextArea area) {
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setBackground(INPUT);
        area.setForeground(TEXT_LIGHT);
        area.setFont(new Font("Segoe UI", Font.PLAIN, 13));
    }

    private void onAddSubject() {
        try {
            String name = subjectNameField.getText().trim();
            int hours = Integer.parseInt(targetHoursField.getText().trim());

            if (planner.addSubject(name, hours)) {
                subjectNameField.setText("");
                targetHoursField.setText("");
                refreshSubjects();
                refreshReport();
                onSave();
            } else {
                JOptionPane.showMessageDialog(this, "Subject already exists.");
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Enter valid subject and hours.");
        }
    }

    private void onLogSession() {
        try {
            String subject = (String) subjectDropdown.getSelectedItem();
            int minutes = Integer.parseInt(minutesField.getText().trim());
            LocalDate date = dateField.getText().isEmpty() ?
                    LocalDate.now() :
                    LocalDate.parse(dateField.getText().trim());

            if (planner.logSession(subject, minutes, date)) {
                minutesField.setText("");
                dateField.setText("");
                refreshReport();
                onSave();
            } else {
                JOptionPane.showMessageDialog(this, "Could not log session.");
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Enter valid minutes/date.");
        }
    }

    private void onRemoveSelected() {
        String selected = subjectList.getSelectedValue();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "Select a subject first.");
            return;
        }

        if (JOptionPane.showConfirmDialog(this,
                "Remove this subject and all sessions?",
                "Confirm", JOptionPane.YES_NO_OPTION)
                == JOptionPane.YES_OPTION) {

            planner.removeSubject(selected);
            refreshSubjects();
            refreshReport();
            onSave();
        }
    }

    private void onClearAll() {
        if (JOptionPane.showConfirmDialog(this,
                "Delete ALL subjects and sessions?",
                "Confirm", JOptionPane.YES_NO_OPTION)
                == JOptionPane.YES_OPTION) {

            planner.clearAll();
            refreshSubjects();
            refreshReport();
            onSave();
        }
    }

    private void refreshSubjects() {
        subjectListModel.clear();
        subjectDropdown.removeAllItems();
        for (String s : planner.subjectNames()) {
            subjectListModel.addElement(s);
            subjectDropdown.addItem(s);
        }
    }

    private void refreshReport() {
        reportArea.setText(planner.weeklyReport(LocalDate.now()));
    }

    private void showSuggestion() {
        JOptionPane.showMessageDialog(this,
                planner.smartSuggestion(LocalDate.now()),
                "Suggestion",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void onSave() {
        try { planner.save(DATA_FILE); }
        catch (Exception ignored) {}
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(PlannerGUI::new);
    }
}