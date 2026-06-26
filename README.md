# Critter Chronologer

Critter Chronologer is a Spring Boot REST API for a small animal-care business.
It supports customers, pets, employees, employee availability, and schedules that assign employees to activities for one or more pets.

## Requirements

- macOS, Linux, or Windows
- Java 17 or newer
- No global Maven installation is required. This project includes Maven Wrapper (`./mvnw`).

The project can run in two modes:

- `h2`: local in-memory database, easiest for development and testing.
- default: MySQL database, intended for the external database requirement.

## Quick Start on Mac

Use the H2 profile if MySQL is not installed:

```bash
cd ~/Documents/Projects/CritterChronologer
./mvnw spring-boot:run -Dspring-boot.run.profiles=h2
```

The API will be available at:

```text
http://localhost:8080
```

If port `8080` is already in use, either stop the existing process or run this app on another port:

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=h2 -Dspring-boot.run.arguments=--server.port=8081
```

Then use:

```text
http://localhost:8081
```

To find what is using port `8080` on macOS:

```bash
lsof -i :8080
```

To stop a process by PID:

```bash
kill <PID>
```

## H2 Database

The H2 profile uses an in-memory database. Data is created while the app runs and is lost when the app stops.

H2 console:

```text
http://localhost:8080/h2-console
```

H2 console settings:

```text
JDBC URL: jdbc:h2:mem:critter
User: sa
Password:
```

The H2 profile is configured in:

```text
src/main/resources/application-h2.properties
```

Unit tests also use H2, configured in:

```text
src/test/resources/application.properties
```

## MySQL Mode

The default application profile uses MySQL:

```text
src/main/resources/application.properties
```

Current default connection:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/critter?createDatabaseIfNotExist=true&serverTimezone=UTC
spring.datasource.username=critter
spring.datasource.password=critter
```

If MySQL is not installed or not running, starting the app without the `h2` profile will fail with a JDBC connection error. Use the H2 command above for local testing without MySQL.

To run with MySQL, install/start MySQL and create matching credentials, or update `application.properties` to match your local MySQL user.

## Run Tests

```bash
cd ~/Documents/Projects/CritterChronologer
./mvnw test
```

The functional test suite covers the required rubric workflows:

- Create a customer
- Create an employee
- Add pets to a customer
- Find pets by owner
- Find owner by pet
- Change employee availability
- Find employees by skills and date
- Schedule pets for service with employees
- Find schedules by employee, pet, and customer

## Postman

A Postman collection is included at:

```text
src/main/resources/Udacity.postman_collection.json
```

Import it into Postman and use:

```text
baseUrl = http://localhost:8080
```

Start the app with H2 before running the collection:

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=h2
```

## Main Endpoints

Customers:

```text
POST /user/customer
GET  /user/customer
GET  /user/customer/pet/{petId}
```

Employees:

```text
POST /user/employee
GET  /user/employee/{employeeId}
PUT  /user/employee/{employeeId}
POST /user/employee/availability
GET  /user/employee/availability
```

Pets:

```text
POST /pet
GET  /pet
GET  /pet/{petId}
GET  /pet/owner/{ownerId}
```

Schedules:

```text
POST /schedule
GET  /schedule
GET  /schedule/employee/{employeeId}
GET  /schedule/pet/{petId}
GET  /schedule/customer/{customerId}
```

## Example Requests

Create a customer:

```bash
curl -X POST http://localhost:8080/user/customer \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Ada",
    "phoneNumber": "555-0100",
    "notes": "Prefers morning appointments"
  }'
```

Create a pet for customer `1`:

```bash
curl -X POST http://localhost:8080/pet \
  -H "Content-Type: application/json" \
  -d '{
    "type": "CAT",
    "name": "Pixel",
    "ownerId": 1,
    "birthDate": "2022-05-01",
    "notes": "Friendly"
  }'
```

Create an employee:

```bash
curl -X POST http://localhost:8080/user/employee \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Riley",
    "skills": ["FEEDING", "WALKING"]
  }'
```

Set employee availability:

```bash
curl -X PUT http://localhost:8080/user/employee/1 \
  -H "Content-Type: application/json" \
  -d '["MONDAY", "WEDNESDAY"]'
```

Find available employees:

```bash
curl -X POST http://localhost:8080/user/employee/availability \
  -H "Content-Type: application/json" \
  -d '{
    "skills": ["FEEDING"],
    "date": "2026-07-13"
  }'
```

Create a schedule:

```bash
curl -X POST http://localhost:8080/schedule \
  -H "Content-Type: application/json" \
  -d '{
    "employeeIds": [1],
    "petIds": [1],
    "date": "2026-07-13",
    "activities": ["FEEDING"]
  }'
```

## Project Structure

```text
src/main/java/com/udacity/jdnd/course3/critter
├── common
├── pet
├── schedule
└── user
```

Layering:

- Controllers expose REST endpoints and map DTOs.
- Services contain domain workflow logic and transaction boundaries.
- Repositories isolate database access.
- Entities represent persisted data.

## Submission Notes

Before submitting, run:

```bash
./mvnw test
```

Expected result:

```text
BUILD SUCCESS
Tests run: 9, Failures: 0, Errors: 0, Skipped: 0
```
