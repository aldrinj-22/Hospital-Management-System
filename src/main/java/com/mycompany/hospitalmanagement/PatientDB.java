package com.mycompany.hospitalmanagement;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PatientDB {

    public List<String[]> getAllPatients() throws SQLException {
        List<String[]> list = new ArrayList<>();
        String sql = "SELECT patient_id, name, age, medical_history FROM patients ORDER BY patient_id ASC";
        try (Connection conn = DBConnnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new String[]{
                    String.valueOf(rs.getInt("patient_id")),
                    rs.getString("name"),
                    String.valueOf(rs.getInt("age")),
                    rs.getString("medical_history")
                });
            }
        }
        return list;
    }

    public boolean idExists(int id, Integer excludeId) throws SQLException {
        String sql = (excludeId == null)
                ? "SELECT 1 FROM patients WHERE patient_id = ?"
                : "SELECT 1 FROM patients WHERE patient_id = ? AND patient_id <> ?";
        try (Connection conn = DBConnnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            if (excludeId != null) {
                ps.setInt(2, excludeId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public void addPatient(int id, String name, int age, String history) throws SQLException {
        String sql = "INSERT INTO patients (patient_id, name, age, medical_history) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.setString(2, name);
            ps.setInt(3, age);
            ps.setString(4, history);
            ps.executeUpdate();
        }
    }

    public void updatePatient(int newId, String name, int age, String history, int oldId) throws SQLException {
        String sql = "UPDATE patients SET patient_id = ?, name = ?, age = ?, medical_history = ? WHERE patient_id = ?";
        try (Connection conn = DBConnnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, newId);
            ps.setString(2, name);
            ps.setInt(3, age);
            ps.setString(4, history);
            ps.setInt(5, oldId);
            ps.executeUpdate();
        }
    }

    public void deletePatient(int id) throws SQLException {
        String sql = "DELETE FROM patients WHERE patient_id = ?";
        try (Connection conn = DBConnnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}