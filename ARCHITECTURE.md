# Architecture & Design Notes

This file explains the project's design and implementation in more detail than the README.

## 1. What The Application Does

The application manages internal service requests. A user logs in, creates a request, views requests in a table, searches or filters them, updates their status, processes them in the background, and saves or loads data from a CSV file.

The project demonstrates the following:

- Object-oriented modelling.
- GUI interaction.
- Design pattern implementation.
- Multithreaded/background processing.
- Persistent storage.
- JUnit testing.
- Design explanation and trade-offs.

## 2. Packages And Responsibilities

The code is divided into three main packages.

### `servicedesk.model`

This package contains the object model. These classes represent the data used by the system:

- `ServiceRequest`
- `ITRequest`
- `LibraryRequest`
- `AccommodationRequest`
- `FacilitiesRequest`
- `RequestPriority`
- `RequestStatus`
- `User`
- `UserRole`

### `servicedesk.service`

This package contains the business logic. These classes do the work behind the GUI:

- `AuthenticationService`
- `RequestManager`
- `RequestFactory`
- `RequestObserver`
- `RequestProcessor`
- `PersistenceManager`

### `servicedesk.gui`

This package contains the Swing interface:

- `LoginFrame`
- `MainFrame`
- `RequestTableModel`
- `GuiTheme`

This separation is important because the GUI does not directly store all data or perform all logic. It calls service classes, and service classes work with model objects.

## 3. Entry Point

`Main.java` starts the program:

```java
SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
```

Swing applications should create and update GUI components on the Event Dispatch Thread. `SwingUtilities.invokeLater` is used for that reason.

## 4. Login System

The login system is handled by `AuthenticationService.java`.

The test accounts are:

```text
student / student123
staff   / staff123
admin   / admin123
```

These are stored in a `HashMap<String, LoginRecord>`.

How matching works:

1. The user enters username and password in `LoginFrame`.
2. `LoginFrame` calls `authenticationService.login(username, password)`.
3. `AuthenticationService` trims the username and converts it to lower case.
4. It looks for that username in the `HashMap`.
5. It converts the entered password from `char[]` into a string.
6. It compares the entered password with the stored password.
7. If both match, it returns a `User` object with the correct role.
8. If either does not match, it throws an `IllegalArgumentException`.

Role behaviour:

- `STUDENT`: can create and view requests.
- `STAFF`: can create, view, update, and process requests.
- `ADMIN`: can create, view, update, process, and remove requests.

This is suitable for a demo project. A real system should not store plain-text passwords in code. It would use password hashing and a database.

## 5. Model Design

### `ServiceRequest`

`ServiceRequest` is an abstract class. It represents the shared idea of a service request.

It stores:

- request ID
- title
- description
- priority
- status
- created date
- last updated date

It provides:

- validation for non-empty text
- setters for title, description, and priority
- status update logic
- valid status transition checking
- summary output
- abstract methods that subclasses must implement

The important abstract methods are:

```java
public abstract String getRequestType();
public abstract String getAdditionalDetails();
public abstract String getDetailOne();
public abstract String getDetailTwo();
```

These methods force every subclass to provide its own type name and extra details.

### Why Abstract Class Instead Of Interface

An abstract class was chosen because all request types share fields and behaviour. An interface would only define required methods. It would not store shared fields such as title, description, priority, and status. It would also not avoid repeated validation logic.

This means the abstract class reduces duplication and keeps the subclasses smaller.

### Request Subclasses

The project includes four request types:

- `ITRequest`: device type and system name.
- `LibraryRequest`: book title and library card number.
- `AccommodationRequest`: room number and building name.
- `FacilitiesRequest`: location and facility type.

`FacilitiesRequest` was added as a fourth request type alongside the three core ones, to show the model scales cleanly to new request types.

## 6. Status And Priority

`RequestPriority` is an enum:

```text
LOW
MEDIUM
HIGH
```

`RequestStatus` is an enum:

```text
SUBMITTED
IN_PROGRESS
RESOLVED
CLOSED
CANCELLED
```

The normal request lifecycle is:

```text
SUBMITTED -> IN_PROGRESS -> RESOLVED -> CLOSED
```

Requests can also be cancelled from earlier stages.

Invalid transitions are rejected. For example, the system does not allow `SUBMITTED -> CLOSED` directly. This protects the request workflow.

## 7. RequestManager

`RequestManager` is the central service class for request data.

It stores requests in:

```java
ArrayList<ServiceRequest>
```

This is important because it demonstrates polymorphism. The list can contain `ITRequest`, `LibraryRequest`, `AccommodationRequest`, and `FacilitiesRequest`, but they are all treated as `ServiceRequest`.

`RequestManager` does the following:

- generates request IDs such as `REQ-1001`
- adds new requests
- rejects duplicate request IDs
- removes requests
- searches requests by keyword
- filters requests by status, priority, and type
- updates request status
- updates request details
- replaces all current requests after loading from CSV
- notifies observers when data changes

Important methods are marked `synchronized`. This helps reduce race-condition risk because the GUI and the background processor can access request data at the same time.

## 8. Design Patterns

### Factory Pattern

`RequestFactory.java` implements the Factory Pattern.

The GUI does not directly create every subclass. Instead, it sends the selected type to the factory:

```java
requestFactory.createRequest(...)
```

The factory checks the type and creates the correct subclass.

Why this is suitable:

- It keeps constructor logic out of `MainFrame`.
- It makes the GUI simpler.
- It makes adding a future request type easier.
- It is also reused by `PersistenceManager` when loading CSV data.

### Observer Pattern

`RequestObserver.java` and `RequestManager.java` implement the Observer Pattern.

`MainFrame` registers an observer:

```java
requestManager.addObserver(requests -> SwingUtilities.invokeLater(this::refreshTable));
```

When requests change, the manager calls `notifyObservers()`. The GUI then refreshes the table.

This gives real-time updates after:

- adding a request
- removing a request
- loading requests
- updating status
- background processing

### Alternative Pattern

Singleton was considered for `RequestManager`, but it was not chosen. Singleton would create global state, and global state can make testing harder. The current design passes dependencies through constructors, which is cleaner and easier to test.

## 9. GUI: How It Works

### Login Screen

`LoginFrame` contains:

- username text field
- password field
- Login button
- Exit button

When Login is clicked:

1. The screen reads the username and password.
2. It calls `AuthenticationService.login`.
3. If login fails, an error dialog appears.
4. If login succeeds, it opens `MainFrame`.
5. The password field is cleared.

The test account information is not shown on the GUI screen, because showing passwords on the interface would look unrealistic.

### Main Screen

`MainFrame` contains:

- top header showing the logged-in user
- Logout button
- Create Request form
- request table
- search box
- type/status/priority filters
- New Status combo box
- Update Status button
- Process Request button
- Remove button
- Save button
- Load button

### Create Request Flow

When Add Request is clicked:

1. The GUI reads request type, title, description, priority, and two detail fields.
2. It asks `RequestManager` to generate a request ID.
3. It passes the data to `RequestFactory`.
4. The factory creates the correct subclass.
5. `RequestManager.addRequest` stores it.
6. The observer refreshes the table.
7. The form is cleared.

### Type-Specific Detail Fields

The last two form labels change depending on request type:

- IT: Device Type, System Name
- Library: Book Title, Library Card
- Accommodation: Room Number, Building Name
- Facilities: Location, Facility Type

This makes the form reusable for different request subclasses.

### Search And Filters

The search box checks:

- request ID
- title
- description
- request type
- extra details

The filters narrow the table by:

- type
- status
- priority

The table updates after Apply or Reset.

### Status Update

When Update Status is clicked:

1. The GUI checks whether the logged-in user can update status.
2. It checks that a table row is selected.
3. It converts the selected visible row to the model row because the table may be sorted.
4. It calls `RequestManager.updateRequestStatus`.
5. `ServiceRequest` validates whether the transition is allowed.
6. The observer refreshes the table.

### Process Request

When Process Request is clicked:

1. The GUI checks that the user is staff or admin.
2. It checks that a request is selected.
3. It calls `RequestProcessor.processRequestAsync`.
4. The background thread moves the request from `SUBMITTED` to `IN_PROGRESS`, then to `RESOLVED`.
5. The GUI remains responsive.

### Save And Load

Save opens a `JFileChooser`, then calls `PersistenceManager.saveRequests`.

Load opens a `JFileChooser`, then calls `PersistenceManager.loadRequests`. Loaded requests replace the current request list.

### Remove

Only admin users can remove requests. The GUI confirms removal with a confirmation dialog before deleting the selected request.

## 10. GUI Testing

Manual GUI testing should include:

1. Login with `student/student123`.
2. Confirm the student can create and view requests.
3. Confirm the student cannot update, process, or remove requests.
4. Login with `staff/staff123`.
5. Confirm staff can update and process requests.
6. Login with `admin/admin123`.
7. Confirm admin can remove requests.
8. Create each request type.
9. Leave title or description empty and confirm an error appears.
10. Search by title or keyword.
11. Filter by type, status, and priority.
12. Process a request and watch the status change.
13. Save to CSV.
14. Load `sample_service_requests.csv`.
15. Try loading a broken CSV file to check error handling.

Automated GUI testing was not included because full Swing UI automation would require a specialist tool. The automated tests focus on the core logic behind the GUI.

## 11. Multithreading

`RequestProcessor` uses:

```java
ExecutorService
```

This creates a background worker. It means processing does not happen on the Swing Event Dispatch Thread.

The simulated processing sequence is:

```text
SUBMITTED -> IN_PROGRESS -> RESOLVED
```

The GUI remains usable while this happens.

Concurrency risk:

- The GUI can read/update requests.
- The processor can update requests.

Mitigation:

- Important `RequestManager` methods are `synchronized`.
- The GUI table update is sent back through `SwingUtilities.invokeLater`.

## 12. Persistent Storage

`PersistenceManager` saves and loads CSV files.

The CSV columns are:

```text
type,id,title,description,priority,status,detailOne,detailTwo
```

Why CSV was chosen:

- easy to read
- easy to test
- easy to edit manually
- can be opened in Excel
- suitable for flat request data

Invalid data handling:

- missing fields are rejected
- invalid priority/status values are rejected
- unknown request types are rejected
- unclosed quoted CSV values are rejected
- error messages include the bad line number

Limitations:

- no password security
- no multi-user support
- no relational data
- no efficient queries
- no database-level validation

## 13. JUnit Testing

The tests are in `src/test/java`.

They cover:

- empty title validation
- valid status transitions
- invalid status transitions
- add/search/filter/remove requests
- duplicate request ID rejection
- generated ID continuation after loading
- factory creation
- unknown request type failure
- CSV save/load
- corrupted CSV handling
- valid login
- invalid login

The Maven output is:

```text
Tests run: 13, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

## 14. Future Improvements

Future improvements could include:

- hashed passwords
- database storage
- user-specific request ownership
- staff assignment
- email notifications
- audit logs
- automated GUI testing
- a web-based interface

The current version is intentionally scoped to clearly demonstrate these concepts while remaining understandable.
