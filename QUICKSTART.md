# Quick Start Guide - Online Voting System

## Prerequisites Check

Before starting, ensure you have:
- [ ] Java JDK 8 or higher installed
- [ ] MySQL Server installed and running
- [ ] MySQL Connector/J JAR file downloaded

## Step-by-Step Setup (5 Minutes)

### Step 1: Install MySQL (if not already installed)

**Windows:**
1. Download MySQL Installer from https://dev.mysql.com/downloads/installer/
2. Run installer and follow the wizard
3. Set root password during installation

**Linux (Ubuntu/Debian):**
```bash
sudo apt update
sudo apt install mysql-server
sudo mysql_secure_installation
```

**macOS:**
```bash
brew install mysql
brew services start mysql
```

### Step 2: Download MySQL Connector

1. Visit: https://dev.mysql.com/downloads/connector/j/
2. Download the Platform Independent ZIP archive
3. Extract and locate `mysql-connector-java-8.x.xx.jar`
4. Place it in your project root directory

### Step 3: Create Database

Open MySQL command line:

```bash
mysql -u root -p
```

Execute the schema file:

```sql
source /path/to/database_schema.sql
```

Or copy-paste the contents of `database_schema.sql` into MySQL.

### Step 4: Configure Database Connection

Edit `DatabaseConnection.java` (lines 11-13):

```java
private static final String URL = "jdbc:mysql://localhost:3306/online_voting_system";
private static final String USERNAME = "root";  // Your MySQL username
private static final String PASSWORD = "your_password";  // Your MySQL password
```

### Step 5: Create Project Structure

Organize your files in this structure:

```
online-voting-system/
├── src/
│   └── com/
│       └── votingsystem/
│           ├── VotingSystemApp.java
│           ├── model/
│           │   ├── User.java
│           │   ├── Candidate.java
│           │   └── Election.java
│           ├── dao/
│           │   ├── UserDAO.java
│           │   ├── CandidateDAO.java
│           │   ├── ElectionDAO.java
│           │   └── VotingDAO.java
│           ├── util/
│           │   └── DatabaseConnection.java
│           └── test/
│               └── VotingSystemTest.java
├── mysql-connector-java-8.x.xx.jar
├── database_schema.sql
├── README.md
├── run.sh (for Linux/Mac)
└── run.bat (for Windows)
```

### Step 6: Run the Application

**Option A: Using Run Script (Recommended)**

Make script executable (Linux/Mac only):
```bash
chmod +x run.sh
./run.sh
```

Windows:
```bash
run.bat
```

**Option B: Manual Compilation and Execution**

Linux/Mac:
```bash
# Create bin directory
mkdir bin

# Compile
javac -d bin -cp ".:mysql-connector-java-8.x.xx.jar" \
    src/com/votingsystem/*.java \
    src/com/votingsystem/model/*.java \
    src/com/votingsystem/dao/*.java \
    src/com/votingsystem/util/*.java

# Run
java -cp "bin:mysql-connector-java-8.x.xx.jar" com.votingsystem.VotingSystemApp
```

Windows:
```bash
mkdir bin
javac -d bin -cp ".;mysql-connector-java-8.x.xx.jar" src/com/votingsystem/*.java src/com/votingsystem/model/*.java src/com/votingsystem/dao/*.java src/com/votingsystem/util/*.java
java -cp "bin;mysql-connector-java-8.x.xx.jar" com.votingsystem.VotingSystemApp
```

## First Time Usage

### 1. Register a New User

```
Choose option: 2
Username: john_doe
Password: SecurePass123
Full Name: John Doe
Email: john@example.com
Date of Birth: 1995-05-15
Voter ID: VOTER12345
Phone Number: 1234567890
```

### 2. Login

```
Choose option: 1
Username: john_doe
Password: SecurePass123
```

### 3. View Active Elections

```
Choose option: 1
```

You'll see the sample "General Election 2025" with 4 candidates.

### 4. Cast Your Vote

```
Choose option: 2
Enter Election ID: 1
Enter Candidate ID: 1 (or 2, 3, 4)
Confirm: yes
```

### 5. View Results

```
Choose option: 3
Enter Election ID: 1
```

## Testing the System

Run the test suite:

```bash
java -cp "bin:mysql-connector-java-8.x.xx.jar" com.votingsystem.test.VotingSystemTest
```

## Common Issues and Solutions

### Issue 1: ClassNotFoundException: com.mysql.cj.jdbc.Driver

**Solution:** MySQL Connector JAR is not in classpath
- Verify the JAR file is in the project root
- Check the JAR filename matches in your compile/run command

### Issue 2: Access denied for user 'root'@'localhost'

**Solution:** Incorrect MySQL password
- Update password in `DatabaseConnection.java`
- Ensure MySQL user has proper permissions

### Issue 3: Unknown database 'online_voting_system'

**Solution:** Database not created
- Run the `database_schema.sql` file in MySQL
- Verify database creation: `SHOW DATABASES;`

### Issue 4: Communications link failure

**Solution:** MySQL server not running
- Start MySQL service
- Windows: `net start mysql`
- Linux: `sudo service mysql start`
- Mac: `brew services start mysql`

### Issue 5: Table doesn't exist

**Solution:** Schema not properly imported
- Drop and recreate database
- Re-run the schema file

## Default Sample Data

The system comes with:
- **1 Election:** General Election 2025
- **4 Candidates:**
  1. John Anderson - Progressive Party
  2. Sarah Williams - Democratic Alliance
  3. Michael Chen - United Front
  4. Emily Rodriguez - Green Coalition

## Next Steps

1. Create additional users to test voting
2. View real-time results after multiple votes
3. Explore the code to understand JDBC operations
4. Modify the system to add features
5. Consider adding a web interface using JSP/Servlets

## Security Notes

- Passwords are hashed using SHA-256
- One vote per user per election (enforced by database)
- Transaction support ensures data integrity
- For production, implement additional security measures

## Need Help?

- Check the full README.md for detailed documentation
- Review the code comments for understanding
- Test using VotingSystemTest.java
- Check MySQL logs for database errors

## Video Tutorial (Suggested Flow)

1. Show MySQL database and tables
2. Compile and run the application
3. Register a new user
4. Login and view elections
5. Cast a vote
6. View results
7. Attempt to vote again (show prevention)
8. Demonstrate multiple users voting

Happy Voting! 🗳️
