# Smart IT Helpdesk & Ticket Management System

A web application for reporting workplace IT issues and tracking them from submission through resolution. Employees can raise tickets and follow their progress. Administrators can search, prioritize, assign and resolve tickets from a separate dashboard.

## Features

- **Employee** — Register, sign in, create a ticket, view your tickets and reopen a resolved ticket.
- **Admin** — View all tickets, search by keyword, filter by status, change priority, assign a ticket to an admin, start work and resolve it.
- **Authentication** — Spring Security form login for browser users and HTTP Basic for the API, with role checks, CSRF protection and Argon2 password hashing.
- **Persistence** — MySQL stores users and tickets. Ticket records reference the employee who raised them and, when assigned, the admin responsible for them.

The supported workflow is **Open → In Progress → Resolved → Reopened**. Work on a reopened ticket can move back to **In Progress**.

## Tech stack

Java 17 · Spring Boot · Spring MVC · Spring Security · Spring Data JPA · Thymeleaf · JavaScript · MySQL · Maven

The project began as a JSP and Jakarta Servlet application, then migrated to Spring Boot.

## Run locally

### 1. Set up MySQL

On a fresh local MySQL instance, run the following as a database administrator:

```sql
CREATE DATABASE IF NOT EXISTS smart_it_helpdesk CHARACTER SET utf8mb4;
USE smart_it_helpdesk;

CREATE TABLE IF NOT EXISTS users (
    user_id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL DEFAULT 'EMPLOYEE'
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS tickets (
    ticket_id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    raised_by INT NOT NULL,
    assigned_to INT NULL,
    subject VARCHAR(200) NOT NULL,
    description TEXT NOT NULL,
    category ENUM('hardware', 'network', 'software', 'accountAccess') NOT NULL,
    priority ENUM('low', 'medium', 'high') NOT NULL,
    status ENUM('Open', 'In Progress', 'Resolved', 'Reopened') NOT NULL DEFAULT 'Open',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (raised_by) REFERENCES users(user_id),
    FOREIGN KEY (assigned_to) REFERENCES users(user_id)
) ENGINE=InnoDB;
```

Create a local MySQL user named `helpdesk_app` with a password of your choice. Grant it the privileges used by the app:

```sql
GRANT SELECT, INSERT ON smart_it_helpdesk.users TO 'helpdesk_app'@'localhost';
GRANT SELECT, INSERT, UPDATE ON smart_it_helpdesk.tickets TO 'helpdesk_app'@'localhost';
```

### 2. Build the JAR

From the directory containing `pom.xml`, use Maven:

```text
mvn clean package
```

In Eclipse with embedded Maven, run **Run As → Maven build…** and use `clean package` as the goal. The executable JAR is `target/helpdesk-boot-1.0.0-SNAPSHOT.jar`.

### 3. Start the app

From the project directory, run these commands in Windows PowerShell. Enter the MySQL application user's password when prompted.

```powershell
$env:SPRING_DATASOURCE_URL = 'jdbc:mysql://localhost:3306/smart_it_helpdesk'
$env:SPRING_DATASOURCE_USERNAME = 'helpdesk_app'
$env:SPRING_DATASOURCE_PASSWORD = [System.Net.NetworkCredential]::new('helpdesk_app', (Read-Host 'MySQL password' -AsSecureString)).Password
java -jar "target\helpdesk-boot-1.0.0-SNAPSHOT.jar" --server.address=127.0.0.1 --server.port=8082 --server.servlet.session.cookie.name=HELPDESKBOOTSESSION
```

- [Register a local account](http://127.0.0.1:8082/register)
- [Sign in](http://127.0.0.1:8082/login)
- [Check application health](http://127.0.0.1:8082/health)

To make a local demo admin, register a separate account, then run the following as a database administrator. Use the exact email you registered.

```sql
USE smart_it_helpdesk;
UPDATE users SET role = 'ADMIN' WHERE email = 'demo-admin@example.com';
```

Sign out and back in after changing the role.

## Verified workflow

The runnable JAR was tested locally with MySQL. An employee created an **Open** ticket, an admin changed its priority and assignee, then moved it to **In Progress** and **Resolved**. The employee reopened the same ticket and confirmed **Reopened** after a page refresh.

## Source layout

| Location | Contents |
| --- | --- |
| `src/main/java/com/smartithelpdesk/boot` | Application entry point, controllers, entities, repositories and security configuration |
| `src/main/resources/templates` | Thymeleaf dashboards and registration view |
| `src/main/resources/static` | Browser JavaScript |
| `pom.xml` | Maven dependencies and Spring Boot packaging |


## Screenshots

![Employee dashboard](docs/screenshots/employee-dashboard.png)
![Admin dashboard](docs/screenshots/admin-dashboard.png)