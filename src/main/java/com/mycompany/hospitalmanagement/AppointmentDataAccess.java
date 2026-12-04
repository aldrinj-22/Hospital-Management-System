package com.mycompany.hospitalmanagement;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class AppointmentDataAccess {

    public boolean insertAppointment(String[] row) {
        String sql = "INSERT INTO appointments " +
                     "(appointment_id, patient_id, doctor_id, date_time, urgency, status) " +
                     "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBConnnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, row[0]);
            ps.setString(2, row[1]);
            ps.setString(3, row[2]);
            ps.setString(4, row[3]);
            ps.setString(5, row[4]);
            ps.setString(6, row[5]);

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<String[]> getAllAppointments() {
        List<String[]> list = new ArrayList<>();
        String sql = "SELECT appointment_id, patient_id, doctor_id, date_time, urgency, status " +
                     "FROM appointments ORDER BY date_time ASC, appointment_id ASC";

        try (Connection conn = DBConnnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(new String[]{
                    rs.getString("appointment_id"),
                    rs.getString("patient_id"),
                    rs.getString("doctor_id"),
                    rs.getString("date_time"),
                    rs.getString("urgency"),
                    rs.getString("status")
                });
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean updateDateTime(String appointmentId, String newDateTime) {
        String sql = "UPDATE appointments SET date_time = ? WHERE appointment_id = ?";

        try (Connection conn = DBConnnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, newDateTime);
            ps.setString(2, appointmentId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean updateStatus(String appointmentId, String newStatus) {
        String sql = "UPDATE appointments SET status = ? WHERE appointment_id = ?";

        try (Connection conn = DBConnnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, newStatus);
            ps.setString(2, appointmentId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}