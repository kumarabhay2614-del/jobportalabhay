# Job Portal & Placement Management System

A Java-based desktop application designed to simplify campus recruitment and placement activities by connecting students, recruiters, and placement processes through a centralized platform.

## Project Overview

The **Job Portal & Placement Management System** is developed using Java Swing, JDBC, and MySQL. It provides separate dashboards for students and recruiters, allowing students to explore job opportunities and track their applications, while recruiters can manage job postings, shortlist candidates, schedule interviews, and manage placement records.

The main objective of this project is to digitize the college placement process and make recruitment management easier, faster, and more organized.

## Key Features

### 1. User Authentication
- Student and recruiter registration.
- Secure login system.
- Password hashing using BCrypt.
- Role-based dashboard navigation.

### 2. Student Module
- View and manage student profile.
- View available job opportunities.
- Apply for jobs.
- Track application status.
- View scheduled interviews.
- View final placement details.

### 3. Recruiter Module
- Create and manage company profiles.
- Post new job opportunities.
- View posted jobs.
- Update job information.
- Close job postings.
- View student applications.
- Shortlist or reject candidates.
- Schedule student interviews.
- Update interview results.
- Manage placement records.

### 4. Interview Management
- Schedule student interviews.
- Select interview date and time.
- Choose online or offline interview mode.
- Add online meeting links.
- Update interview results.
- Allow students to view interview details.

### 5. Placement Management
- View selected candidates.
- Record offered salary.
- Set joining dates.
- Update placement records.
- Allow students to view their placement information.

## Technologies Used

| Technology | Purpose |
|---|---|
| Java 22 | Core programming language |
| Java Swing | Desktop user interface |
| JDBC | Database connectivity |
| MySQL | Database management |
| BCrypt | Password hashing |
| Maven | Dependency management |
| IntelliJ IDEA | Development environment |
| Git & GitHub | Version control and hosting |

## Project Architecture

The project follows a layered architecture to separate user interface, business operations, database access, and configuration.

```text
JobPortal/
│
├── src/
│   └── main/
│       └── java/
│           └── com/
│               └── jobportal/
│                   ├── config/
│                   ├── dao/
│                   ├── main/
│                   ├── model/
│                   ├── service/
│                   ├── ui/
│                   └── util/
│
├── pom.xml
├── README.md
└── .gitignore
```

### Package Description

- **config:** Database connection configuration.
- **dao:** Database operations using JDBC.
- **main:** Application entry point.
- **model:** Data model classes.
- **service:** Authentication and business logic.
- **ui:** Java Swing screens and dashboards.
- **util:** Utility classes, including password handling.

## Database

The application uses MySQL as its relational database.

Main database tables include:

1. `users`
2. `students`
3. `companies`
4. `jobs`
5. `applications`
6. `interviews`
7. `placements`
8. `student_skills`
9. `job_required_skills`

### Database Relationships

- One user can have a student or recruiter profile.
- A company can post multiple jobs.
- Students can apply for available jobs.
- Applications are linked to interviews.
- Selected applications can have placement records.

## Installation and Setup

### Step 1: Clone the Repository

```bash
git clone https://github.com/YOUR-USERNAME/Job-Portal-Placement-Management-System.git
```

### Step 2: Open the Project

1. Open IntelliJ IDEA.
2. Select Open Project.
3. Choose the cloned project folder.
4. Allow Maven to download dependencies.

### Step 3: Install Requirements

Make sure you have:

- JDK 22 or compatible Java version.
- MySQL Server.
- MySQL Workbench (recommended).
- IntelliJ IDEA.
- Maven.

### Step 4: Create the Database

Open MySQL Workbench and execute:

```sql
CREATE DATABASE job_portal_db;

USE job_portal_db;
```

Create the required tables using the SQL database script included in the repository.

### Step 5: Configure Database Connection

Open your database connection configuration file:

`DBConnection.java`

Update the database URL, username, and password according to your MySQL setup.

Example:

```java
String url = "jdbc:mysql://localhost:3306/job_portal_db";
String username = "root";
String password = "YOUR_MYSQL_PASSWORD";
```

**Important:** Do not upload your actual database password to GitHub. Use local configuration or environment variables for credentials.

### Step 6: Run the Application

Open:

`Main.java`

Run the main method.

The login window will open, and users can register or log in using their respective roles.

## Application Workflow

```text
                 Job Portal System
                         |
                  User Registration
                         |
                    User Login
                         |
              -----------------------
              |                     |
        Student Dashboard     Recruiter Dashboard
              |                     |
         View Jobs              Company Profile
              |                     |
        Apply for Jobs          Post Jobs
              |                     |
       Track Applications      Manage Applications
              |                     |
       View Interviews         Schedule Interviews
              |                     |
       View Placements         Manage Placements
```

## Future Enhancements

The following features can be added in future versions:

- Web-based application using React and Spring Boot.
- AI-powered resume screening.
- Resume upload and management.
- Email notifications for application updates.
- Advanced job search and filtering.
- Analytics dashboard for placement statistics.
- Online aptitude and technical assessments.
- Integration with external company recruitment platforms.

## Project Objectives

- Digitize the campus placement process.
- Reduce manual recruitment work.
- Improve communication between students and recruiters.
- Maintain organized student application records.
- Simplify interview and placement management.
- Provide a centralized recruitment management system.

## Author

**Abhay Kumar**

B.Tech – Computer Science and Engineering

Chandigarh College of Engineering Jhanjeri

## License

This project is developed for educational and academic purposes.

---

⭐ If you find this project useful, consider giving the repository a star on GitHub.

**Developed with Java, Swing, JDBC and MySQL.**
