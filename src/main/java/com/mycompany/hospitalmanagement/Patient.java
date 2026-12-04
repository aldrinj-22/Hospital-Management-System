package com.mycompany.hospitalmanagement;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.SQLException;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.UUID;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

public class Patient extends JFrame implements ActionListener {

    private static final Color BG_COLOR = new Color(241, 245, 249);
    private static final Color CARD_COLOR = Color.WHITE;
    private static final Color PRIMARY_COLOR = new Color(29, 78, 216);
    private static final Color PRIMARY_HOVER = new Color(30, 64, 175);
    private static final Color SUCCESS_COLOR = new Color(21, 128, 61);
    private static final Color SUCCESS_HOVER = new Color(22, 101, 52);
    private static final Color TEAL_COLOR = new Color(15, 118, 110);
    private static final Color TEAL_HOVER = new Color(17, 94, 89);
    private static final Color DANGER_COLOR = new Color(185, 28, 28);
    private static final Color DANGER_HOVER = new Color(153, 27, 27);
    private static final Color NEUTRAL_BG = new Color(226, 232, 240);
    private static final Color NEUTRAL_HOVER = new Color(203, 213, 225);
    private static final Color TEXT_DARK = new Color(15, 23, 42);
    private static final Color TEXT_MUTED = new Color(100, 116, 139);
    private static final Color BORDER_COLOR = new Color(203, 213, 225);

    private static Patient instance;
    private DefaultTableModel model;
    private JTable table;
    private JScrollPane scrollPane;
    private LinkedList<String[]> linkedList;
    private final RecordBST<String[], String> patientBST;
    private HashSet<String> patientIDs = new HashSet<>();
    private final PatientDB patientRepository = new PatientDB();
    private final DoctorsDB doctorsRepository = new DoctorsDB();
    private final AppointmentDataAccess appointmentDataAccess = new AppointmentDataAccess();

    private JLabel title, lblId, lblName, lblAge, lblHistory;
    private JTextField txtId, txtName, txtAge, txtHistory;
    private JButton add, update, delete, search, appointment, back;

    public static void openWindow() {
        if (instance == null || !instance.isDisplayable()) {
            instance = new Patient();
        }
        instance.setVisible(true);
        instance.toFront();
    }

    public Patient() {
        instance = this;
        linkedList = new LinkedList<>();
        patientBST = new RecordBST<>(
                row -> row[0] == null ? null : row[0].trim(),
                String.CASE_INSENSITIVE_ORDER
        );

        setTitle("Patient Management");
        setSize(820, 650);
        setMinimumSize(new Dimension(740, 580));
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel rootPanel = new JPanel(new BorderLayout(0, 14));
        rootPanel.setBackground(BG_COLOR);
        rootPanel.setBorder(new EmptyBorder(20, 24, 20, 24));
        setContentPane(rootPanel);

        JPanel headerPanel = createCardPanel(new BorderLayout(0, 4), new EmptyBorder(14, 20, 14, 20));
        title = new JLabel("PATIENT MANAGEMENT");
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setForeground(TEXT_DARK);

        JLabel subtitle = new JLabel("Manage patient records, medical history, appointments, and BST search");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subtitle.setForeground(TEXT_MUTED);

        headerPanel.add(title, BorderLayout.NORTH);
        headerPanel.add(subtitle, BorderLayout.SOUTH);
        rootPanel.add(headerPanel, BorderLayout.NORTH);

        JPanel centerPanel = new JPanel(new BorderLayout(0, 14));
        centerPanel.setOpaque(false);

        JPanel topCard = createCardPanel(new BorderLayout(0, 14), new EmptyBorder(18, 20, 18, 20));

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 4, 6, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        lblId = createFieldLabel("Patient ID:");
        lblName = createFieldLabel("Name:");
        lblAge = createFieldLabel("Age:");
        lblHistory = createFieldLabel("Medical History:");

        txtId = createInputField();
        txtName = createInputField();
        txtAge = createInputField();
        txtHistory = createInputField();

        addFormRow(formPanel, gbc, 0, lblId, txtId);
        addFormRow(formPanel, gbc, 1, lblName, txtName);
        addFormRow(formPanel, gbc, 2, lblAge, txtAge);
        addFormRow(formPanel, gbc, 3, lblHistory, txtHistory);

        topCard.add(formPanel, BorderLayout.CENTER);

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        actionPanel.setOpaque(false);

        add = createActionButton("Add", SUCCESS_COLOR, Color.WHITE, SUCCESS_HOVER, SUCCESS_COLOR);
        update = createActionButton("Update", PRIMARY_COLOR, Color.WHITE, PRIMARY_HOVER, PRIMARY_COLOR);
        delete = createActionButton("Delete", DANGER_COLOR, Color.WHITE, DANGER_HOVER, DANGER_COLOR);
        search = createActionButton("Search", NEUTRAL_BG, TEXT_DARK, NEUTRAL_HOVER, NEUTRAL_BG);
        appointment = createActionButton("Appointment", TEAL_COLOR, Color.WHITE, TEAL_HOVER, TEAL_COLOR);

        actionPanel.add(add);
        actionPanel.add(update);
        actionPanel.add(delete);
        actionPanel.add(search);
        actionPanel.add(appointment);

        topCard.add(actionPanel, BorderLayout.SOUTH);
        centerPanel.add(topCard, BorderLayout.NORTH);

        JPanel tableCard = createCardPanel(new BorderLayout(), new EmptyBorder(14, 16, 14, 16));

        String[] columnNames = {"Patient ID", "Name", "Age", "Medical History"};
        model = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(model);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        styleTable(table);

        scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 1));
        scrollPane.getViewport().setBackground(Color.WHITE);
        tableCard.add(scrollPane, BorderLayout.CENTER);

        centerPanel.add(tableCard, BorderLayout.CENTER);
        rootPanel.add(centerPanel, BorderLayout.CENTER);

        JPanel footerPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        footerPanel.setOpaque(false);

        back = createActionButton("Back", NEUTRAL_BG, TEXT_DARK, NEUTRAL_HOVER, NEUTRAL_BG);
        back.setPreferredSize(new Dimension(130, 36));
        footerPanel.add(back);

        rootPanel.add(footerPanel, BorderLayout.SOUTH);

        add.addActionListener(this);
        update.addActionListener(this);
        delete.addActionListener(this);
        search.addActionListener(this);
        appointment.addActionListener(this);
        back.addActionListener(this);

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() != -1) {
                int row = table.getSelectedRow();
                txtId.setText(model.getValueAt(row, 0).toString());
                txtName.setText(model.getValueAt(row, 1).toString());
                txtAge.setText(model.getValueAt(row, 2).toString());
                txtHistory.setText(model.getValueAt(row, 3).toString());
            }
        });

        loadPatientsFromDb();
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

    private JLabel createFieldLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 13));
        label.setForeground(TEXT_DARK);
        label.setHorizontalAlignment(SwingConstants.RIGHT);
        return label;
    }

    private JTextField createInputField() {
        JTextField field = new JTextField();
        field.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        field.setForeground(TEXT_DARK);
        field.setPreferredSize(new Dimension(260, 32));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1),
                new EmptyBorder(4, 10, 4, 10)
        ));
        return field;
    }

    private void addFormRow(JPanel panel, GridBagConstraints gbc, int row, JLabel label, JComponent field) {
        gbc.gridy = row;

        gbc.gridx = 0;
        gbc.weightx = 0.0;
        panel.add(label, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        panel.add(field, gbc);
    }

    private JButton createActionButton(String text, Color bg, Color fg, Color hoverBg, Color normalBg) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(120, 36));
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

        tbl.getColumnModel().getColumn(0).setPreferredWidth(110);
        tbl.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);

        tbl.getColumnModel().getColumn(1).setPreferredWidth(170);
        tbl.getColumnModel().getColumn(1).setCellRenderer(leftRenderer);

        tbl.getColumnModel().getColumn(2).setPreferredWidth(70);
        tbl.getColumnModel().getColumn(2).setCellRenderer(centerRenderer);

        tbl.getColumnModel().getColumn(3).setPreferredWidth(260);
        tbl.getColumnModel().getColumn(3).setCellRenderer(leftRenderer);
    }

    private void loadPatientsFromDb() {
        try {
            linkedList.clear();
            patientBST.clear();
            patientIDs.clear();
            model.setRowCount(0);

            for (String[] row : patientRepository.getAllPatients()) {
                linkedList.add(row);
                patientBST.insert(row);
                if (row[0] != null) {
                    patientIDs.add(row[0].toLowerCase());
                }
            }

            List<String[]> sortedPatients = patientBST.inOrderTraversal();
            for (String[] row : sortedPatients) {
                model.addRow(row);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Failed to load patients: " + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private int findTableRowById(String patientId) {
        for (int i = 0; i < model.getRowCount(); i++) {
            if (model.getValueAt(i, 0).toString().equalsIgnoreCase(patientId)) {
                return i;
            }
        }
        return -1;
    }

    private String generateAppointmentID() {
        return "APT-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
    }

    private void openSearchDialog() {
        SearchPatientDialog searchDialog = new SearchPatientDialog(this);
        searchDialog.setVisible(true);

        if (!searchDialog.isSubmitted()) {
            return;
        }

        String searchID = searchDialog.getSearchId();
        String[] foundPatient = patientBST.search(searchID);

        if (foundPatient != null) {
            int rowIndex = findTableRowById(foundPatient[0]);
            if (rowIndex != -1) {
                table.setRowSelectionInterval(rowIndex, rowIndex);
                table.scrollRectToVisible(table.getCellRect(rowIndex, 0, true));
            }
            txtId.setText(foundPatient[0]);
            txtName.setText(foundPatient[1]);
            txtAge.setText(foundPatient[2]);
            txtHistory.setText(foundPatient[3]);

            PatientDetailsDialog detailsDialog = new PatientDetailsDialog(this, foundPatient);
            detailsDialog.setVisible(true);
        } else {
            JOptionPane.showMessageDialog(this, "Patient not found.", "Search Result", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void openUpdateDialog(int row) {
        String oldId = model.getValueAt(row, 0).toString();
        String currentName = model.getValueAt(row, 1).toString();
        String currentAge = model.getValueAt(row, 2).toString();
        String currentHistory = model.getValueAt(row, 3).toString();

        UpdatePatientDialog dialog = new UpdatePatientDialog(this, oldId, currentName, currentAge, currentHistory);
        dialog.setVisible(true);

        if (!dialog.isSaved()) {
            return;
        }

        String updatedId = dialog.getPatientId();
        String updatedName = dialog.getPatientName();
        int updatedAge = dialog.getPatientAge();
        String updatedHistory = dialog.getPatientHistory();

        try {
            patientRepository.updatePatient(updatedId, updatedName, updatedAge, updatedHistory, oldId);
            loadPatientsFromDb();
            clearFields();
            JOptionPane.showMessageDialog(this, "Patient updated successfully!");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void openBookAppointmentDialog(int row) {
        String patientId = model.getValueAt(row, 0).toString();
        String[] record = patientBST.search(patientId);
        String patientName = (record != null) ? record[1] : model.getValueAt(row, 1).toString();

        BookAppointmentDialog dialog = new BookAppointmentDialog(this, patientId, patientName);
        dialog.setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == add) {
            String patientID = txtId.getText().trim(), patientName = txtName.getText().trim();
            String patientAge = txtAge.getText().trim(), patientHistory = txtHistory.getText().trim();

            if (patientID.isEmpty() || patientName.isEmpty() || patientAge.isEmpty() || patientHistory.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill in all information.", "Input Error", JOptionPane.ERROR_MESSAGE);
            } else {
                try {
                    int age = Integer.parseInt(patientAge);
                    if (age <= 0) {
                        JOptionPane.showMessageDialog(this, "Age must be greater than zero!", "Input Error", JOptionPane.ERROR_MESSAGE);
                        return;
                    }

                    if (patientIDs.contains(patientID.toLowerCase())) {
                        JOptionPane.showMessageDialog(this, "Patient ID already exists.", "Input Error", JOptionPane.ERROR_MESSAGE);
                    } else {
                        patientRepository.addPatient(patientID, patientName, age, patientHistory);
                        loadPatientsFromDb();
                        JOptionPane.showMessageDialog(this, "Patient added successfully!");
                        clearFields();
                    }
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(this, "Age must be a number!", "Input Error", JOptionPane.ERROR_MESSAGE);
                } catch (SQLException ex) {
                    JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
                }
            }

        } else if (e.getSource() == delete) {
            int row = table.getSelectedRow();
            if (row != -1) {
                int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete this patient?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    try {
                        patientRepository.deletePatient(model.getValueAt(row, 0).toString());
                        loadPatientsFromDb();
                        clearFields();
                        JOptionPane.showMessageDialog(this, "Patient deleted successfully!");
                    } catch (SQLException ex) {
                        JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
                    }
                }
            } else {
                JOptionPane.showMessageDialog(this, "Please select a patient to delete.", "Input Error", JOptionPane.ERROR_MESSAGE);
            }

        } else if (e.getSource() == update) {
            int row = table.getSelectedRow();
            if (row != -1) {
                openUpdateDialog(row);
            } else {
                JOptionPane.showMessageDialog(this, "Please select a patient to update.", "Input Error", JOptionPane.ERROR_MESSAGE);
            }

        } else if (e.getSource() == search) {
            openSearchDialog();

        } else if (e.getSource() == appointment) {
            int row = table.getSelectedRow();
            if (row != -1) {
                openBookAppointmentDialog(row);
            } else {
                JOptionPane.showMessageDialog(this, "Please select a patient to book an appointment.", "Input Error", JOptionPane.ERROR_MESSAGE);
            }

        } else if (e.getSource() == back) {
            dispose();
        }
    }

    private void clearFields() {
        txtId.setText("");
        txtName.setText("");
        txtAge.setText("");
        txtHistory.setText("");
        table.clearSelection();
    }

    private class BookAppointmentDialog extends JDialog {

        private final String patientId;
        private final JComboBox<Object> doctorCombo;
        private final JTextField dateTimeField;
        private final JComboBox<String> urgencyCombo;
        private final JComboBox<String> statusCombo;

        public BookAppointmentDialog(Frame owner, String patientId, String patientName) {
            super(owner, "Book Appointment - " + patientName, true);
            this.patientId = patientId;

            setSize(480, 360);
            setMinimumSize(new Dimension(440, 330));
            setLocationRelativeTo(owner);
            setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

            JPanel root = new JPanel(new BorderLayout(0, 12));
            root.setBackground(BG_COLOR);
            root.setBorder(new EmptyBorder(16, 18, 16, 18));
            setContentPane(root);

            JPanel card = createCardPanel(new BorderLayout(0, 14), new EmptyBorder(16, 18, 16, 18));

            JPanel form = new JPanel(new GridBagLayout());
            form.setOpaque(false);
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(6, 4, 6, 10);
            gbc.fill = GridBagConstraints.HORIZONTAL;

            JTextField patientDisplay = createInputField();
            patientDisplay.setText(patientName + " (" + patientId + ")");
            patientDisplay.setEditable(false);
            patientDisplay.setBackground(new Color(248, 250, 252));

            doctorCombo = new JComboBox<>();
            doctorCombo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            doctorCombo.setBackground(Color.WHITE);
            doctorCombo.setEditable(true);
            loadDoctors();

            dateTimeField = createInputField();
            dateTimeField.setText("2026-12-05 09:00");

            urgencyCombo = new JComboBox<>(new String[]{"Normal", "Urgent", "Critical"});
            urgencyCombo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            urgencyCombo.setBackground(Color.WHITE);

            statusCombo = new JComboBox<>(new String[]{"Pending", "Confirmed"});
            statusCombo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            statusCombo.setBackground(Color.WHITE);

            addFormRow(form, gbc, 0, createFieldLabel("Patient:"), patientDisplay);
            addFormRow(form, gbc, 1, createFieldLabel("Doctor / ID:"), doctorCombo);
            addFormRow(form, gbc, 2, createFieldLabel("Date & Time:"), dateTimeField);
            addFormRow(form, gbc, 3, createFieldLabel("Urgency:"), urgencyCombo);
            addFormRow(form, gbc, 4, createFieldLabel("Status:"), statusCombo);

            card.add(form, BorderLayout.CENTER);

            JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
            buttons.setOpaque(false);

            JButton cancelBtn = createActionButton("Cancel", NEUTRAL_BG, TEXT_DARK, NEUTRAL_HOVER, NEUTRAL_BG);
            JButton saveBtn = createActionButton("Save", SUCCESS_COLOR, Color.WHITE, SUCCESS_HOVER, SUCCESS_COLOR);

            cancelBtn.addActionListener(ev -> dispose());
            saveBtn.addActionListener(ev -> saveAppointment());

            buttons.add(cancelBtn);
            buttons.add(saveBtn);

            card.add(buttons, BorderLayout.SOUTH);
            root.add(card, BorderLayout.CENTER);

            getRootPane().setDefaultButton(saveBtn);
        }

        private void loadDoctors() {
            try {
                for (String[] doc : doctorsRepository.getDistinctDoctors()) {
                    doctorCombo.addItem(new DoctorOption(doc[0], doc[1], doc[2]));
                }
            } catch (SQLException ex) {
                // Keep editable box open so user can still type a Doctor ID directly
            }
        }

        private String resolveDoctorId() {
            Object selected = doctorCombo.getSelectedItem();
            if (selected instanceof DoctorOption opt) {
                return opt.id != null ? opt.id.trim() : "";
            }
            if (selected != null) {
                String typed = selected.toString().trim();
                if (typed.endsWith(")") && typed.contains("(")) {
                    return typed.substring(typed.lastIndexOf("(") + 1, typed.length() - 1).trim();
                }
                return typed;
            }
            return "";
        }

        private void saveAppointment() {
            String doctorId = resolveDoctorId();
            if (doctorId.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please select or type a Doctor ID.", "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            String dateTime = dateTimeField.getText().trim();
            if (dateTime.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter Date & Time.", "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            String apptId = generateAppointmentID();
            String urgency = (String) urgencyCombo.getSelectedItem();
            String status = (String) statusCombo.getSelectedItem();

            String[] row = {apptId, patientId, doctorId, dateTime, urgency, status};
            if (appointmentDataAccess.insertAppointment(row)) {
                try {
                    doctorsRepository.assignPatientToDoctor(doctorId, patientId);
                } catch (SQLException ex) {
                    JOptionPane.showMessageDialog(
                            this,
                            "Appointment saved, but failed to update doctor's assigned patients: " + ex.getMessage(),
                            "Warning",
                            JOptionPane.WARNING_MESSAGE
                    );
                }
                Appointment.refreshIfOpen();
                JOptionPane.showMessageDialog(
                        this,
                        "Appointment booked!\nAppointment ID: " + apptId,
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE
                );
                dispose();
            } else {
                JOptionPane.showMessageDialog(
                        this,
                        "Failed to save appointment to database. Verify Doctor ID '" + doctorId + "' exists if foreign keys are enabled.",
                        "Database Error",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        }

        private static class DoctorOption {
            final String id;
            final String name;
            final String specialty;

            DoctorOption(String id, String name, String specialty) {
                this.id = id;
                this.name = name;
                this.specialty = specialty;
            }

            @Override
            public String toString() {
                return name + (specialty != null && !specialty.isBlank()
                        ? " (" + specialty + ")" : "");
            }
        }
    }

    private class SearchPatientDialog extends JDialog {

        private final JTextField searchField;
        private boolean submitted = false;
        private String searchId;

        public SearchPatientDialog(Frame owner) {
            super(owner, "Search Patient", true);

            setSize(420, 210);
            setMinimumSize(new Dimension(380, 195));
            setLocationRelativeTo(owner);
            setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

            JPanel root = new JPanel(new BorderLayout(0, 12));
            root.setBackground(BG_COLOR);
            root.setBorder(new EmptyBorder(16, 18, 16, 18));
            setContentPane(root);

            JPanel card = createCardPanel(new BorderLayout(0, 14), new EmptyBorder(16, 18, 16, 18));

            JPanel form = new JPanel(new GridBagLayout());
            form.setOpaque(false);
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(6, 4, 6, 10);
            gbc.fill = GridBagConstraints.HORIZONTAL;

            searchField = createInputField();
            searchField.addActionListener(ev -> submitSearch());
            addFormRow(form, gbc, 0, createFieldLabel("Patient ID:"), searchField);

            card.add(form, BorderLayout.CENTER);

            JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
            buttons.setOpaque(false);

            JButton cancelBtn = createActionButton("Cancel", NEUTRAL_BG, TEXT_DARK, NEUTRAL_HOVER, NEUTRAL_BG);
            JButton okBtn = createActionButton("Search", PRIMARY_COLOR, Color.WHITE, PRIMARY_HOVER, PRIMARY_COLOR);

            cancelBtn.addActionListener(ev -> dispose());
            okBtn.addActionListener(ev -> submitSearch());

            buttons.add(cancelBtn);
            buttons.add(okBtn);

            card.add(buttons, BorderLayout.SOUTH);
            root.add(card, BorderLayout.CENTER);

            getRootPane().setDefaultButton(okBtn);
        }

        private void submitSearch() {
            String value = searchField.getText().trim();
            if (value.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter the Patient ID to search.", "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            this.searchId = value;
            this.submitted = true;
            dispose();
        }

        public boolean isSubmitted() {
            return submitted;
        }

        public String getSearchId() {
            return searchId;
        }
    }

    private class PatientDetailsDialog extends JDialog {

        public PatientDetailsDialog(Frame owner, String[] patientRow) {
            super(owner, "Patient Details - " + patientRow[0], true);

            setSize(460, 320);
            setMinimumSize(new Dimension(420, 300));
            setLocationRelativeTo(owner);
            setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

            JPanel root = new JPanel(new BorderLayout(0, 12));
            root.setBackground(BG_COLOR);
            root.setBorder(new EmptyBorder(16, 18, 16, 18));
            setContentPane(root);

            JPanel card = createCardPanel(new BorderLayout(0, 14), new EmptyBorder(16, 18, 16, 18));

            JPanel form = new JPanel(new GridBagLayout());
            form.setOpaque(false);
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(6, 4, 6, 10);
            gbc.fill = GridBagConstraints.HORIZONTAL;

            addFormRow(form, gbc, 0, createFieldLabel("Patient ID:"), createReadOnlyField(patientRow[0]));
            addFormRow(form, gbc, 1, createFieldLabel("Name:"), createReadOnlyField(patientRow[1]));
            addFormRow(form, gbc, 2, createFieldLabel("Age:"), createReadOnlyField(patientRow[2]));
            addFormRow(form, gbc, 3, createFieldLabel("Medical History:"), createReadOnlyField(patientRow[3]));

            card.add(form, BorderLayout.CENTER);

            JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
            buttons.setOpaque(false);

            JButton closeBtn = createActionButton("Close", PRIMARY_COLOR, Color.WHITE, PRIMARY_HOVER, PRIMARY_COLOR);
            closeBtn.addActionListener(ev -> dispose());
            buttons.add(closeBtn);

            card.add(buttons, BorderLayout.SOUTH);
            root.add(card, BorderLayout.CENTER);

            getRootPane().setDefaultButton(closeBtn);
        }

        private JTextField createReadOnlyField(String value) {
            JTextField field = createInputField();
            field.setText(value);
            field.setEditable(false);
            field.setBackground(new Color(248, 250, 252));
            return field;
        }
    }

    private class UpdatePatientDialog extends JDialog {

        private final String originalId;
        private final JTextField dialogIdField;
        private final JTextField dialogNameField;
        private final JTextField dialogAgeField;
        private final JTextField dialogHistoryField;

        private boolean saved = false;
        private String patientId;
        private String patientName;
        private int patientAge;
        private String patientHistory;

        public UpdatePatientDialog(Frame owner, String id, String name, String age, String history) {
            super(owner, "Update Patient - " + id, true);
            this.originalId = id;

            setSize(460, 340);
            setMinimumSize(new Dimension(420, 320));
            setLocationRelativeTo(owner);
            setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

            JPanel root = new JPanel(new BorderLayout(0, 12));
            root.setBackground(BG_COLOR);
            root.setBorder(new EmptyBorder(16, 18, 16, 18));
            setContentPane(root);

            JPanel card = createCardPanel(new BorderLayout(0, 14), new EmptyBorder(16, 18, 16, 18));

            JPanel form = new JPanel(new GridBagLayout());
            form.setOpaque(false);
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(6, 4, 6, 10);
            gbc.fill = GridBagConstraints.HORIZONTAL;

            dialogIdField = createInputField();
            dialogIdField.setText(id);

            dialogNameField = createInputField();
            dialogNameField.setText(name);

            dialogAgeField = createInputField();
            dialogAgeField.setText(age);

            dialogHistoryField = createInputField();
            dialogHistoryField.setText(history);

            addFormRow(form, gbc, 0, createFieldLabel("Patient ID:"), dialogIdField);
            addFormRow(form, gbc, 1, createFieldLabel("Name:"), dialogNameField);
            addFormRow(form, gbc, 2, createFieldLabel("Age:"), dialogAgeField);
            addFormRow(form, gbc, 3, createFieldLabel("Medical History:"), dialogHistoryField);

            card.add(form, BorderLayout.CENTER);

            JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
            buttons.setOpaque(false);

            JButton cancelBtn = createActionButton("Cancel", NEUTRAL_BG, TEXT_DARK, NEUTRAL_HOVER, NEUTRAL_BG);
            JButton saveBtn = createActionButton("Save", PRIMARY_COLOR, Color.WHITE, PRIMARY_HOVER, PRIMARY_COLOR);

            cancelBtn.addActionListener(ev -> dispose());
            saveBtn.addActionListener(ev -> validateAndSave());

            buttons.add(cancelBtn);
            buttons.add(saveBtn);

            card.add(buttons, BorderLayout.SOUTH);
            root.add(card, BorderLayout.CENTER);

            getRootPane().setDefaultButton(saveBtn);
        }

        private void validateAndSave() {
            String newId = dialogIdField.getText().trim();
            String newName = dialogNameField.getText().trim();
            String newAgeText = dialogAgeField.getText().trim();
            String newHistory = dialogHistoryField.getText().trim();

            if (newId.isEmpty() || newName.isEmpty() || newAgeText.isEmpty() || newHistory.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill in all information.", "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            int parsedAge;
            try {
                parsedAge = Integer.parseInt(newAgeText);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Age must be a number!", "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (parsedAge <= 0) {
                JOptionPane.showMessageDialog(this, "Age must be greater than zero!", "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (!newId.equalsIgnoreCase(originalId) && patientIDs.contains(newId.toLowerCase())) {
                JOptionPane.showMessageDialog(this, "Patient ID already exists!", "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            this.patientId = newId;
            this.patientName = newName;
            this.patientAge = parsedAge;
            this.patientHistory = newHistory;
            this.saved = true;
            dispose();
        }

        public boolean isSaved() {
            return saved;
        }

        public String getPatientId() {
            return patientId;
        }

        public String getPatientName() {
            return patientName;
        }

        public int getPatientAge() {
            return patientAge;
        }

        public String getPatientHistory() {
            return patientHistory;
        }
    }
}