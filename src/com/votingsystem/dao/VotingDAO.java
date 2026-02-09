package com.votingsystem.dao;

import com.votingsystem.util.DatabaseConnection;

import java.sql.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Data Access Object for Voting operations
 */
public class VotingDAO {
    
    /**
     * Cast a vote
     */
    public boolean castVote(int userId, int electionId, int candidateId) {
        String query = "INSERT INTO votes (user_id, election_id, candidate_id) VALUES (?, ?, ?)";
        
        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false); // Start transaction
            
            // Check if user has already voted
            if (hasUserVoted(userId, electionId, conn)) {
                System.out.println("User has already voted in this election!");
                conn.rollback();
                return false;
            }
            
            // Insert vote
            try (PreparedStatement pstmt = conn.prepareStatement(query)) {
                pstmt.setInt(1, userId);
                pstmt.setInt(2, electionId);
                pstmt.setInt(3, candidateId);
                
                int rowsAffected = pstmt.executeUpdate();
                
                if (rowsAffected > 0) {
                    // Update user's voting status
                    updateUserVotingStatus(userId, true, conn);
                    conn.commit();
                    return true;
                } else {
                    conn.rollback();
                    return false;
                }
            }
            
        } catch (SQLException e) {
            System.err.println("Error casting vote: " + e.getMessage());
            e.printStackTrace();
            try {
                if (conn != null) {
                    conn.rollback();
                }
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            return false;
        } finally {
            try {
                if (conn != null) {
                    conn.setAutoCommit(true);
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
    
    /**
     * Check if user has already voted (with transaction support)
     */
    private boolean hasUserVoted(int userId, int electionId, Connection conn) throws SQLException {
        String query = "SELECT COUNT(*) FROM votes WHERE user_id = ? AND election_id = ?";
        
        try (PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setInt(1, userId);
            pstmt.setInt(2, electionId);
            
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        }
        
        return false;
    }
    
    /**
     * Update user's voting status (with transaction support)
     */
    private void updateUserVotingStatus(int userId, boolean hasVoted, Connection conn) throws SQLException {
        String query = "UPDATE users SET has_voted = ? WHERE user_id = ?";
        
        try (PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setBoolean(1, hasVoted);
            pstmt.setInt(2, userId);
            pstmt.executeUpdate();
        }
    }
    
    /**
     * Get election results
     */
    public Map<String, Integer> getElectionResults(int electionId) {
        Map<String, Integer> results = new HashMap<>();
        
        String query = "SELECT c.candidate_name, COUNT(v.vote_id) as vote_count " +
                       "FROM candidates c " +
                       "LEFT JOIN votes v ON c.candidate_id = v.candidate_id AND v.election_id = ? " +
                       "WHERE c.election_id = ? " +
                       "GROUP BY c.candidate_id, c.candidate_name " +
                       "ORDER BY vote_count DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setInt(1, electionId);
            pstmt.setInt(2, electionId);
            
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                String candidateName = rs.getString("candidate_name");
                int voteCount = rs.getInt("vote_count");
                results.put(candidateName, voteCount);
            }
            
        } catch (SQLException e) {
            System.err.println("Error fetching election results: " + e.getMessage());
            e.printStackTrace();
        }
        
        return results;
    }
    
    /**
     * Get total votes cast in an election
     */
    public int getTotalVotes(int electionId) {
        String query = "SELECT COUNT(*) as total FROM votes WHERE election_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setInt(1, electionId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt("total");
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting total votes: " + e.getMessage());
            e.printStackTrace();
        }
        
        return 0;
    }
}