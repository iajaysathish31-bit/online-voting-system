-- Online Voting System Database Schema

CREATE DATABASE IF NOT EXISTS online_voting_system;
USE online_voting_system;

-- Table for storing user information
CREATE TABLE IF NOT EXISTS users (
    user_id INT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    date_of_birth DATE NOT NULL,
    voter_id VARCHAR(20) UNIQUE NOT NULL,
    phone_number VARCHAR(15),
    has_voted BOOLEAN DEFAULT FALSE,
    registration_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Table for storing election information
CREATE TABLE IF NOT EXISTS elections (
    election_id INT PRIMARY KEY AUTO_INCREMENT,
    election_name VARCHAR(100) NOT NULL,
    description TEXT,
    start_date DATETIME NOT NULL,
    end_date DATETIME NOT NULL,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Table for storing candidate information
CREATE TABLE IF NOT EXISTS candidates (
    candidate_id INT PRIMARY KEY AUTO_INCREMENT,
    election_id INT NOT NULL,
    candidate_name VARCHAR(100) NOT NULL,
    party_name VARCHAR(100),
    symbol VARCHAR(50),
    description TEXT,
    photo_url VARCHAR(255),
    FOREIGN KEY (election_id) REFERENCES elections(election_id) ON DELETE CASCADE
);

-- Table for storing votes
CREATE TABLE IF NOT EXISTS votes (
    vote_id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT NOT NULL,
    election_id INT NOT NULL,
    candidate_id INT NOT NULL,
    vote_timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
    FOREIGN KEY (election_id) REFERENCES elections(election_id) ON DELETE CASCADE,
    FOREIGN KEY (candidate_id) REFERENCES candidates(candidate_id) ON DELETE CASCADE,
    UNIQUE KEY unique_vote (user_id, election_id)
);

-- Insert sample election
INSERT INTO elections (election_name, description, start_date, end_date, is_active) 
VALUES ('General Election 2025', 'National General Election for selecting representatives', 
        '2025-03-01 08:00:00', '2025-03-01 18:00:00', TRUE);

-- Insert sample candidates
INSERT INTO candidates (election_id, candidate_name, party_name, symbol, description) VALUES
(1, 'John Anderson', 'Progressive Party', 'Tree', 'Experienced leader focused on education and healthcare'),
(1, 'Sarah Williams', 'Democratic Alliance', 'Sun', 'Advocate for economic reform and job creation'),
(1, 'Michael Chen', 'United Front', 'Star', 'Champion of technology and innovation'),
(1, 'Emily Rodriguez', 'Green Coalition', 'Leaf', 'Environmental activist and sustainability expert');

-- Create indexes for better performance
CREATE INDEX idx_votes_user ON votes(user_id);
CREATE INDEX idx_votes_election ON votes(election_id);
CREATE INDEX idx_votes_candidate ON votes(candidate_id);
CREATE INDEX idx_candidates_election ON candidates(election_id);