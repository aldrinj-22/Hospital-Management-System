package com.mycompany.hospitalmanagement;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.SQLException;
import java.util.HashSet;
import java.util.LinkedList;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

public class Doctor extends JFrame implements ActionListener {

    private static final Color BG_COLOR = new Color(241, 245, 249);
    private static final Color CARD_COLOR = Color.WHITE;
    private static final Color PRIMARY_COLOR = new Color(29, 78, 216);
    private static final Color PRIMARY_HOVER = new Color(30, 64, 175);
    private static final Color SUCCESS_COLOR = new Color(21, 128, 61);
    private static final Color SUCCESS_HOVER = new Color(22, 101, 52);
    private static final Color DANGER_COLOR = new Color(185, 28, 28);
    private static final Color DANGER_HOVER = new Color(153, 27, 27);
    private static final Color NEUTRAL_BG = new Color(226, 232, 240);
    private static final Color NEUTRAL_HOVER = new Color(203, 213, 225);
    private static final Color TEXT_DARK = new Color(15, 23, 42);
    private static final Color TEXT_MUTED = new Color(100, 116, 139);
    private static final Color BORDER_COLOR = new Color(203, 213, 225);
    private static final String PATIENT_ID_PATTERN = "[A-Za-z0-9_-]+";

    private static Doctor instance;
    private DefaultTableModel model;
    private JTable table;
    private JScrollPane scrollPane;
    private LinkedList<String[]> linkedList;
    private final RecordBST<String[], String> doctorBST;
    private HashSet<String> doctorIDs;
    private final DoctorsDB doctorRepository = new DoctorsDB();

    private JLabel name, id, specialty, patientid, title;
    private JTextField txtname, txtid, txtspecialty, txtpatient;
    private JButton add, update, delete, search, back;

    public static void openWindow() {
        if (instance == null || !instance.isDisplayable()) {
            instance = new Doctor();
        }
        instance.setVisible(true);
        instance.toFront();
    }

    public Doctor() {
        instance = this;
        linkedList = new LinkedList<>();
        doctorBST = new RecordBST<>(
                row -> row[1] == null ? null : row[1].trim(),
                String.CASE_INSENSITIVE_ORDER
        );
        doctorIDs = new HashSet<>();

        setTitle("Doctors Management System");
        setSize(760, 650);
        setMinimumSize(new Dimension(680, 580));
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel rootPanel = new JPanel(new BorderLayout(0, 14));
        rootPanel.setBackground(BG_COLOR);
        rootPanel.setBorder(new EmptyBorder(20, 24, 20, 24));
        setContentPane(rootPanel);

        // Top Header Card
        JPanel headerPanel = createCardPanel(new BorderLayout(0, 4), new EmptyBorder(14, 20, 14, 20));
        title = new JLabel("DOCTORS MANAGEMENT");
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setForeground(TEXT_DARK);

        JLabel subtitle = new JLabel("Manage doctor profiles, specialties, assigned patients, and BST search");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subtitle.setForeground(TEXT_MUTED);

        headerPanel.add(title, BorderLayout.NORTH);
        headerPanel.add(subtitle, BorderLayout.SOUTH);
        rootPanel.add(headerPanel, BorderLayout.NORTH);

        // Center Workspace: Form + Buttons on top, Table below
        JPanel centerPanel = new JPanel(new BorderLayout(0, 14));
        centerPanel.setOpaque(false);

        JPanel topCard = createCardPanel(new BorderLayout(0, 14), new EmptyBorder(18, 20, 18, 20));

        // Form Grid
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 4, 6, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        name = createFieldLabel("Doctor's Name:");
        id = createFieldLabel("Doctor's ID:");
        specialty = createFieldLabel("Doctor's Specialty:");
        patientid = createFieldLabel("Patient ID:");

        txtname = createInputField();
        txtid = createInputField();
        txtspecialty = createInputField();
        txtpatient = createInputField();

        addFormRow(formPanel, gbc, 0, name, txtname);
        addFormRow(formPanel, gbc, 1, id, txtid);
        addFormRow(formPanel, gbc, 2, specialty, txtspecialty);
        addFormRow(formPanel, gbc, 3, patientid, txtpatient);

        topCard.add(formPanel, BorderLayout.CENTER);

        // Aligned Action Button Row
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        actionPanel.setOpaque(false);

        add = createActionButton("Add", SUCCESS_COLOR, Color.WHITE, SUCCESS_HOVER, SUCCESS_COLOR);
        update = createActionButton("Update", PRIMARY_COLOR, Color.WHITE, PRIMARY_HOVER, PRIMARY_COLOR);
        delete = createActionButton("Delete", DANGER_COLOR, Color.WHITE, DANGER_HOVER, DANGER_COLOR);
        search = createActionButton("Search", NEUTRAL_BG, TEXT_DARK, NEUTRAL_HOVER, NEUTRAL_BG);

        actionPanel.add(add);
        actionPanel.add(update);
        actionPanel.add(delete);
        actionPanel.add(search);

        topCard.add(actionPanel, BorderLayout.SOUTH);
        centerPanel.add(topCard, BorderLayout.NORTH);

        // Table Card
        JPanel tableCard = createCardPanel(new BorderLayout(), new EmptyBorder(14, 16, 14, 16));

        String[] columnNames = {"Doctor Name", "Doctor ID", "Specialty", "Patient ID"};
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

        // Bottom Footer Bar
        JPanel footerPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        footerPanel.setOpaque(false);

        back = createActionButton("Back", NEUTRAL_BG, TEXT_DARK, NEUTRAL_HOVER, NEUTRAL_BG);
        back.setPreferredSize(new Dimension(130, 36));
        footerPanel.add(back);

        rootPanel.add(footerPanel, BorderLayout.SOUTH);

        // Listeners
        add.addActionListener(this);
        update.addActionListener(this);
        delete.addActionListener(this);
        search.addActionListener(this);
        back.addActionListener(this);

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() != -1) {
                int row = table.getSelectedRow();
                txtname.setText(model.getValueAt(row, 0).toString());
                txtid.setText(model.getValueAt(row, 1).toString());
                txtspecialty.setText(model.getValueAt(row, 2).toString());
                txtpatient.setText(model.getValueAt(row, 3).toString());
            }
        });

        loadDoctorsFromDb();
    }

    private boolean isValidPatientId(String value) {
        return value != null && value.matches(PATIENT_ID_PATTERN);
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

    private void addFormRow(JPanel panel, GridBagConstraints gbc, int row, JLabel label, JTextField field) {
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
        btn.setPreferredSize(new Dimension(115, 36));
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

        tbl.getColumnModel().getColumn(0).setPreferredWidth(170);
        tbl.getColumnModel().getColumn(0).setCellRenderer(leftRenderer);

        tbl.getColumnModel().getColumn(1).setPreferredWidth(115);
        tbl.getColumnModel().getColumn(1).setCellRenderer(centerRenderer);

        tbl.getColumnModel().getColumn(2).setPreferredWidth(175);
        tbl.getColumnModel().getColumn(2).setCellRenderer(leftRenderer);

        tbl.getColumnModel().getColumn(3).setPreferredWidth(115);
        tbl.getColumnModel().getColumn(3).setCellRenderer(centerRenderer);
    }

    private void loadDoctorsFromDb() {
        try {
            linkedList.clear();
            doctorBST.clear();
            doctorIDs.clear();
            model.setRowCount(0);

            for (String[] row : doctorRepository.getAllDoctors()) {
                if (doctorIDs.add(row[1])) {
                    linkedList.add(row);
                    doctorBST.insert(row);
                    model.addRow(row);
                }
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Failed to load doctors: " + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private int findTableRowByDoctorId(String doctorId) {
        for (int i = 0; i < model.getRowCount(); i++) {
            if (model.getValueAt(i, 1).toString().equalsIgnoreCase(doctorId)) {
                return i;
            }
        }
        return -1;
    }

    private void openSearchDialog() {
        SearchDoctorDialog searchDialog = new SearchDoctorDialog(this);
        searchDialog.setVisible(true);

        if (!searchDialog.isSubmitted()) {
            return;
        }

        String doctorID = searchDialog.getSearchId();
        String[] foundDoctor = doctorBST.search(doctorID);

        if (foundDoctor != null) {
            int rowIndex = findTableRowByDoctorId(foundDoctor[1]);
            if (rowIndex != -1) {
                table.setRowSelectionInterval(rowIndex, rowIndex);
                table.scrollRectToVisible(table.getCellRect(rowIndex, 0, true));
            }
            txtname.setText(foundDoctor[0]);
            txtid.setText(foundDoctor[1]);
            txtspecialty.setText(foundDoctor[2]);
            txtpatient.setText(foundDoctor[3]);

            DoctorDetailsDialog detailsDialog = new DoctorDetailsDialog(this, foundDoctor);
            detailsDialog.setVisible(true);
        } else {
            JOptionPane.showMessageDialog(this, "Doctor not found.", "Search Result", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void openUpdateDialog(int row) {
        String currentName = model.getValueAt(row, 0).toString();
        String oldDocId = model.getValueAt(row, 1).toString();
        String currentSpecialty = model.getValueAt(row, 2).toString();
        String currentPatientId = model.getValueAt(row, 3).toString();

        UpdateDoctorDialog dialog = new UpdateDoctorDialog(
                this, currentName, oldDocId, currentSpecialty, currentPatientId
        );
        dialog.setVisible(true);

        if (!dialog.isSaved()) {
            return;
        }

        try {
            doctorRepository.updateDoctor(
                    dialog.getDoctorName(),
                    dialog.getDoctorId(),
                    dialog.getSpecialty(),
                    dialog.getPatientId(),
                    oldDocId
            );
            loadDoctorsFromDb();
            JOptionPane.showMessageDialog(this, "Doctor updated successfully!");
            clearFields();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == add) {
            String doctorName = txtname.getText().trim(), doctorID = txtid.getText().trim();
            String doctorSpecialty = txtspecialty.getText().trim(), patientID = txtpatient.getText().trim();

            if (doctorName.isEmpty() || doctorID.isEmpty() || doctorSpecialty.isEmpty() || patientID.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill in all information.", "Input Error", JOptionPane.ERROR_MESSAGE);
            } else if (!isValidPatientId(patientID)) {
                JOptionPane.showMessageDialog(this, "Patient ID may only contain letters, numbers, hyphens (-), or underscores (_).", "Input Error", JOptionPane.ERROR_MESSAGE);
            } else {
                try {
                    if (doctorIDs.contains(doctorID) || doctorRepository.idExists(doctorID, null)) {
                        JOptionPane.showMessageDialog(this, "Doctor ID already exists.", "Input Error", JOptionPane.ERROR_MESSAGE);
                    } else {
                        doctorRepository.addDoctor(doctorName, doctorID, doctorSpecialty, patientID);
                        loadDoctorsFromDb();
                        JOptionPane.showMessageDialog(this, "Doctor added successfully!");
                        clearFields();
                    }
                } catch (SQLException ex) {
                    JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
                }
            }

        } else if (e.getSource() == delete) {
            int row = table.getSelectedRow();
            if (row != -1) {
                int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete this doctor?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    try {
                        doctorRepository.deleteDoctor(model.getValueAt(row, 1).toString());
                        loadDoctorsFromDb();
                        clearFields();
                        JOptionPane.showMessageDialog(this, "Doctor deleted successfully!");
                    } catch (SQLException ex) {
                        JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
                    }
                }
            } else {
                JOptionPane.showMessageDialog(this, "Please select a doctor to delete.", "Input Error", JOptionPane.ERROR_MESSAGE);
            }

        } else if (e.getSource() == update) {
            int row = table.getSelectedRow();
            if (row != -1) {
                openUpdateDialog(row);
            } else {
                JOptionPane.showMessageDialog(this, "Please select a doctor to update.", "Input Error", JOptionPane.ERROR_MESSAGE);
            }

        } else if (e.getSource() == search) {
            openSearchDialog();

        } else if (e.getSource() == back) {
            dispose();
        }
    }

    private void clearFields() {
        txtname.setText("");
        txtid.setText("");
        txtspecialty.setText("");
        txtpatient.setText("");
        table.clearSelection();
    }

    private class SearchDoctorDialog extends JDialog {

        private final JTextField searchField;
        private boolean submitted = false;
        private String searchId;

        public SearchDoctorDialog(Frame owner) {
            super(owner, "Search Doctor", true);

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
            addFormRow(form, gbc, 0, createFieldLabel("Doctor's ID:"), searchField);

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
                JOptionPane.showMessageDialog(this, "Please enter the Doctor's ID.", "Input Error", JOptionPane.ERROR_MESSAGE);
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

    private class DoctorDetailsDialog extends JDialog {

        public DoctorDetailsDialog(Frame owner, String[] doctorRow) {
            super(owner, "Doctor Details - " + doctorRow[1], true);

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

            addFormRow(form, gbc, 0, createFieldLabel("Doctor's Name:"), createReadOnlyField(doctorRow[0]));
            addFormRow(form, gbc, 1, createFieldLabel("Doctor's ID:"), createReadOnlyField(doctorRow[1]));
            addFormRow(form, gbc, 2, createFieldLabel("Doctor's Specialty:"), createReadOnlyField(doctorRow[2]));
            addFormRow(form, gbc, 3, createFieldLabel("Patient ID:"), createReadOnlyField(doctorRow[3]));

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

    private class UpdateDoctorDialog extends JDialog {

        private final String originalDocId;
        private final JTextField dialogNameField;
        private final JTextField dialogIdField;
        private final JTextField dialogSpecialtyField;
        private final JTextField dialogPatientField;

        private boolean saved = false;
        private String doctorName;
        private String doctorId;
        private String specialty;
        private String patientId;

        public UpdateDoctorDialog(Frame owner, String docName, String docId, String docSpecialty, String patId) {
            super(owner, "Update Doctor - " + docId, true);
            this.originalDocId = docId;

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

            dialogNameField = createInputField();
            dialogNameField.setText(docName);

            dialogIdField = createInputField();
            dialogIdField.setText(docId);

            dialogSpecialtyField = createInputField();
            dialogSpecialtyField.setText(docSpecialty);

            dialogPatientField = createInputField();
            dialogPatientField.setText(patId);

            addFormRow(form, gbc, 0, createFieldLabel("Doctor's Name:"), dialogNameField);
            addFormRow(form, gbc, 1, createFieldLabel("Doctor's ID:"), dialogIdField);
            addFormRow(form, gbc, 2, createFieldLabel("Doctor's Specialty:"), dialogSpecialtyField);
            addFormRow(form, gbc, 3, createFieldLabel("Patient ID:"), dialogPatientField);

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
            String newName = dialogNameField.getText().trim();
            String newId = dialogIdField.getText().trim();
            String newSpecialty = dialogSpecialtyField.getText().trim();
            String newPatientId = dialogPatientField.getText().trim();

            if (newName.isEmpty() || newId.isEmpty() || newSpecialty.isEmpty() || newPatientId.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill in all information.", "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (!isValidPatientId(newPatientId)) {
                JOptionPane.showMessageDialog(this, "Patient ID may only contain letters, numbers, hyphens (-), or underscores (_).", "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            try {
                if (!newId.equals(originalDocId) && doctorIDs.contains(newId)) {
                    JOptionPane.showMessageDialog(this, "Doctor ID already exists.", "Input Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                if (doctorRepository.idExists(newId, originalDocId)) {
                    JOptionPane.showMessageDialog(this, "Doctor ID already exists.", "Input Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            this.doctorName = newName;
            this.doctorId = newId;
            this.specialty = newSpecialty;
            this.patientId = newPatientId;
            this.saved = true;
            dispose();
        }

        public boolean isSaved() {
            return saved;
        }

        public String getDoctorName() {
            return doctorName;
        }

        public String getDoctorId() {
            return doctorId;
        }

        public String getSpecialty() {
            return specialty;
        }

        public String getPatientId() {
            return patientId;
        }
    }
}