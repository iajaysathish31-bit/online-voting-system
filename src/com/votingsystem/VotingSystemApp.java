package com.votingsystem;

import com.votingsystem.dao.*;
import com.votingsystem.model.*;
import com.votingsystem.util.DatabaseConnection;

import java.sql.Date;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

/**
 * Main application class for Online Voting System
 */
public class VotingSystemApp {
    
    private static Scanner scanner = new Scanner(System.in);
    private static UserDAO userDAO = new UserDAO();
    private static ElectionDAO electionDAO = new ElectionDAO();
    private static CandidateDAO candidateDAO = new CandidateDAO();
    private static VotingDAO votingDAO = new VotingDAO();
    
    private static User currentUser = null;
    
    public static void main(String[] args) {
        System.out.println("============================================");
        System.out.println("   ONLINE VOTING SYSTEM");
        System.out.println("============================================\n");
        
        boolean running = true;
        
        while (running) {
            if (currentUser == null) {
                running = showLoginMenu();
            } else {
                running = showMainMenu();
            }
        }
        
        DatabaseConnection.closeConnection();
        scanner.close();
        System.out.println("\nThank you for using the Online Voting System!");
    }
    
    /**
     * Show login menu
     */
    private static boolean showLoginMenu() {
        System.out.println("\n--- Login Menu ---");
        System.out.println("1. Login");
        System.out.println("2. Register");
        System.out.println("3. Exit");
        System.out.print("Choose an option: ");
        
        int choice = getIntInput();
        
        switch (choice) {
            case 1:
                login();
                break;
            case 2:
                register();
                break;
            case 3:
                return false;
            default:
                System.out.println("Invalid choice! Please try again.");
        }
        
        return true;
    }
    
    /**
     * Show main menu after login
     */
    private static boolean showMainMenu() {
        System.out.println("\n--- Main Menu ---");
        System.out.println("Welcome, " + currentUser.getFullName() + "!");
        System.out.println("1. View Active Elections");
        System.out.println("2. Cast Vote");
        System.out.println("3. View Election Results");
        System.out.println("4. My Profile");
        System.out.println("5. Logout");
        System.out.println("6. Exit");
        System.out.print("Choose an option: ");
        
        int choice = getIntInput();
        
        switch (choice) {
            case 1:
                viewActiveElections();
                break;
            case 2:
                castVote();
                break;
            case 3:
                viewElectionResults();
                break;
            case 4:
                viewProfile();
                break;
            case 5:
                logout();
                break;
            case 6:
                return false;
            default:
                System.out.println("Invalid choice! Please try again.");
        }
        
        return true;
    }
    
    /**
     * User login
     */
    private static void login() {
        System.out.println("\n--- User Login ---");
        System.out.print("Username: ");
        String username = scanner.nextLine();
        
        System.out.print("Password: ");
        String password = scanner.nextLine();
        
        currentUser = userDAO.authenticateUser(username, password);
        
        if (currentUser != null) {
            System.out.println("Login successful! Welcome, " + currentUser.getFullName());
        } else {
            System.out.println("Invalid credentials! Please try again.");
        }
    }
    
    /**
     * User registration
     */
    private static void register() {
        System.out.println("\n--- User Registration ---");
        
        System.out.print("Username: ");
        String username = scanner.nextLine();
        
        System.out.print("Password: ");
        String password = scanner.nextLine();
        
        System.out.print("Full Name: ");
        String fullName = scanner.nextLine();
        
        System.out.print("Email: ");
        String email = scanner.nextLine();
        
        System.out.print("Date of Birth (YYYY-MM-DD): ");
        String dobString = scanner.nextLine();
        Date dob = Date.valueOf(dobString);
        
        System.out.print("Voter ID: ");
        String voterId = scanner.nextLine();
        
        System.out.print("Phone Number: ");
        String phoneNumber = scanner.nextLine();
        
        User user = new User(username, password, fullName, email, dob, voterId, phoneNumber);
        
        if (userDAO.registerUser(user)) {
            System.out.println("Registration successful! You can now login.");
        } else {
            System.out.println("Registration failed! Please try again with different credentials.");
        }
    }
    
    /**
     * View active elections
     */
    private static void viewActiveElections() {
        System.out.println("\n--- Active Elections ---");
        
        List<Election> elections = electionDAO.getActiveElections();
        
        if (elections.isEmpty()) {
            System.out.println("No active elections available at the moment.");
            return;
        }
        
        for (Election election : elections) {
            System.out.println("\nElection ID: " + election.getElectionId());
            System.out.println("Name: " + election.getElectionName());
            System.out.println("Description: " + election.getDescription());
            System.out.println("Start Date: " + election.getStartDate());
            System.out.println("End Date: " + election.getEndDate());
            System.out.println("Status: " + (electionDAO.isElectionActive(election.getElectionId()) ? 
                             "OPEN FOR VOTING" : "SCHEDULED"));
            System.out.println("----------------------------------------");
        }
    }
    
    /**
     * Cast vote
     */
    private static void castVote() {
        System.out.println("\n--- Cast Your Vote ---");
        
        // Show active elections
        List<Election> elections = electionDAO.getActiveElections();
        
        if (elections.isEmpty()) {
            System.out.println("No active elections available for voting.");
            return;
        }
        
        System.out.println("Available Elections:");
        for (Election election : elections) {
            System.out.println(election.getElectionId() + ". " + election.getElectionName());
        }
        
        System.out.print("\nEnter Election ID to vote in: ");
        int electionId = getIntInput();
        
        // Check if election exists and is active
        Election election = electionDAO.getElectionById(electionId);
        if (election == null) {
            System.out.println("Invalid election ID!");
            return;
        }
        
        if (!electionDAO.isElectionActive(electionId)) {
            System.out.println("This election is not currently open for voting!");
            return;
        }
        
        // Check if user has already voted
        if (userDAO.hasUserVoted(currentUser.getUserId(), electionId)) {
            System.out.println("You have already voted in this election!");
            return;
        }
        
        // Show candidates
        List<Candidate> candidates = candidateDAO.getCandidatesByElection(electionId);
        
        if (candidates.isEmpty()) {
            System.out.println("No candidates available for this election.");
            return;
        }
        
        System.out.println("\n--- Candidates ---");
        for (Candidate candidate : candidates) {
            System.out.println("\nCandidate ID: " + candidate.getCandidateId());
            System.out.println("Name: " + candidate.getCandidateName());
            System.out.println("Party: " + candidate.getPartyName());
            System.out.println("Symbol: " + candidate.getSymbol());
            System.out.println("Description: " + candidate.getDescription());
            System.out.println("----------------------------------------");
        }
        
        System.out.print("\nEnter Candidate ID to vote for: ");
        int candidateId = getIntInput();
        
        // Verify candidate
        Candidate selectedCandidate = candidateDAO.getCandidateById(candidateId);
        if (selectedCandidate == null || selectedCandidate.getElectionId() != electionId) {
            System.out.println("Invalid candidate ID for this election!");
            return;
        }
        
        // Confirm vote
        System.out.println("\nYou are voting for: " + selectedCandidate.getCandidateName() + 
                          " (" + selectedCandidate.getPartyName() + ")");
        System.out.print("Confirm your vote (yes/no): ");
        String confirm = scanner.nextLine();
        
        if (confirm.equalsIgnoreCase("yes")) {
            if (votingDAO.castVote(currentUser.getUserId(), electionId, candidateId)) {
                System.out.println("\n*** Vote cast successfully! ***");
                System.out.println("Thank you for participating in democracy!");
                // Refresh user data
                currentUser = userDAO.getUserById(currentUser.getUserId());
            } else {
                System.out.println("Failed to cast vote. Please try again.");
            }
        } else {
            System.out.println("Vote cancelled.");
        }
    }
    
    /**
     * View election results
     */
    private static void viewElectionResults() {
        System.out.println("\n--- Election Results ---");
        
        List<Election> elections = electionDAO.getActiveElections();
        
        if (elections.isEmpty()) {
            System.out.println("No elections available.");
            return;
        }
        
        System.out.println("Available Elections:");
        for (Election election : elections) {
            System.out.println(election.getElectionId() + ". " + election.getElectionName());
        }
        
        System.out.print("\nEnter Election ID to view results: ");
        int electionId = getIntInput();
        
        Election election = electionDAO.getElectionById(electionId);
        if (election == null) {
            System.out.println("Invalid election ID!");
            return;
        }
        
        System.out.println("\n--- Results for: " + election.getElectionName() + " ---");
        
        Map<String, Integer> results = votingDAO.getElectionResults(electionId);
        int totalVotes = votingDAO.getTotalVotes(electionId);
        
        System.out.println("Total Votes Cast: " + totalVotes);
        System.out.println("\nCandidate-wise Results:");
        System.out.println("----------------------------------------");
        
        for (Map.Entry<String, Integer> entry : results.entrySet()) {
            String candidateName = entry.getKey();
            int voteCount = entry.getValue();
            double percentage = totalVotes > 0 ? (voteCount * 100.0 / totalVotes) : 0;
            
            System.out.printf("%-30s: %5d votes (%.2f%%)\n", candidateName, voteCount, percentage);
        }
        
        System.out.println("----------------------------------------");
    }
    
    /**
     * View user profile
     */
    private static void viewProfile() {
        System.out.println("\n--- My Profile ---");
        System.out.println("User ID: " + currentUser.getUserId());
        System.out.println("Username: " + currentUser.getUsername());
        System.out.println("Full Name: " + currentUser.getFullName());
        System.out.println("Email: " + currentUser.getEmail());
        System.out.println("Voter ID: " + currentUser.getVoterId());
        System.out.println("Phone: " + currentUser.getPhoneNumber());
        System.out.println("Date of Birth: " + currentUser.getDateOfBirth());
        System.out.println("Voting Status: " + (currentUser.isHasVoted() ? "Voted" : "Not Voted"));
        System.out.println("Registration Date: " + currentUser.getRegistrationDate());
    }
    
    /**
     * Logout
     */
    private static void logout() {
        currentUser = null;
        System.out.println("Logged out successfully!");
    }
    
    /**
     * Helper method to get integer input
     */
    private static int getIntInput() {
        while (true) {
            try {
                int value = Integer.parseInt(scanner.nextLine());
                return value;
            } catch (NumberFormatException e) {
                System.out.print("Invalid input! Please enter a number: ");
            }
        }
    }
}