package com.votingsystem.test;

import com.votingsystem.dao.*;
import com.votingsystem.model.*;
import com.votingsystem.util.DatabaseConnection;

import java.sql.Date;
import java.sql.Timestamp;
import java.util.List;
import java.util.Map;

/**
 * Test class to demonstrate system functionality
 */
public class VotingSystemTest {
    
    public static void main(String[] args) {
        System.out.println("========================================");
        System.out.println("  Online Voting System - Test Suite");
        System.out.println("========================================\n");
        
        // Initialize DAOs
        UserDAO userDAO = new UserDAO();
        ElectionDAO electionDAO = new ElectionDAO();
        CandidateDAO candidateDAO = new CandidateDAO();
        VotingDAO votingDAO = new VotingDAO();
        
        try {
            // Test 1: Database Connection
            System.out.println("Test 1: Testing Database Connection...");
            if (DatabaseConnection.getConnection() != null) {
                System.out.println("✓ Database connection successful!\n");
            } else {
                System.out.println("✗ Database connection failed!\n");
                return;
            }
            
            // Test 2: View Active Elections
            System.out.println("Test 2: Fetching Active Elections...");
            List<Election> elections = electionDAO.getActiveElections();
            System.out.println("Found " + elections.size() + " active election(s)");
            for (Election election : elections) {
                System.out.println("  - " + election.getElectionName());
            }
            System.out.println();
            
            // Test 3: View Candidates for First Election
            if (!elections.isEmpty()) {
                System.out.println("Test 3: Fetching Candidates...");
                int electionId = elections.get(0).getElectionId();
                List<Candidate> candidates = candidateDAO.getCandidatesByElection(electionId);
                System.out.println("Found " + candidates.size() + " candidate(s)");
                for (Candidate candidate : candidates) {
                    System.out.println("  - " + candidate.getCandidateName() + 
                                     " (" + candidate.getPartyName() + ")");
                }
                System.out.println();
            }
            
            // Test 4: Create Test User
            System.out.println("Test 4: Creating Test User...");
            User testUser = new User(
                "testuser" + System.currentTimeMillis(),
                "Test@123",
                "Test User",
                "test" + System.currentTimeMillis() + "@example.com",
                Date.valueOf("1990-01-01"),
                "VOTER" + System.currentTimeMillis(),
                "9876543210"
            );
            
            if (userDAO.registerUser(testUser)) {
                System.out.println("✓ Test user created successfully!");
            } else {
                System.out.println("✗ Failed to create test user!");
            }
            System.out.println();
            
            // Test 5: User Authentication
            System.out.println("Test 5: Testing User Authentication...");
            User authenticatedUser = userDAO.authenticateUser(testUser.getUsername(), "Test@123");
            if (authenticatedUser != null) {
                System.out.println("✓ User authentication successful!");
                System.out.println("  User ID: " + authenticatedUser.getUserId());
                System.out.println("  Full Name: " + authenticatedUser.getFullName());
            } else {
                System.out.println("✗ User authentication failed!");
            }
            System.out.println();
            
            // Test 6: View Election Results
            if (!elections.isEmpty()) {
                System.out.println("Test 6: Fetching Election Results...");
                int electionId = elections.get(0).getElectionId();
                Map<String, Integer> results = votingDAO.getElectionResults(electionId);
                int totalVotes = votingDAO.getTotalVotes(electionId);
                
                System.out.println("Total Votes: " + totalVotes);
                System.out.println("Results:");
                for (Map.Entry<String, Integer> entry : results.entrySet()) {
                    double percentage = totalVotes > 0 ? (entry.getValue() * 100.0 / totalVotes) : 0;
                    System.out.printf("  %-30s: %5d votes (%.2f%%)\n", 
                                    entry.getKey(), entry.getValue(), percentage);
                }
                System.out.println();
            }
            
            // Test 7: Vote Count for Candidate
            if (!elections.isEmpty()) {
                System.out.println("Test 7: Testing Vote Count Functionality...");
                int electionId = elections.get(0).getElectionId();
                List<Candidate> candidates = candidateDAO.getCandidatesByElection(electionId);
                
                if (!candidates.isEmpty()) {
                    Candidate candidate = candidates.get(0);
                    int voteCount = candidateDAO.getVoteCount(candidate.getCandidateId());
                    System.out.println("  " + candidate.getCandidateName() + 
                                     " has " + voteCount + " vote(s)");
                }
                System.out.println();
            }
            
            // Test 8: Check Election Status
            if (!elections.isEmpty()) {
                System.out.println("Test 8: Checking Election Status...");
                int electionId = elections.get(0).getElectionId();
                boolean isActive = electionDAO.isElectionActive(electionId);
                System.out.println("  Election is " + (isActive ? "ACTIVE" : "INACTIVE") + 
                                 " for voting");
                System.out.println();
            }
            
            System.out.println("========================================");
            System.out.println("  All Tests Completed!");
            System.out.println("========================================");
            
        } catch (Exception e) {
            System.err.println("Test failed with error: " + e.getMessage());
            e.printStackTrace();
        } finally {
            DatabaseConnection.closeConnection();
        }
    }
}