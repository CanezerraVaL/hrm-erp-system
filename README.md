# HRM ERP System

[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](https://opensource.org/licenses/MIT)
[![Java Version](https://img.shields.io/badge/Java-17-blue.svg)](https://www.oracle.com/java/technologies/javase/jdk17-archive-downloads.html)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2.4-brightgreen.svg)](https://spring.io/projects/spring-boot)

## 📌 Overview

**HRM ERP System** is a robust Enterprise Human Resource Management platform designed to streamline and automate organizational HR processes. Built with Java 17 and Spring Boot 3, it provides a comprehensive suite of tools for managing employees, attendance, payroll, leaves, and complex workflows.

## 🚀 Key Features

### 👥 Employee Management
- Complete lifecycle management from onboarding to exit.
- Digital document storage and employment history tracking.
- Role-based access control (RBAC).

### 🔐 Security & Authentication
- Secure authentication using **JWT (JSON Web Tokens)**.
- Refresh token support and session management.
- Granular permissions for different organizational roles.

### ⏰ Attendance & Shift Management
- Daily punch-in/out functionality.
- Flexible shift scheduling and assignment.
- Monthly attendance reporting.

### 🌴 Leave Management
- Real-time leave balance tracking.
- Automated leave application and multi-level approval workflows.
- Configurable leave types (Sick, Casual, Earned, etc.).

### 💰 Payroll & Salary Management
- Dynamic salary structure configuration.
- Automated monthly payroll processing using Quartz Scheduler.
- PDF Payslip generation and email distribution.
- Statutory tax settings and bank export capabilities.

### 🔄 Workflow Engine
- Customizable multi-step approval workflows for various requests (Leaves, Payroll, etc.).
- Audit logging of all approval actions.

### 📧 Notification System
- Integrated email service for automated alerts and notifications.
- HTML email templates powered by Thymeleaf.

### 📊 Reports & Auditing
- Comprehensive audit logging for sensitive operations.
- Data export functionality (PDF/Excel).

## 🛠 Tech Stack

- **Backend:** Java 17, Spring Boot 3.2.4
- **Database:** PostgreSQL (Production), H2 (Local/Testing)
- **Migration:** Flyway
- **Security:** Spring Security, JWT (jjwt)
- **Scheduling:** Quartz Scheduler
- **Documentation:** Springdoc OpenAPI (Swagger)
- **Utilities:** MapStruct, Lombok, OpenPDF, Apache POI, Thymeleaf

## 🏁 Getting Started

### Prerequisites
- **Java 17** or higher
- **Maven 3.6+**
- **PostgreSQL** (Optional if using H2)
- **Docker** (Optional for containerized deployment)

### Installation & Setup

1. **Clone the repository:**
   ```bash
   git clone https://github.com/your-repo/hrm-erp-system.git
   cd hrm-erp-system
   ```

2. **Configure the Database:**
   Update `src/main/resources/application-dev.properties` with your PostgreSQL credentials:
   ```properties
   spring.datasource.url=jdbc:postgresql://localhost:5432/hrm_erp
   spring.datasource.username=your_username
   spring.datasource.password=your_password
   ```

3. **Set Environment Variables:**
   Create a `.env` file or set the following variable:
   ```bash
   JWT_SECRET_KEY=your_very_long_secret_key_at_least_32_chars
   ```

4. **Run the Application:**
   ```bash
   mvn spring-boot:run
   ```

### 🐳 Running with Docker
You can also use the provided `docker-compose.yml` to spin up the database and application:
```bash
docker-compose up -d
```

## 📖 API Documentation

Once the application is running, you can access the interactive API documentation (Swagger) at:
`http://localhost:8080/swagger-ui/index.html`

## 📜 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.
