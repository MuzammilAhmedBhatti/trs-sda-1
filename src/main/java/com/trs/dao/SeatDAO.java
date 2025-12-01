package com.trs.dao;

import com.trs.model.Seat;
import com.trs.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SeatDAO {
    private Connection connection;

    public SeatDAO() {
        this.connection = DatabaseConnection.getInstance().getConnection();
    }

    public List<Seat> getSeatsBySchedule(int scheduleId) {
        List<Seat> seats = new ArrayList<>();
        String query = "SELECT * FROM Seats WHERE schedule_id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setInt(1, scheduleId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                seats.add(new Seat(
                        rs.getInt("seat_id"),
                        rs.getInt("schedule_id"),
                        rs.getString("seat_number"),
                        rs.getString("seat_type"),
                        rs.getBoolean("is_available")));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return seats;
    }

    public Map<String, Boolean> getSeatAvailability(int scheduleId) {
        Map<String, Boolean> seatAvailability = new HashMap<>();
        String query = "SELECT seat_number, is_available FROM Seats WHERE schedule_id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setInt(1, scheduleId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                seatAvailability.put(rs.getString("seat_number"), rs.getBoolean("is_available"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return seatAvailability;
    }

    public boolean createSeatsForSchedule(int scheduleId) {
        // Create 80 seats (A1-H10) for the schedule
        String query = "INSERT INTO Seats (schedule_id, seat_number, seat_type, is_available) VALUES (?, ?, ?, ?)";
        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            for (int row = 0; row < 8; row++) {
                for (int col = 1; col <= 10; col++) {
                    String seatNumber = (char) ('A' + row) + String.valueOf(col);
                    stmt.setInt(1, scheduleId);
                    stmt.setString(2, seatNumber);
                    stmt.setString(3, "STANDARD");
                    stmt.setBoolean(4, true);
                    stmt.addBatch();
                }
            }
            stmt.executeBatch();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean reserveSeat(int scheduleId, String seatNumber) {
        String query = "UPDATE Seats SET is_available = false WHERE schedule_id = ? AND seat_number = ?";
        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setInt(1, scheduleId);
            stmt.setString(2, seatNumber);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean reserveSeats(int scheduleId, List<String> seatNumbers) {
        String query = "UPDATE Seats SET is_available = false WHERE schedule_id = ? AND seat_number = ?";
        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            for (String seatNumber : seatNumbers) {
                stmt.setInt(1, scheduleId);
                stmt.setString(2, seatNumber);
                stmt.addBatch();
            }
            stmt.executeBatch();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public int getSeatId(int scheduleId, String seatNumber) {
        String query = "SELECT seat_id FROM Seats WHERE schedule_id = ? AND seat_number = ?";
        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setInt(1, scheduleId);
            stmt.setString(2, seatNumber);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt("seat_id");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }
}
