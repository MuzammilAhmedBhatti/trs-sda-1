package com.trs.dao;

import com.trs.util.DatabaseConnection;

import java.sql.*;

public class TicketDAO {
    private Connection connection;

    public TicketDAO() {
        this.connection = DatabaseConnection.getInstance().getConnection();
    }

    public boolean createTicket(int bookingId, int seatId) {
        String query = "INSERT INTO Tickets (booking_id, seat_id) VALUES (?, ?)";
        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setInt(1, bookingId);
            stmt.setInt(2, seatId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
