package com.mycompany.hospitalmanagement;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.SQLException;
import java.util.LinkedList;
import java.util.HashSet;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class Doctor extends JFrame implements ActionListener {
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
        if (instance == null || !instance.isDisplayable()) instance = new Doctor();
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
        setSize(650, 600);
        setLayout(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        title = new JLabel("DOCTORS MANAGEMENT");
        title.setBounds(220, 20, 250, 20);
        add(title);

        name = new JLabel("Doctor's Name:");
        name.setBounds(50, 70, 130, 20);
        add(name);

        id = new JLabel("Doctor's ID:");
        id.setBounds(50, 110, 130, 20);
        add(id);

        specialty = new JLabel("Doctor's Specialty:");
        specialty.setBounds(50, 150, 130, 20);
        add(specialty);

        patientid = new JLabel("Patient ID:");
        patientid.setBounds(50, 190, 130, 20);
        add(patientid);

        txtname = new JTextField();
        txtname.setBounds(200, 70, 250, 25);
        add(txtname);

        txtid = new JTextField();
        txtid.setBounds(200, 110, 250, 25);
        add(txtid);

        txtspecialty = new JTextField();
        txtspecialty.setBounds(200, 150, 250, 25);
        add(txtspecialty);

        txtpatient = new JTextField();
        txtpatient.setBounds(200, 190, 250, 25);
        add(txtpatient);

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

        String[] columnNames = {"Doctor Name", "Doctor ID", "Specialty", "Patient ID"};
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
                txtname.setText(model.getValueAt(row, 0).toString());
                txtid.setText(model.getValueAt(row, 1).toString());
                txtspecialty.setText(model.getValueAt(row, 2).toString());
                txtpatient.setText(model.getValueAt(row, 3).toString());
            }
        });

        loadDoctorsFromDb();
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

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == add) {
            String doctorName = txtname.getText().trim(), doctorID = txtid.getText().trim();
            String doctorSpecialty = txtspecialty.getText().trim(), patientID = txtpatient.getText().trim();

            if (doctorName.isEmpty() || doctorID.isEmpty() || doctorSpecialty.isEmpty() || patientID.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill in all information.", "Input Error", JOptionPane.ERROR_MESSAGE);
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
                String doctorName = txtname.getText().trim(), newDocId = txtid.getText().trim();
                String doctorSpecialty = txtspecialty.getText().trim(), patientID = txtpatient.getText().trim();

                if (doctorName.isEmpty() || newDocId.isEmpty() || doctorSpecialty.isEmpty() || patientID.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Please fill in all information.", "Input Error", JOptionPane.ERROR_MESSAGE);
                } else {
                    try {
                        String oldDocId = model.getValueAt(row, 1).toString();

                        if (!newDocId.equals(oldDocId) && doctorIDs.contains(newDocId)) {
                            JOptionPane.showMessageDialog(this, "Doctor ID already exists.", "Input Error", JOptionPane.ERROR_MESSAGE);
                            return;
                        }

                        if (doctorRepository.idExists(newDocId, oldDocId)) {
                            JOptionPane.showMessageDialog(this, "Doctor ID already exists.", "Input Error", JOptionPane.ERROR_MESSAGE);
                            return;
                        }

                        doctorRepository.updateDoctor(doctorName, newDocId, doctorSpecialty, patientID, oldDocId);
                        loadDoctorsFromDb();
                        JOptionPane.showMessageDialog(this, "Doctor updated successfully!");
                        clearFields();
                    } catch (SQLException ex) {
                        JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
                    }
                }
            } else {
                JOptionPane.showMessageDialog(this, "Please select a doctor to update.", "Input Error", JOptionPane.ERROR_MESSAGE);
            }

        } else if (e.getSource() == search) {
            String doctorID = txtid.getText().trim();
            if (doctorID.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter the Doctor's ID.", "Input Error", JOptionPane.ERROR_MESSAGE);
            } else {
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
                } else {
                    JOptionPane.showMessageDialog(this, "Doctor not found.", "Search Result", JOptionPane.INFORMATION_MESSAGE);
                }
            }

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
}