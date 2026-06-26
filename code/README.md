# Online Car Booking System — Java

A console-based Java application covering user registration, car browsing,
booking management, booking history, and simulated payment processing.

## Project Structure

```
CarBookingSystem/
├── src/
│   └── com/carbooking/
│       ├── Main.java                   ← Entry point
│       ├── model/
│       │   ├── User.java               ← User POJO
│       │   ├── Car.java                ← Car POJO
│       │   ├── Booking.java            ← Booking POJO + date math
│       │   └── Payment.java            ← Payment POJO + enums
│       ├── dao/
│       │   ├── DatabaseConnection.java ← SQLite JDBC singleton + schema init
│       │   ├── UserDAO.java            ← CRUD for users
│       │   ├── CarDAO.java             ← CRUD for cars
│       │   ├── BookingDAO.java         ← CRUD for bookings
│       │   └── PaymentDAO.java         ← CRUD for payments
│       ├── service/
│       │   ├── UserService.java        ← Registration & login logic
│       │   ├── CarService.java         ← Car browsing logic
│       │   ├── BookingService.java     ← Booking orchestration
│       │   └── PaymentService.java     ← Simulated payment gateway
│       └── ui/
│           └── ConsoleUI.java          ← Scanner-based console menu
└── lib/
    └── sqlite-jdbc-<version>.jar       ← Place SQLite driver here
```

## Features

| # | Feature | Description |
|---|---------|-------------|
| 1 | Register | Create account with validation (email format, minimum password length) |
| 2 | Login | Authenticate by email + password |
| 3 | Browse Cars | View all or filter by type (Sedan, SUV, Hatchback, Electric) |
| 4 | Book a Car | Select car + date range; auto-calculates GST and total |
| 5 | Booking History | Table view with spend and days-rented summary |
| 6 | Payment | Choose method (Card/UPI/Net Banking/Cash); simulated gateway returns TXN ID |
| 7 | Cancel Booking | Cancels active booking and returns car to fleet |

## Core Java Concepts Used

- **OOP** — POJO models, encapsulation, constructors, getters/setters
- **JDBC** — `DriverManager`, `PreparedStatement`, `ResultSet`, `Statement.RETURN_GENERATED_KEYS`
- **Collections** — `List<T>`, `ArrayList`, iteration
- **Enums** — `Booking.Status`, `Payment.Method`, `Payment.Status`
- **Exception handling** — `try-catch-finally`, custom `IllegalArgumentException`
- **Date arithmetic** — millisecond difference to compute rental days
- **Singleton pattern** — `DatabaseConnection`
- **Layered architecture** — Model → DAO → Service → UI

## Setup

### 1. Download SQLite JDBC driver
Download `sqlite-jdbc-<version>.jar` from https://github.com/xerial/sqlite-jdbc/releases
and place it in the `lib/` folder.

### 2. Compile

```bash
javac -cp "lib/sqlite-jdbc-<version>.jar" \
      -d out \
      src/com/carbooking/model/*.java \
      src/com/carbooking/dao/*.java \
      src/com/carbooking/service/*.java \
      src/com/carbooking/ui/*.java \
      src/com/carbooking/Main.java
```

### 3. Run

```bash
java -cp "out:lib/sqlite-jdbc-<version>.jar" com.carbooking.Main
```

> On Windows replace `:` with `;` in the classpath.

### Using MySQL instead of SQLite

Open `DatabaseConnection.java` and change:

```java
// SQLite (default)
private static final String DB_URL = "jdbc:sqlite:carbooking.db";

// MySQL
private static final String DB_URL  = "jdbc:mysql://localhost:3306/carbooking";
private static final String DB_USER = "root";
private static final String DB_PASS = "yourpassword";
```

Then update `DriverManager.getConnection(DB_URL)` to
`DriverManager.getConnection(DB_URL, DB_USER, DB_PASS)` and add the
MySQL Connector/J jar to `lib/`.

## Sample Run

```
╔══════════════════════════════════════════╗
║     ONLINE CAR BOOKING SYSTEM — Java     ║
╚══════════════════════════════════════════╝

─── Main Menu ───────────────────────
 1. Register
 2. Login
 3. Browse Cars
 4. Book a Car
 5. Booking History
 6. Payment
 7. Cancel Booking
 0. Exit
──────────────────────────────────────────
Choice: 1

══ Create Account ══
First name: Arjun
Last name:  Sharma
Email:      arjun@example.com
Phone:      9876543210
Password:   secret123
Driver licence: AP2024DL7890

✓ Account created (ID: 1). You can now log in.
```
