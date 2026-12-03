package com.mycompany.hospitalmanagement;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.SQLException;
import java.util.LinkedList;
import java.util.List;
import java.util.HashSet;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class Patient extends JFrame implements ActionListener {
    private static Patient instance;
    private DefaultTableModel model;
    private JTable table;
    private JScrollPane scrollPane;
    private LinkedList<String[]> linkedList;
    private final RecordBST<String[], String> patientBST;
    private HashSet<String> patientIDs = new HashSet<>();
    private final PatientDB patientRepository = new PatientDB();

    private JLabel title, lblId, lblName, lblAge, lblHistory;
    private JTextField txtId, txtName, txtAge, txtHistory;
    private JButton add, update, delete, search, back;

    public static void openWindow() {
        if (instance == null || !instance.isDisplayable()) instance = new Patient();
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
        setSize(650, 600);
        setLayout(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        title = new JLabel("PATIENT MANAGEMENT");
        title.setBounds(230, 20, 250, 20);
        add(title);

        lblId = new JLabel("Patient ID:");
        lblId.setBounds(50, 70, 130, 20);
        add(lblId);

        lblName = new JLabel("Name:");
        lblName.setBounds(50, 110, 130, 20);
        add(lblName);

        lblAge = new JLabel("Age:");
        lblAge.setBounds(50, 150, 130, 20);
        add(lblAge);

        lblHistory = new JLabel("Medical History:");
        lblHistory.setBounds(50, 190, 130, 20);
        add(lblHistory);

        txtId = new JTextField();
        txtId.setBounds(200, 70, 250, 25);
        add(txtId);

        txtName = new JTextField();
        txtName.setBounds(200, 110, 250, 25);
        add(txtName);

        txtAge = new JTextField();
        txtAge.setBounds(200, 150, 250, 25);
        add(txtAge);

        txtHistory = new JTextField();
        txtHistory.setBounds(200, 190, 250, 25);
        add(txtHistory);

        add = new JButton("Add");
        add.setBounds(50, 240, 90, 30);
        add(add);

        delete = new JButton("Delete");
        delete.setBounds(155, 240, 90, 30);
        add(delete);

        update = new JButton("Update");
        update.setBounds(260, 240, 90, 30);
        add(update);

        search = new JButton("Search");
        search.setBounds(365, 240, 90, 30);
        add(search);

        String[] columnNames = {"Patient ID", "Name", "Age", "Medical History"};
        model = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(model);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        scrollPane = new JScrollPane(table);
        scrollPane.setBounds(50, 290, 530, 200);
        add(scrollPane);

        back = new JButton("Back");
        back.setBounds(250, 505, 150, 30);
        add(back);

        add.addActionListener(this);
        update.addActionListener(this);
        delete.addActionListener(this);
        search.addActionListener(this);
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

    private void loadPatientsFromDb() {
        try {
            linkedList.clear();
            patientBST.clear();
            patientIDs.clear();
            model.setRowCount(0);

            for (String[] row : patientRepository.getAllPatients()) {
                linkedList.add(row);
                patientBST.insert(row);
                patientIDs.add(row[0].toLowerCase());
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
                String patientID = txtId.getText().trim(), patientName = txtName.getText().trim();
                String patientAge = txtAge.getText().trim(), patientHistory = txtHistory.getText().trim();

                if (patientID.isEmpty() || patientName.isEmpty() || patientAge.isEmpty() || patientHistory.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Please fill in all information.", "Input Error", JOptionPane.ERROR_MESSAGE);
                } else {
                    try {
                        int age = Integer.parseInt(patientAge);
                        String oldId = model.getValueAt(row, 0).toString();

                        if (age <= 0) {
                            JOptionPane.showMessageDialog(this, "Age must be greater than zero!", "Input Error", JOptionPane.ERROR_MESSAGE);
                            return;
                        }

                        if (!patientID.equalsIgnoreCase(oldId) && patientIDs.contains(patientID.toLowerCase())) {
                            JOptionPane.showMessageDialog(this, "Patient ID already exists!", "Input Error", JOptionPane.ERROR_MESSAGE);
                            return;
                        }

                        patientRepository.updatePatient(patientID, patientName, age, patientHistory, oldId);
                        loadPatientsFromDb();
                        clearFields();
                        JOptionPane.showMessageDialog(this, "Patient updated successfully!");
                    } catch (NumberFormatException ex) {
                        JOptionPane.showMessageDialog(this, "Age must be a number!", "Input Error", JOptionPane.ERROR_MESSAGE);
                    } catch (SQLException ex) {
                        JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
                    }
                }
            } else {
                JOptionPane.showMessageDialog(this, "Please select a patient to update.", "Input Error", JOptionPane.ERROR_MESSAGE);
            }

        } else if (e.getSource() == search) {
            String searchID = txtId.getText().trim();
            if (searchID.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter the Patient ID to search.", "Input Error", JOptionPane.ERROR_MESSAGE);
            } else {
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
                } else {
                    JOptionPane.showMessageDialog(this, "Patient not found.", "Search Result", JOptionPane.INFORMATION_MESSAGE);
                }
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
}