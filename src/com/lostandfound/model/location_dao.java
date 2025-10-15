package com.lostandfound.dao;

import com.lostandfound.model.Location;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class LocationDAO {
    private Connection connection;
    
    public LocationDAO() {
        this.connection = DatabaseConnection.getConnection();
    }
    
    public List<Location> getAllLocations() {
        List<Location> locations = new ArrayList<>();
        String sql = "SELECT * FROM locations ORDER BY location_name";
        
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                Location location = new Location();
                location.setLocationId(rs.getInt("location_id"));
                location.setLocationName(rs.getString("location_name"));
                location.setAddress(rs.getString("address"));
                location.setCity(rs.getString("city"));
                location.setState(rs.getString("state"));
                locations.add(location);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return locations;
    }
    
    public Location getLocationById(int locationId) {
        String sql = "SELECT * FROM locations WHERE location_id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, locationId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                Location location = new Location();
                location.setLocationId(rs.getInt("location_id"));
                location.setLocationName(rs.getString("location_name"));
                location.setAddress(rs.getString("address"));
                location.setCity(rs.getString("city"));
                location.setState(rs.getString("state"));
                return location;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
}