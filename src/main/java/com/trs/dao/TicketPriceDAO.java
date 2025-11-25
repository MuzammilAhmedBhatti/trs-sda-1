package com.trs.dao;

import com.trs.model.TicketPrice;
import com.trs.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TicketPriceDAO {
    private Connection connection;

    public TicketPriceDAO() {
        this.connection = DatabaseConnection.getInstance().getConnection();
    }

    public double getBasePrice() {
        String query = "SELECT base_price FROM TicketPrices LIMIT 1";
        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getDouble("base_price");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 10.00; // Default fallback
    }

    public boolean updateBasePrice(double newPrice) {
        String query = "UPDATE TicketPrices SET base_price = ?";
        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setDouble(1, newPrice);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public double calculatePrice(int experienceId) {
        String query = "SELECT tp.base_price, et.price_multiplier " +
                "FROM TicketPrices tp, ExperienceTypes et " +
                "WHERE et.experience_id = ? LIMIT 1";
        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setInt(1, experienceId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                double basePrice = rs.getDouble("base_price");
                double multiplier = rs.getDouble("price_multiplier");
                return basePrice * multiplier;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 10.00;
    }

    public List<TicketPrice> getAllPrices() {
        List<TicketPrice> prices = new ArrayList<>();
        String query = "SELECT * FROM TicketPrices";
        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                prices.add(new TicketPrice(
                        rs.getInt("price_id"),
                        rs.getDouble("base_price"),
                        rs.getInt("experience_id"),
                        rs.getDate("effective_date")));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return prices;
    }
}
