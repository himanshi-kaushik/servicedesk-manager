# ServiceDesk Manager

A Java Swing desktop application for managing internal service requests across IT, library, accommodation, and facilities support. It demonstrates object-oriented modelling, GUI development, background processing, persistent storage, and automated JUnit testing.

## Main Features

- Login with role-based access.
- Create IT, library, accommodation, and facilities requests.
- Display requests in a table.
- Search and filter by keyword, type, status, and priority.
- Update request status using controlled status transitions.
- Process requests in the background using `ExecutorService`.
- Save and load request data using CSV files.
- Run JUnit tests through Maven.

## Test Accounts

The login accounts are intentionally simple for demo purposes:

```text
student / student123
staff   / staff123
admin   / admin123
```

Student users can create and view requests. Staff users can also update and process requests. Admin users can update, process, and remove requests.

## How To Run In VS Code

Open this workspace file:

```text
ServiceDeskManager.code-workspace
```

Then run:

```text
src/main/java/servicedesk/Main.java
```

The application starts at the login screen.

## How To Run Tests

From the project folder, run:

```powershell
mvn test
```

Expected result:

```text
Tests run: 13, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

## Project Structure

```text
src/main/java/servicedesk/model
```

Contains the object model: `ServiceRequest`, request subclasses, request status, priority, and users.

```text
src/main/java/servicedesk/service
```

Contains business logic: authentication, request management, factory creation, observer updates, persistence, and background processing.

```text
src/main/java/servicedesk/gui
```

Contains Swing GUI classes: login screen, main screen, table model, and shared theme.

```text
src/test/java/servicedesk
```

Contains JUnit tests for the core model and service logic.

```text
sample_service_requests.csv
```

Sample CSV file for testing the Load feature.

## Architecture & Design Notes

For a detailed file-by-file and concept-by-concept walkthrough, including the design patterns used (Factory, Observer) and the reasoning behind key decisions, see [ARCHITECTURE.md](ARCHITECTURE.md).
