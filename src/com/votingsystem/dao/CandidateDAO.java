package com.votingsystem.dao;

import com.votingsystem.model.Candidate;
import com.votingsystem.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Candidate operations
 */
public class CandidateDAO {
    
    /**
     * Get all candidates for a specific election
     */
    public List<Candidate> getCandidatesByElection(int electionId) {
        List<Candidate> candidates = new ArrayList<>();
        String query = "SELECT * FROM candidates WHERE election_id = ? ORDER BY candidate_id";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setInt(1, electionId);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                candidates.add(extractCandidateFromResultSet(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("Error fetching candidates: " + e.getMessage());
            e.printStackTrace();
        }
        
        return candidates;
    }
    
    /**
     * Get candidate by ID
     */
    public Candidate getCandidateById(int candidateId) {
        String query = "SELECT * FROM candidates WHERE candidate_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setInt(1, candidateId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return extractCandidateFromResultSet(rs);
            }
            
        } catch (SQLException e) {
            System.err.println("Error fetching candidate: " + e.getMessage());
            e.printStackTrace();
        }
        
        return null;
    }
    
    /**
     * Add a new candidate
     */
    public boolean addCandidate(Candidate candidate) {
        String query = "INSERT INTO candidates (election_id, candidate_name, party_name, symbol, description) " +
                       "VALUES (?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setInt(1, candidate.getElectionId());
            pstmt.setString(2, candidate.getCandidateName());
            pstmt.setString(3, candidate.getPartyName());
            pstmt.setString(4, candidate.getSymbol());
            pstmt.setString(5, candidate.getDescription());
            
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            System.err.println("Error adding candidate: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Get vote count for a candidate
     */
    public int getVoteCount(int candidateId) {
        String query = "SELECT COUNT(*) as vote_count FROM votes WHERE candidate_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setInt(1, candidateId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt("vote_count");
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting vote count: " + e.getMessage());
            e.printStackTrace();
        }
        
        return 0;
    }
    
    /**
     * Extract Candidate object from ResultSet
     */
    private Candidate extractCandidateFromResultSet(ResultSet rs) throws SQLException {
        Candidate candidate = new Candidate();
        candidate.setCandidateId(rs.getInt("candidate_id"));
        candidate.setElectionId(rs.getInt("election_id"));
        candidate.setCandidateName(rs.getString("candidate_name"));
        candidate.setPartyName(rs.getString("party_name"));
        candidate.setSymbol(rs.getString("symbol"));
        candidate.setDescription(rs.getString("description"));
        candidate.setPhotoUrl(rs.getString("photo_url"));
        return candidate;
    }
}