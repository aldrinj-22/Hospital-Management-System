package com.mycompany.hospitalmanagement;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class DoctorsDB {

    public List<String[]> getAllDoctors() throws SQLException {
        List<String[]> list = new ArrayList<>();
        String sql = "SELECT doctor_id, name, specialty, patient_id FROM doctors ORDER BY doctor_id ASC, patient_id ASC";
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

    public List<String> getPatientsByDoctorId(String doctorId) throws SQLException {
        List<String> patientIds = new ArrayList<>();
        String sql = """
            SELECT DISTINCT patient_id
            FROM doctors
            WHERE doctor_id = ? AND patient_id IS NOT NULL AND TRIM(patient_id) <> ''
            ORDER BY patient_id ASC
            """;
        try (Connection conn = DBConnnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, doctorId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    patientIds.add(rs.getString("patient_id").trim());
                }
            }
        }
        return patientIds;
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

    public boolean doctorPatientPairExists(String doctorId, String patientId) throws SQLException {
        String sql = "SELECT 1 FROM doctors WHERE doctor_id = ? AND patient_id = ?";
        try (Connection conn = DBConnnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, doctorId);
            ps.setString(2, patientId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public int addDoctorWithPatients(String name, String doctorId, String specialty, List<String> patientIds)
            throws SQLException {
        Set<String> uniquePatients = new LinkedHashSet<>();
        if (patientIds != null) {
            for (String pid : patientIds) {
                if (pid != null && !pid.trim().isEmpty()) {
                    uniquePatients.add(pid.trim());
                }
            }
        }

        String insertSql = "INSERT INTO doctors (doctor_id, name, specialty, patient_id) VALUES (?, ?, ?, ?)";
        int insertedCount = 0;

        try (Connection conn = DBConnnection.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(insertSql)) {
                if (uniquePatients.isEmpty()) {
                    ps.setString(1, doctorId);
                    ps.setString(2, name);
                    ps.setString(3, specialty);
                    ps.setNull(4, Types.VARCHAR);
                    ps.addBatch();
                } else {
                    for (String pid : uniquePatients) {
                        ps.setString(1, doctorId);
                        ps.setString(2, name);
                        ps.setString(3, specialty);
                        ps.setString(4, pid);
                        ps.addBatch();
                    }
                }
                int[] results = ps.executeBatch();
                for (int r : results) {
                    if (r >= 0 || r == PreparedStatement.SUCCESS_NO_INFO) {
                        insertedCount++;
                    }
                }
                conn.commit();
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        }
        return insertedCount;
    }

    public void replaceDoctorPatients(String name, String newDoctorId, String specialty,
                                      List<String> patientIds, String oldDoctorId) throws SQLException {
        Set<String> uniquePatients = new LinkedHashSet<>();
        if (patientIds != null) {
            for (String pid : patientIds) {
                if (pid != null && !pid.trim().isEmpty()) {
                    uniquePatients.add(pid.trim());
                }
            }
        }

        String deleteSql = "DELETE FROM doctors WHERE doctor_id = ?";
        String insertSql = "INSERT INTO doctors (doctor_id, name, specialty, patient_id) VALUES (?, ?, ?, ?)";

        try (Connection conn = DBConnnection.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement delPs = conn.prepareStatement(deleteSql);
                 PreparedStatement insPs = conn.prepareStatement(insertSql)) {

                delPs.setString(1, oldDoctorId);
                delPs.executeUpdate();

                if (uniquePatients.isEmpty()) {
                    insPs.setString(1, newDoctorId);
                    insPs.setString(2, name);
                    insPs.setString(3, specialty);
                    insPs.setNull(4, Types.VARCHAR);
                    insPs.addBatch();
                } else {
                    for (String pid : uniquePatients) {
                        insPs.setString(1, newDoctorId);
                        insPs.setString(2, name);
                        insPs.setString(3, specialty);
                        insPs.setString(4, pid);
                        insPs.addBatch();
                    }
                }
                insPs.executeBatch();
                conn.commit();
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public void addDoctor(String name, String doctorId, String specialty, String patientId) throws SQLException {
        List<String> ids = (patientId == null || patientId.trim().isEmpty()) ? List.of() : List.of(patientId.trim());
        addDoctorWithPatients(name, doctorId, specialty, ids);
    }

    public void updateDoctor(String name, String newDoctorId, String specialty, String patientId, String oldDoctorId)
            throws SQLException {
        List<String> ids = (patientId == null || patientId.trim().isEmpty()) ? List.of() : List.of(patientId.trim());
        replaceDoctorPatients(name, newDoctorId, specialty, ids, oldDoctorId);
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