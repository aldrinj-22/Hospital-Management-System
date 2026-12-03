package com.mycompany.hospitalmanagement;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class DoctorsDB {

    public List<String[]> getAllDoctors() throws SQLException {
        List<String[]> list = new ArrayList<>();
        String sql = "SELECT doctor_id, name, specialty, patient_id FROM doctors ORDER BY doctor_id ASC";
        try (Connection conn = DBConnnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new String[]{
                    rs.getString("name"),
                    rs.getString("doctor_id"),
                    rs.getString("specialty"),
                    rs.getString("patient_id")
                });
            }
        }
        return list;
    }

    public boolean idExists(String doctorId, String excludeDoctorId) throws SQLException {
        String sql = (excludeDoctorId == null)
                ? "SELECT 1 FROM doctors WHERE doctor_id = ?"
                : "SELECT 1 FROM doctors WHERE doctor_id = ? AND doctor_id <> ?";
        try (Connection conn = DBConnnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, doctorId);
            if (excludeDoctorId != null) {
                ps.setString(2, excludeDoctorId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public void addDoctor(String name, String doctorId, String specialty, String patientId) throws SQLException {
        String sql = "INSERT INTO doctors (doctor_id, name, specialty, patient_id) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, doctorId);
            ps.setString(2, name);
            ps.setString(3, specialty);
            ps.setString(4, patientId);
            ps.executeUpdate();
        }
    }

    public void updateDoctor(String name, String newDoctorId, String specialty, String patientId, String oldDoctorId)
            throws SQLException {
        String sql = "UPDATE doctors SET doctor_id = ?, name = ?, specialty = ?, patient_id = ? WHERE doctor_id = ?";
        try (Connection conn = DBConnnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, newDoctorId);
            ps.setString(2, name);
            ps.setString(3, specialty);
            ps.setString(4, patientId);
            ps.setString(5, oldDoctorId);
            ps.executeUpdate();
        }
    }

    public void deleteDoctor(String doctorId) throws SQLException {
        String sql = "DELETE FROM doctors WHERE doctor_id = ?";
        try (Connection conn = DBConnnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, doctorId);
            ps.executeUpdate();
        }
    }
}