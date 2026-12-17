# Invoicely

Invoicely is a backend application for managing clients and invoices, built with Java, Spring Boot and MySQL.

## Features
- Register and login with JWT, with passwords encrypted using BCrypt
- Add and manage clients
- Create invoices with multiple items
- Totals, tax and discount calculated automatically
- Invoice numbers generated automatically (INV-0001)
- Invoice status tracking: Draft, Sent, Paid, Overdue, Cancelled
- Only draft invoices can be edited or deleted
- Filter invoices by status, with pagination
- Each user sees only their own data
- Input validation and clear error messages
- Unit tests with JUnit and Mockito

## Tech stack
Java, Spring Boot, Spring Security, Spring Data JPA, MySQL, Maven, Swagger

## How to run
1. Install Java and MySQL.
2. Set these environment variables: `DB_USERNAME`, `DB_PASSWORD`, `JWT_SECRET`.
3. Run the application from your IDE.
4. Open `http://localhost:8080/swagger-ui/index.html` to try the APIs.

