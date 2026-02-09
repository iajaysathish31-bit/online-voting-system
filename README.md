# Online Voting System

A comprehensive Java-based online voting system using JDBC and MySQL for secure and efficient election management.

## Features

- **User Registration & Authentication**: Secure user registration with password hashing (SHA-256)
- **Election Management**: Create and manage multiple elections with time-based scheduling
- **Candidate Management**: Add and view candidates for different elections
- **Secure Voting**: One vote per user per election with transaction support
- **Real-time Results**: View election results with vote counts and percentages
- **User Profile Management**: View and manage user information

## Technologies Used

- **Java**: Core programming language
- **JDBC**: Database connectivity
- **MySQL**: Relational database management
- **SHA-256**: Password hashing for security

## Project Structure

```
online-voting-system/
├── src/
│   └── com/
│       └── votingsystem/
│           ├── VotingSystemApp.java          # Main application
│           ├── model/
│           │   ├── User.java                 # User model
│           │   ├── Candidate.java            # Candidate model
│           │   └── Election.java             # Election model
│           ├── dao/
│           │   ├── UserDAO.java              # User data access
│           │   ├── CandidateDAO.java         # Candidate data access
│           │   ├── ElectionDAO.java          # Election data access
│           │   └── VotingDAO.java            # Voting operations
│           └── util/
│               └── DatabaseConnection.java    # Database connection utility
└── database_schema.sql                        # Database schema
```

## Database Schema

The system uses the following tables:

1. **users** - Stores user information and voting status
2. **elections** - Stores election details and schedules
3. **candidates** - Stores candidate information linked to elections
4. **votes** - Records votes cast by users (with unique constraint)

## Prerequisites

1. **Java Development Kit (JDK)** - Version 8 or higher
2. **MySQL Server** - Version 5.7 or higher
3. **MySQL Connector/J** - JDBC driver for MySQL

## Setup Instructions

### 1. Install MySQL

Download and install MySQL from [https://dev.mysql.com/downloads/](https://dev.mysql.com/downloads/)

### 2. Create Database

Execute the SQL schema file to create the database and tables:

```bash
mysql -u root -p < database_schema.sql
```

Or manually execute in MySQL:

```sql
source /path/to/database_schema.sql
```

### 3. Download MySQL Connector/J

Download the MySQL JDBC driver from:
[https://dev.mysql.com/downloads/connector/j/](https://dev.mysql.com/downloads/connector/j/)

### 4. Configure Database Connection

Edit `DatabaseConnection.java` and update the following:

```java
private static final String URL = "jdbc:mysql://localhost:3306/online_voting_system";
private static final String USERNAME = "your_mysql_username";
private static final String PASSWORD = "your_mysql_password";
```

### 5. Compile the Project

Using command line:

```bash
# Create bin directory for compiled classes
mkdir bin

# Compile all Java files
javac -d bin -cp ".:mysql-connector-java-8.0.xx.jar" src/com/votingsystem/*.java src/com/votingsystem/model/*.java src/com/votingsystem/dao/*.java src/com/votingsystem/util/*.java
```

### 6. Run the Application

```bash
java -cp "bin:mysql-connector-java-8.0.xx.jar" com.votingsystem.VotingSystemApp
```

**Note**: Replace `mysql-connector-java-8.0.xx.jar` with your actual MySQL Connector JAR file name.

For Windows, use semicolon (;) instead of colon (:):
```bash
java -cp "bin;mysql-connector-java-8.0.xx.jar" com.votingsystem.VotingSystemApp
```

## Using an IDE (Eclipse/IntelliJ IDEA)

### Eclipse Setup

1. Create a new Java Project
2. Copy all `.java` files maintaining the package structure
3. Right-click project → Build Path → Add External Archives → Select MySQL Connector JAR
4. Run `VotingSystemApp.java`

### IntelliJ IDEA Setup

1. Create a new Java Project
2. Copy all `.java` files maintaining the package structure
3. File → Project Structure → Libraries → Add MySQL Connector JAR
4. Run `VotingSystemApp.java`

## Usage

### 1. Registration

- Choose option 2 from login menu
- Provide required details (username, password, full name, email, DOB, voter ID, phone)
- Password will be hashed before storing

### 2. Login

- Choose option 1 from login menu
- Enter username and password
- System authenticates against hashed password

### 3. View Active Elections

- Shows all active elections with details
- Displays election schedule and status

### 4. Cast Vote

- Select an election from available elections
- View candidates with their details
- Select a candidate to vote for
- Confirm your vote
- System ensures one vote per user per election

### 5. View Results

- Select an election to view results
- See total votes cast
- View candidate-wise vote counts and percentages

### 6. View Profile

- View your user information
- Check voting status

## Security Features

1. **Password Hashing**: All passwords are hashed using SHA-256
2. **Transaction Support**: Voting operations use database transactions
3. **Unique Constraint**: Database ensures one vote per user per election
4. **Input Validation**: Validates user inputs and election timing

## Sample Data

The database schema includes sample data:

- **Election**: General Election 2025
- **Candidates**: 4 sample candidates with different parties

## Database Queries

### Check Total Votes for an Election
```sql
SELECT COUNT(*) FROM votes WHERE election_id = 1;
```

### View Election Results
```sql
SELECT c.candidate_name, c.party_name, COUNT(v.vote_id) as vote_count
FROM candidates c
LEFT JOIN votes v ON c.candidate_id = v.candidate_id
WHERE c.election_id = 1
GROUP BY c.candidate_id
ORDER BY vote_count DESC;
```

### Check if User Has Voted
```sql
SELECT has_voted FROM users WHERE user_id = 1;
```

## Troubleshooting

### MySQL Connection Error

- Verify MySQL server is running
- Check database credentials in `DatabaseConnection.java`
- Ensure database `online_voting_system` exists
- Verify MySQL Connector JAR is in classpath

### ClassNotFoundException

- Ensure MySQL Connector JAR is added to classpath
- Verify JAR file version compatibility

### SQLException: Duplicate Entry

- User already voted in that election
- Username/email/voter_id already exists during registration

## Future Enhancements

- Web-based interface (JSP/Servlets or Spring Boot)
- Admin panel for election management
- Email notifications
- Multi-factor authentication
- Biometric verification
- Real-time result charts
- Export results to PDF/Excel
- Voter verification system
- Encrypted database storage

## Contributing

Feel free to fork this project and submit pull requests for improvements.

## License

This project is open-source and available for educational purposes.

## Contact

For questions or issues, please create an issue in the repository.

---

**Note**: This is a demonstration project. For production use, additional security measures should be implemented including SSL/TLS encryption, advanced authentication, audit logging, and compliance with election regulations.
