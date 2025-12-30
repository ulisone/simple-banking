# Simple Banking System

This is a practice project for a financial SI (System Integration) portfolio, built with Java and the Spring Boot framework. It simulates a simple banking system with core functionalities like user management, account handling, transactions, and batch processing.

## Features

- **User Management**
  - User registration (`/api/auth/register`)
  - User login with JWT authentication (`/api/auth/login`)

- **Account Management**
  - Create a new bank account (`POST /api/accounts`)
  - Get a list of all accounts for the authenticated user (`GET /api/accounts`)
  - Get details of a specific account (`GET /api/accounts/{accountNumber}`)

- **Transaction Management**
  - Deposit funds into an account (`POST /api/transactions/{accountNumber}/deposit`)
  - Withdraw funds from an account (`POST /api/transactions/{accountNumber}/withdrawal`)
  - Transfer funds between two accounts (`POST /api/transactions/transfer`)
  - Get transaction history for an account with date filtering (`GET /api/transactions/{accountNumber}`)

- **Batch Processing**
  - A daily batch job, scheduled to run at 2:00 AM, calculates and applies interest to all accounts.

## Technology Stack

- **Backend**: Java 17, Spring Boot 3.2.5
- **Database**: Oracle Database (via Docker)
- **Data Access**: Spring Data JPA, Hibernate
- **Security**: Spring Security, JWT (JSON Web Tokens)
- **Batch**: Spring Batch
- **API Documentation**: SpringDoc OpenAPI (Swagger UI)
- **Build Tool**: Gradle

## How to Run

### 1. Prerequisites
- Java 17 or higher
- Docker and Docker Compose

### 2. Start the Database
The project is configured to connect to an Oracle database running in a Docker container.

Navigate to the project's root directory (`simple-banking`) and run the following command to start the database in the background:
```bash
docker-compose up -d
```
The database will be available on `localhost:1521`.

### 3. Build and Run the Application
The project does not include the Gradle wrapper. You will need to have Gradle installed on your system to build and run it.

**Generate the Gradle Wrapper (one-time setup):**
If you don't have the wrapper files (`gradlew`), you can generate them with this command:
```bash
gradle wrapper
```

**Build the project:**
```bash
./gradlew build
```

**Run the application:**
```bash
./gradlew bootRun
```
Alternatively, you can run the application from your IDE by running the `SimpleBankingApplication` class.

The application will start on `localhost:8080`.

## How to Use the API

Once the application is running, you can explore and interact with the API using Swagger UI.

Open your web browser and navigate to:
[http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)

The API is secured with JWT. To access protected endpoints:
1. Use the `/api/auth/register` endpoint to create a new user.
2. Use the `/api/auth/login` endpoint with your new user's credentials to get a JWT token.
3. Click the "Authorize" button on the Swagger UI and enter your token in the format `Bearer <your_token>`.
4. You can now access all the protected endpoints.
