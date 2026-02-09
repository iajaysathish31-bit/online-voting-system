package com.votingsystem.dao;

import com.votingsystem.model.Election;
import com.votingsystem.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Election operations
 */
public class ElectionDAO {
    
    /**
     * Get all active elections
     */
    public List<Election> getActiveElections() {
        List<Election> elections = new ArrayList<>();
        String query = "SELECT * FROM elections WHERE is_active = TRUE ORDER BY start_date";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                elections.add(extractElectionFromResultSet(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("Error fetching active elections: " + e.getMessage());
            e.printStackTrace();
        }
        
        return elections;
    }
    
    /**
     * Get election by ID
     */
    public Election getElectionById(int electionId) {
        String query = "SELECT * FROM elections WHERE election_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setInt(1, electionId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return extractElectionFromResultSet(rs);
            }
            
        } catch (SQLException e) {
            System.err.println("Error fetching election: " + e.getMessage());
            e.printStackTrace();
        }
        
        return null;
    }
    
    /**
     * Create a new election
     */
    public boolean createElection(Election election) {
        String query = "INSERT INTO elections (election_name, description, start_date, end_date, is_active) " +
                       "VALUES (?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setString(1, election.getElectionName());
            pstmt.setString(2, election.getDescription());
            pstmt.setTimestamp(3, election.getStartDate());
            pstmt.setTimestamp(4, election.getEndDate());
            pstmt.setBoolean(5, election.isActive());
            
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            System.err.println("Error creating election: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Check if election is currently active (within time period)
     */
    public boolean isElectionActive(int electionId) {
        String query = "SELECT * FROM elections WHERE election_id = ? AND is_active = 1 " +
                       "AND NOW() BETWEEN start_date AND end_date";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setInt(1, electionId);
            ResultSet rs = pstmt.executeQuery();
            
            return rs.next();
            
        } catch (SQLException e) {
            System.err.println("Error checking election status: " + e.getMessage());
            e.printStackTrace();
        }
        
        return false;
    }
    
    /**
     * Extract Election object from ResultSet
     */
    private Election extractElectionFromResultSet(ResultSet rs) throws SQLException {
        Election election = new Election();
        election.setElectionId(rs.getInt("election_id"));
        election.setElectionName(rs.getString("election_name"));
        election.setDescription(rs.getString("description"));
        election.setStartDate(rs.getTimestamp("start_date"));
        election.setEndDate(rs.getTimestamp("end_date"));
        election.setActive(rs.getBoolean("is_active"));
        election.setCreatedAt(rs.getTimestamp("created_at"));
        return election;
    }
}