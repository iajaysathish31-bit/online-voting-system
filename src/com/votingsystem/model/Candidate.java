package com.votingsystem.model;

/**
 * Model class representing a Candidate
 */
public class Candidate {
    private int candidateId;
    private int electionId;
    private String candidateName;
    private String partyName;
    private String symbol;
    private String description;
    private String photoUrl;
    
    // Constructors
    public Candidate() {}
    
    public Candidate(int electionId, String candidateName, String partyName, 
                     String symbol, String description) {
        this.electionId = electionId;
        this.candidateName = candidateName;
        this.partyName = partyName;
        this.symbol = symbol;
        this.description = description;
    }
    
    // Getters and Setters
    public int getCandidateId() {
        return candidateId;
    }
    
    public void setCandidateId(int candidateId) {
        this.candidateId = candidateId;
    }
    
    public int getElectionId() {
        return electionId;
    }
    
    public void setElectionId(int electionId) {
        this.electionId = electionId;
    }
    
    public String getCandidateName() {
        return candidateName;
    }
    
    public void setCandidateName(String candidateName) {
        this.candidateName = candidateName;
    }
    
    public String getPartyName() {
        return partyName;
    }
    
    public void setPartyName(String partyName) {
        this.partyName = partyName;
    }
    
    public String getSymbol() {
        return symbol;
    }
    
    public void setSymbol(String symbol) {
        this.symbol = symbol;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public String getPhotoUrl() {
        return photoUrl;
    }
    
    public void setPhotoUrl(String photoUrl) {
        this.photoUrl = photoUrl;
    }
    
    @Override
    public String toString() {
        return "Candidate{" +
                "candidateId=" + candidateId +
                ", candidateName='" + candidateName + '\'' +
                ", partyName='" + partyName + '\'' +
                ", symbol='" + symbol + '\'' +
                '}';
    }
}