package com.mycompany.hospitalmanagement;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

public class Appointment extends JFrame implements ActionListener {

    private static final Color BG_COLOR = new Color(241, 245, 249);
    private static final Color CARD_COLOR = Color.WHITE;
    private static final Color PRIMARY_COLOR = new Color(29, 78, 216);
    private static final Color PRIMARY_HOVER = new Color(30, 64, 175);
    private static final Color SUCCESS_COLOR = new Color(21, 128, 61);
    private static final Color SUCCESS_HOVER = new Color(22, 101, 52);
    private static final Color DANGER_COLOR = new Color(185, 28, 28);
    private static final Color DANGER_HOVER = new Color(153, 27, 27);
    private static final Color WARNING_COLOR = new Color(217, 119, 6);
    private static final Color WARNING_HOVER = new Color(180, 83, 9);
    private static final Color NEUTRAL_BG = new Color(226, 232, 240);
    private static final Color NEUTRAL_HOVER = new Color(203, 213, 225);
    private static final Color TEXT_DARK = new Color(15, 23, 42);
    private static final Color TEXT_MUTED = new Color(100, 116, 139);
    private static final Color BORDER_COLOR = new Color(203, 213, 225);

    private static Appointment currentInstance;

    private LinkedList<String[]> appointmentList;
    private AppointmentPriorityQueue appointmentQueue;
    private final RecordBST<String[], String> appointmentBST;
    private AppointmentDataAccess appointmentDataAccess;
    private HashSet<String> appointmentIDs;
    private DefaultComboBoxModel<String> comboboxModel;
    private DefaultTableModel tablemodel;
    private JLabel label, label2, label3;
    private JScrollPane scrollpane;
    private JTextField txtfield;
    private JComboBox<String> box;
    private JButton add, resched, cancel, addemergency, serveNext, back;
    private JTable table;

    public static void refreshIfOpen() {
        if (currentInstance != null && currentInstance.isDisplayable()) {
            SwingUtilities.invokeLater(currentInstance::loadAppointmentsFromDB);
        }
    }

    Appointment() {
        currentInstance = this;
        appointmentList = new LinkedList<>();
        appointmentQueue = new AppointmentPriorityQueue();
        appointmentBST = new RecordBST<>(
                row -> row[0] == null ? null : row[0].trim(),
                String.CASE_INSENSITIVE_ORDER
        );
        appointmentDataAccess = new AppointmentDataAccess();
        appointmentIDs = new HashSet<>();

        setTitle("Appointment");
        setSize(1020, 700);
        setMinimumSize(new Dimension(860, 600));
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel rootPanel = new JPanel(new BorderLayout(0, 14));
        rootPanel.setBackground(BG_COLOR);
        rootPanel.setBorder(new EmptyBorder(20, 24, 20, 24));
        setContentPane(rootPanel);

        JPanel headerPanel = createCardPanel(new BorderLayout(0, 4), new EmptyBorder(14, 20, 14, 20));
        label = new JLabel("HOSPITAL MANAGEMENT SYSTEM - APPOINTMENT DASHBOARD");
        label.setFont(new Font("Segoe UI", Font.BOLD, 20));
        label.setForeground(TEXT_DARK);

        JLabel subtitle = new JLabel("Schedule appointments, triage critical emergencies, and serve priority queue");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subtitle.setForeground(TEXT_MUTED);

        headerPanel.add(label, BorderLayout.NORTH);
        headerPanel.add(subtitle, BorderLayout.SOUTH);
        rootPanel.add(headerPanel, BorderLayout.NORTH);

        JPanel centerPanel = new JPanel(new BorderLayout(0, 14));
        centerPanel.setOpaque(false);

        JPanel controlsCard = createCardPanel(new BorderLayout(0, 12), new EmptyBorder(16, 20, 16, 20));

        JPanel topButtonsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        topButtonsPanel.setOpaque(false);

        add = createActionButton("+ Book New Appointment", SUCCESS_COLOR, Color.WHITE, SUCCESS_HOVER, SUCCESS_COLOR, 190);
        resched = createActionButton("Reschedule", PRIMARY_COLOR, Color.WHITE, PRIMARY_HOVER, PRIMARY_COLOR, 150);
        cancel = createActionButton("Cancel", DANGER_COLOR, Color.WHITE, DANGER_HOVER, DANGER_COLOR, 140);
        addemergency = createActionButton("+ Add Emergency Case", WARNING_COLOR, Color.WHITE, WARNING_HOVER, WARNING_COLOR, 190);

        topButtonsPanel.add(add);
        topButtonsPanel.add(resched);
        topButtonsPanel.add(cancel);
        topButtonsPanel.add(addemergency);

        controlsCard.add(topButtonsPanel, BorderLayout.NORTH);

        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        filterPanel.setOpaque(false);

        label2 = new JLabel("Search Appointment ID / Patient ID:");
        label2.setFont(new Font("Segoe UI", Font.BOLD, 13));
        label2.setForeground(TEXT_DARK);

        txtfield = new JTextField();
        txtfield.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtfield.setForeground(TEXT_DARK);
        txtfield.setPreferredSize(new Dimension(220, 32));
        txtfield.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1),
                new EmptyBorder(4, 10, 4, 10)
        ));

        label3 = new JLabel("Filter:");
        label3.setFont(new Font("Segoe UI", Font.BOLD, 13));
        label3.setForeground(TEXT_DARK);
        label3.setBorder(new EmptyBorder(0, 16, 0, 0));

        comboboxModel = new DefaultComboBoxModel<>();
        comboboxModel.addElement("All Status");
        comboboxModel.addElement("Pending");
        comboboxModel.addElement("Confirmed");
        comboboxModel.addElement("Completed");
        comboboxModel.addElement("Cancelled");

        box = new JComboBox<>(comboboxModel);
        box.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        box.setForeground(TEXT_DARK);
        box.setBackground(Color.WHITE);
        box.setPreferredSize(new Dimension(170, 32));

        filterPanel.add(label2);
        filterPanel.add(txtfield);
        filterPanel.add(label3);
        filterPanel.add(box);

        controlsCard.add(filterPanel, BorderLayout.SOUTH);
        centerPanel.add(controlsCard, BorderLayout.NORTH);

        JPanel tableCard = createCardPanel(new BorderLayout(), new EmptyBorder(14, 16, 14, 16));

        tablemodel = new DefaultTableModel(
                new Object[]{"Appointment ID", "Patient ID", "Doctor ID", "Date & Time", "Urgency", "Status"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(tablemodel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        styleTable(table);

        scrollpane = new JScrollPane(table);
        scrollpane.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 1));
        scrollpane.getViewport().setBackground(Color.WHITE);
        tableCard.add(scrollpane, BorderLayout.CENTER);

        centerPanel.add(tableCard, BorderLayout.CENTER);
        rootPanel.add(centerPanel, BorderLayout.CENTER);

        JPanel footerPanel = new JPanel(new BorderLayout());
        footerPanel.setOpaque(false);

        JPanel leftFooter = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        leftFooter.setOpaque(false);
        serveNext = createActionButton("Serve Next Patient", PRIMARY_COLOR, Color.WHITE, PRIMARY_HOVER, PRIMARY_COLOR, 190);
        leftFooter.add(serveNext);

        JPanel rightFooter = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        rightFooter.setOpaque(false);
        back = createActionButton("Back", NEUTRAL_BG, TEXT_DARK, NEUTRAL_HOVER, NEUTRAL_BG, 140);
        rightFooter.add(back);

        footerPanel.add(leftFooter, BorderLayout.WEST);
        footerPanel.add(rightFooter, BorderLayout.EAST);
        rootPanel.add(footerPanel, BorderLayout.SOUTH);

        add.addActionListener(this);
        resched.addActionListener(this);
        cancel.addActionListener(this);
        addemergency.addActionListener(this);
        serveNext.addActionListener(this);
        back.addActionListener(this);
        txtfield.addActionListener(e -> applyFilters());
        box.addActionListener(e -> applyFilters());

        txtfield.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                applyFilters();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                applyFilters();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                applyFilters();
            }
        });

        loadAppointmentsFromDB();
    }

    private JPanel createCardPanel(LayoutManager layout, EmptyBorder padding) {
        JPanel panel = new JPanel(layout);
        panel.setBackground(CARD_COLOR);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1),
                padding
        ));
        return panel;
    }

    private JButton createActionButton(String text, Color bg, Color fg, Color hoverBg, Color normalBg, int width) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(width, 36));
        btn.setHorizontalAlignment(SwingConstants.CENTER);

        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                btn.setBackground(hoverBg);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                btn.setBackground(normalBg);
            }
        });

        return btn;
    }

    private void styleTable(JTable tbl) {
        tbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tbl.setForeground(TEXT_DARK);
        tbl.setRowHeight(30);
        tbl.setGridColor(new Color(226, 232, 240));
        tbl.setShowHorizontalLines(true);
        tbl.setShowVerticalLines(false);
        tbl.setIntercellSpacing(new Dimension(0, 1));
        tbl.setSelectionBackground(new Color(219, 234, 254));
        tbl.setSelectionForeground(TEXT_DARK);
        tbl.setFillsViewportHeight(true);

        JTableHeader header = tbl.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 13));
        header.setBackground(new Color(248, 250, 252));
        header.setForeground(TEXT_DARK);
        header.setPreferredSize(new Dimension(header.getWidth(), 34));
        header.setReorderingAllowed(false);

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);

        DefaultTableCellRenderer leftRenderer = new DefaultTableCellRenderer();
        leftRenderer.setHorizontalAlignment(SwingConstants.LEFT);

        tbl.getColumnModel().getColumn(0).setPreferredWidth(140);
        tbl.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);

        tbl.getColumnModel().getColumn(1).setPreferredWidth(115);
        tbl.getColumnModel().getColumn(1).setCellRenderer(centerRenderer);

        tbl.getColumnModel().getColumn(2).setPreferredWidth(115);
        tbl.getColumnModel().getColumn(2).setCellRenderer(centerRenderer);

        tbl.getColumnModel().getColumn(3).setPreferredWidth(185);
        tbl.getColumnModel().getColumn(3).setCellRenderer(leftRenderer);

        tbl.getColumnModel().getColumn(4).setPreferredWidth(115);
        tbl.getColumnModel().getColumn(4).setCellRenderer(centerRenderer);

        tbl.getColumnModel().getColumn(5).setPreferredWidth(120);
        tbl.getColumnModel().getColumn(5).setCellRenderer(centerRenderer);
    }

    private String generateAppointmentID(String prefix) {
        String apptId = prefix + (appointmentList.size() + 1) + "-" + (System.currentTimeMillis() % 10000);
        while (appointmentIDs.contains(apptId)) {
            apptId = prefix + (appointmentList.size() + 1) + "-" + (System.currentTimeMillis() % 10000) + "-" + System.nanoTime();
        }
        return apptId;
    }

    private void loadAppointmentsFromDB() {
        appointmentList.clear();
        appointmentQueue = new AppointmentPriorityQueue();
        appointmentBST.clear();
        appointmentIDs.clear();

        List<String[]> rows = appointmentDataAccess.getAllAppointments();
        if (rows != null) {
            for (String[] row : rows) {
                if (row != null && row.length >= 6 && row[0] != null && appointmentIDs.add(row[0])) {
                    appointmentList.add(row);
                    appointmentBST.insert(row);
                    if (!"Cancelled".equalsIgnoreCase(row[5]) && !"Completed".equalsIgnoreCase(row[5])) {
                        appointmentQueue.enqueue(row);
                    }
                }
            }
        }

        applyFilters();
    }

    private void applyFilters() {
        tablemodel.setRowCount(0);

        String selectedStatus = box.getSelectedItem() != null
                ? box.getSelectedItem().toString().trim()
                : "All Status";
        String query = txtfield.getText() != null
                ? txtfield.getText().trim().toLowerCase()
                : "";

        LinkedList<String[]> orderedRows = new LinkedList<>();
        LinkedList<String[]> doneRows = new LinkedList<>();

        try {
            for (int i = 0; i < appointmentQueue.size(); i++) {
                String[] queuedRow = appointmentQueue.get(i);
                if (queuedRow != null && queuedRow.length >= 6) {
                    orderedRows.add(queuedRow);
                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }

        for (String[] row : appointmentList) {
            if (row != null && row.length >= 6) {
                if ("Cancelled".equalsIgnoreCase(row[5]) || "Completed".equalsIgnoreCase(row[5])) {
                    doneRows.add(row);
                }
            }
        }
        orderedRows.addAll(doneRows);

        for (String[] row : orderedRows) {
            String rowStatus = row[5] != null ? row[5].trim() : "";
            String apptId = row[0] != null ? row[0].trim().toLowerCase() : "";
            String patientId = row[1] != null ? row[1].trim().toLowerCase() : "";

            boolean matchesStatus = "All Status".equalsIgnoreCase(selectedStatus)
                    || selectedStatus.equalsIgnoreCase(rowStatus);

            boolean matchesQuery = query.isEmpty()
                    || apptId.contains(query)
                    || patientId.contains(query);

            if (matchesStatus && matchesQuery) {
                tablemodel.addRow(row);
            }
        }
    }

    public String[] findAppointmentById(String appointmentId) {
        return appointmentBST.search(appointmentId);
    }

    private String askUrgency() {
        String[] levels = {"Normal", "Urgent", "Critical"};
        Object choice = JOptionPane.showInputDialog(
                this, "Select Urgency:", "Book New Appointment",
                JOptionPane.QUESTION_MESSAGE, null, levels, levels[0]
        );
        if (choice == null) {
            return null;
        }
        return choice.toString();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == add) {
            String patientID = JOptionPane.showInputDialog(
                    this, "Enter Patient ID:", "Book New Appointment", JOptionPane.QUESTION_MESSAGE
            );

            if (patientID != null && !patientID.trim().isEmpty()) {
                String doctorID = JOptionPane.showInputDialog(
                        this, "Enter Doctor ID:", "Book New Appointment", JOptionPane.QUESTION_MESSAGE
                );
                String dateTime = JOptionPane.showInputDialog(
                        this, "Enter Date & Time (YYYY-MM-DD HH:MM):", "Book New Appointment", JOptionPane.QUESTION_MESSAGE
                );

                if (doctorID != null && !doctorID.trim().isEmpty() && dateTime != null && !dateTime.trim().isEmpty()) {
                    String urgency = askUrgency();
                    if (urgency == null) {
                        return;
                    }

                    String apptId = generateAppointmentID("APT-");
                    String[] newAppointment = {apptId, patientID.trim(), doctorID.trim(), dateTime.trim(), urgency, "Pending"};

                    if (appointmentDataAccess.insertAppointment(newAppointment)) {
                        loadAppointmentsFromDB();
                        JOptionPane.showMessageDialog(this, "Appointment successfully booked!", "Success", JOptionPane.INFORMATION_MESSAGE);
                    } else {
                        JOptionPane.showMessageDialog(this, "Failed to save appointment to database.", "Database Error", JOptionPane.ERROR_MESSAGE);
                    }
                }
            } else if (patientID != null) {
                JOptionPane.showMessageDialog(this, "Booking cancelled or Patient ID was left empty.", "Input Error", JOptionPane.ERROR_MESSAGE);
            }

        } else if (e.getSource() == resched) {
            int selectedRow = table.getSelectedRow();
            if (selectedRow != -1) {
                String apptId = tablemodel.getValueAt(selectedRow, 0).toString();
                String currentDateTime = tablemodel.getValueAt(selectedRow, 3).toString();
                String newDateTime = JOptionPane.showInputDialog(this, "Enter new Date & Time (YYYY-MM-DD HH:MM):", currentDateTime);

                if (newDateTime != null && !newDateTime.trim().isEmpty()) {
                    if (appointmentDataAccess.updateDateTime(apptId, newDateTime.trim())) {
                        loadAppointmentsFromDB();
                        JOptionPane.showMessageDialog(this, "Appointment rescheduled!", "Success", JOptionPane.INFORMATION_MESSAGE);
                    } else {
                        JOptionPane.showMessageDialog(this, "Failed to reschedule appointment in database.", "Database Error", JOptionPane.ERROR_MESSAGE);
                    }
                }
            } else {
                JOptionPane.showMessageDialog(this, "Please select an appointment from the table first", "Selection Error", JOptionPane.ERROR_MESSAGE);
            }

        } else if (e.getSource() == cancel) {
            int selectedRow = table.getSelectedRow();
            if (selectedRow != -1) {
                String apptId = tablemodel.getValueAt(selectedRow, 0).toString();
                if (appointmentDataAccess.updateStatus(apptId, "Cancelled")) {
                    loadAppointmentsFromDB();
                    JOptionPane.showMessageDialog(this, "Appointment cancelled successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to cancel appointment in database.", "Database Error", JOptionPane.ERROR_MESSAGE);
                }
            } else {
                JOptionPane.showMessageDialog(this, "Please select an appointment from the table first", "Selection Error", JOptionPane.ERROR_MESSAGE);
            }

        } else if (e.getSource() == addemergency) {
            String apptId = generateAppointmentID("APT-EMG-");
            String[] emergencyData = {apptId, "PAT-EMG", "DOC-ER", "Immediate", "Critical", "Confirmed"};

            if (appointmentDataAccess.insertAppointment(emergencyData)) {
                loadAppointmentsFromDB();
                JOptionPane.showMessageDialog(this, "Emergency case added.", "Emergency", JOptionPane.WARNING_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Failed to save emergency case to database.", "Database Error", JOptionPane.ERROR_MESSAGE);
            }

        } else if (e.getSource() == serveNext) {
            String[] next = appointmentQueue.dequeue();

            if (next == null) {
                JOptionPane.showMessageDialog(this, "No patients waiting.", "Queue Empty", JOptionPane.INFORMATION_MESSAGE);
            } else if (appointmentDataAccess.updateStatus(next[0], "Completed")) {
                loadAppointmentsFromDB();
                JOptionPane.showMessageDialog(
                        this, "Now serving: " + next[0]
                        + "\nPatient ID: " + next[1]
                        + "\nDoctor ID: " + next[2]
                        + "\nUrgency: " + next[4],
                        "Serve Next Patient", JOptionPane.INFORMATION_MESSAGE
                );
            } else {
                loadAppointmentsFromDB();
                JOptionPane.showMessageDialog(this, "Failed to update appointment in database.", "Database Error", JOptionPane.ERROR_MESSAGE);
            }

        } else if (e.getSource() == back) {
            dispose();
        }
    }
}