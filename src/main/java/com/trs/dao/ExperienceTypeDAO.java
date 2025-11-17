package com.trs.dao;

import com.trs.model.ExperienceType;
import com.trs.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ExperienceTypeDAO {
    private Connection connection;

    public ExperienceTypeDAO() {
        this.connection = DatabaseConnection.getInstance().getConnection();
    }

    public List<ExperienceType> getAllExperienceTypes() {
        List<ExperienceType> types = new ArrayList<>();
        String query = "SELECT * FROM ExperienceTypes ORDER BY experience_id";
        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                types.add(new ExperienceType(
                        rs.getInt("experience_id"),
                        rs.getString("name"),
                        rs.getDouble("price_multiplier")));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return types;
    }

    public ExperienceType getExperienceTypeById(int experienceId) {
        String query = "SELECT * FROM ExperienceTypes WHERE experience_id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setInt(1, experienceId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return new ExperienceType(
                        rs.getInt("experience_id"),
                        rs.getString("name"),
                        rs.getDouble("price_multiplier"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean updateExperienceType(ExperienceType experienceType) {
        String query = "UPDATE ExperienceTypes SET name = ?, price_multiplier = ? WHERE experience_id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setString(1, experienceType.getExperienceName());
            stmt.setDouble(2, experienceType.getPriceMultiplier());
            stmt.setInt(3, experienceType.getExperienceId());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
