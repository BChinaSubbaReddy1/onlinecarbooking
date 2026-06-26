package com.carbooking.ui;

import com.carbooking.model.*;
import com.carbooking.service.*;

import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * ConsoleUI - text-based interface that drives all application features.
 * Demonstrates Scanner input, loops, switch-case, and exception handling.
 */
public class ConsoleUI {

    private final Scanner         scanner = new Scanner(System.in);
    private final SimpleDateFormat sdf    = new SimpleDateFormat("yyyy-MM-dd");

    private UserService    userService;
    private CarService     carService;
    private BookingService bookingService;
    private PaymentService paymentService;

    private User currentUser = null;

    public ConsoleUI() {
        try {
            userService    = new UserService();
            carService     = new CarService();
            bookingService = new BookingService();
            paymentService = new PaymentService();
        } catch (SQLException e) {
            System.err.println("Database initialisation failed: " + e.getMessage());
            System.exit(1);
        }
    }

    // ─────────────────────────────────────────────
    // Entry point
    // ─────────────────────────────────────────────

    public void start() {
        printBanner();
        boolean running = true;
        while (running) {
            printMainMenu();
            int choice = readInt("Choice: ");
            switch (choice) {
                case 1 -> handleRegister();
                case 2 -> handleLogin();
                case 3 -> handleBrowseCars();
                case 4 -> handleBookCar();
                case 5 -> handleBookingHistory();
                case 6 -> handlePayment();
                case 7 -> handleCancelBooking();
                case 0 -> { System.out.println("\nThank you for using CarBook. Goodbye!"); running = false; }
                default -> System.out.println("Invalid option. Try again.");
            }
        }
    }

    // ─────────────────────────────────────────────
    // 1. Register
    // ─────────────────────────────────────────────

    private void handleRegister() {
        printHeader("Create Account");
        String firstName = readString("First name: ");
        String lastName  = readString("Last name:  ");
        String email     = readString("Email:      ");
        String phone     = readString("Phone:      ");
        String password  = readString("Password:   ");
        String licence   = readString("Driver licence: ");

        try {
            int id = userService.register(firstName, lastName, email, phone, password, licence);
            System.out.println("\n✓ Account created (ID: " + id + "). You can now log in.");
        } catch (IllegalArgumentException e) {
            System.out.println("\n✗ " + e.getMessage());
        } catch (SQLException e) {
            System.out.println("\n✗ Database error: " + e.getMessage());
        }
    }

    // ─────────────────────────────────────────────
    // 2. Login
    // ─────────────────────────────────────────────

    private void handleLogin() {
        printHeader("Login");
        String email    = readString("Email:    ");
        String password = readString("Password: ");

        try {
            User user = userService.login(email, password);
            if (user != null) {
                currentUser = user;
                System.out.println("\n✓ Welcome back, " + user.getFullName() + "!");
            } else {
                System.out.println("\n✗ Invalid email or password.");
            }
        } catch (SQLException e) {
            System.out.println("\n✗ Database error: " + e.getMessage());
        }
    }

    // ─────────────────────────────────────────────
    // 3. Browse Cars
    // ─────────────────────────────────────────────

    private void handleBrowseCars() {
        printHeader("Available Cars");
        System.out.println("Filter: [1] All  [2] Sedan  [3] SUV  [4] Hatchback  [5] Electric");
        int f = readInt("Filter: ");

        try {
            List<Car> cars;
            if      (f == 2) cars = carService.getCarsByType("Sedan");
            else if (f == 3) cars = carService.getCarsByType("SUV");
            else if (f == 4) cars = carService.getCarsByType("Hatchback");
            else if (f == 5) cars = carService.getCarsByType("Electric");
            else             cars = carService.getAllCars();

            if (cars.isEmpty()) {
                System.out.println("No cars found.");
                return;
            }
            printCarTable(cars);
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }

    // ─────────────────────────────────────────────
    // 4. Book a Car
    // ─────────────────────────────────────────────

    private void handleBookCar() {
        if (!requireLogin()) return;
        printHeader("Book a Car");

        try {
            List<Car> available = carService.getAvailableCars();
            if (available.isEmpty()) {
                System.out.println("No cars are currently available.");
                return;
            }
            printCarTable(available);

            int carId      = readInt("Enter Car ID to book: ");
            String from    = readString("Pickup date   (yyyy-MM-dd): ");
            String to      = readString("Return date   (yyyy-MM-dd): ");
            String location = readString("Pickup location: ");

            Date fromDate = sdf.parse(from);
            Date toDate   = sdf.parse(to);

            Booking booking = bookingService.createBooking(
                currentUser.getId(), carId, fromDate, toDate, location);

            System.out.println("\n✓ Booking confirmed!");
            printBookingSummary(booking);

            System.out.print("Proceed to payment now? (y/n): ");
            if (scanner.nextLine().trim().equalsIgnoreCase("y")) {
                processPaymentForBooking(booking);
            }
        } catch (java.text.ParseException e) {
            System.out.println("✗ Invalid date format. Use yyyy-MM-dd.");
        } catch (IllegalArgumentException e) {
            System.out.println("✗ " + e.getMessage());
        } catch (SQLException e) {
            System.out.println("✗ Database error: " + e.getMessage());
        }
    }

    // ─────────────────────────────────────────────
    // 5. Booking History
    // ─────────────────────────────────────────────

    private void handleBookingHistory() {
        if (!requireLogin()) return;
        printHeader("My Bookings");

        try {
            List<Booking> bookings = bookingService.getBookingHistory(currentUser.getId());
            if (bookings.isEmpty()) {
                System.out.println("No bookings found.");
                return;
            }

            double totalSpent = 0;
            int totalDays = 0;
            System.out.printf("%-6s %-20s %-12s %-12s %-6s %-12s %-12s%n",
                "ID", "Car", "From", "To", "Days", "Total (₹)", "Status");
            System.out.println("-".repeat(82));

            for (Booking b : bookings) {
                System.out.printf("%-6d %-20s %-12s %-12s %-6d %-12.2f %-12s%n",
                    b.getId(), b.getCarName(),
                    sdf.format(b.getFromDate()), sdf.format(b.getToDate()),
                    b.getDays(), b.getTotalAmount(), b.getStatus());
                if (b.getStatus() != Booking.Status.CANCELLED) {
                    totalSpent += b.getTotalAmount();
                    totalDays  += b.getDays();
                }
            }
            System.out.println("-".repeat(82));
            System.out.printf("Total bookings: %d  |  Total spent: ₹%.2f  |  Days rented: %d%n",
                bookings.size(), totalSpent, totalDays);
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }

    // ─────────────────────────────────────────────
    // 6. Payment
    // ─────────────────────────────────────────────

    private void handlePayment() {
        if (!requireLogin()) return;
        printHeader("Payment");

        try {
            List<Booking> bookings = bookingService.getBookingHistory(currentUser.getId());
            List<Booking> unpaid = new ArrayList<>();
            for (Booking b : bookings) {
                if (b.getStatus() == Booking.Status.ACTIVE && b.getPaymentMethod() == null) {
                    unpaid.add(b);
                }
            }
            if (unpaid.isEmpty()) {
                System.out.println("No pending payments.");
                return;
            }
            System.out.println("Bookings awaiting payment:");
            for (Booking b : unpaid) {
                System.out.printf("  [%d] %s — ₹%.2f%n", b.getId(), b.getCarName(), b.getTotalAmount());
            }
            int bookingId = readInt("Enter Booking ID to pay: ");
            Booking b = bookingService.getBookingById(bookingId);
            if (b == null || b.getUserId() != currentUser.getId()) {
                System.out.println("✗ Booking not found.");
                return;
            }
            processPaymentForBooking(b);
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }

    private void processPaymentForBooking(Booking booking) throws SQLException {
        System.out.println("\nAmount payable: ₹" + String.format("%.2f", booking.getTotalAmount()));
        System.out.println("Payment method:");
        System.out.println("  [1] Credit Card  [2] Debit Card  [3] UPI  [4] Net Banking  [5] Cash");
        int method = readInt("Choose: ");

        System.out.println("Processing payment…");
        Payment payment = paymentService.processPayment(booking.getId(), booking.getTotalAmount(), method);

        if (payment.getStatus() == Payment.Status.SUCCESS) {
            bookingService.setPaymentMethod(booking.getId(), payment.getMethod().name());
            System.out.println("✓ Payment successful! Transaction ID: " + payment.getTransactionId());
        } else {
            System.out.println("✗ Payment failed. Please try again.");
        }
    }

    // ─────────────────────────────────────────────
    // 7. Cancel Booking
    // ─────────────────────────────────────────────

    private void handleCancelBooking() {
        if (!requireLogin()) return;
        printHeader("Cancel Booking");
        int bookingId = readInt("Enter Booking ID to cancel: ");

        try {
            bookingService.cancelBooking(bookingId);
            System.out.println("✓ Booking #" + bookingId + " cancelled.");
        } catch (IllegalArgumentException e) {
            System.out.println("✗ " + e.getMessage());
        } catch (SQLException e) {
            System.out.println("✗ Database error: " + e.getMessage());
        }
    }

    // ─────────────────────────────────────────────
    // Helpers
    // ─────────────────────────────────────────────

    private boolean requireLogin() {
        if (currentUser == null) {
            System.out.println("✗ Please log in first (option 2).");
            return false;
        }
        return true;
    }

    private void printBanner() {
        System.out.println("╔══════════════════════════════════════════╗");
        System.out.println("║     ONLINE CAR BOOKING SYSTEM — Java     ║");
        System.out.println("╚══════════════════════════════════════════╝");
    }

    private void printMainMenu() {
        String user = (currentUser != null) ? " [" + currentUser.getFullName() + "]" : "";
        System.out.println("\n─── Main Menu" + user + " ───────────────────────");
        System.out.println(" 1. Register");
        System.out.println(" 2. Login");
        System.out.println(" 3. Browse Cars");
        System.out.println(" 4. Book a Car");
        System.out.println(" 5. Booking History");
        System.out.println(" 6. Payment");
        System.out.println(" 7. Cancel Booking");
        System.out.println(" 0. Exit");
        System.out.println("──────────────────────────────────────────");
    }

    private void printHeader(String title) {
        System.out.println("\n══ " + title + " ══");
    }

    private void printCarTable(List<Car> cars) {
        System.out.printf("%-4s %-22s %-12s %-10s %-8s %-12s %-9s%n",
            "ID", "Name", "Type", "Fuel", "Year", "Rate/Day", "Status");
        System.out.println("-".repeat(80));
        for (Car c : cars) {
            System.out.printf("%-4d %-22s %-12s %-10s %-8d ₹%-11.0f %-9s%n",
                c.getId(), c.getFullName(), c.getType(), c.getFuelType(),
                c.getYear(), c.getDailyRate(),
                c.isAvailable() ? "Available" : "Booked");
        }
    }

    private void printBookingSummary(Booking b) {
        System.out.println("┌─ Booking Summary ──────────────────────┐");
        System.out.printf("│  Booking ID   : %-24d│%n", b.getId());
        System.out.printf("│  Car          : %-24s│%n", b.getCarName());
        System.out.printf("│  From         : %-24s│%n", sdf.format(b.getFromDate()));
        System.out.printf("│  To           : %-24s│%n", sdf.format(b.getToDate()));
        System.out.printf("│  Days         : %-24d│%n", b.getDays());
        System.out.printf("│  Rate/Day     : ₹%-23.2f│%n", b.getDailyRate());
        System.out.printf("│  Subtotal     : ₹%-23.2f│%n", b.getSubtotal());
        System.out.printf("│  GST (18%%)   : ₹%-23.2f│%n", b.getTax());
        System.out.printf("│  Total        : ₹%-23.2f│%n", b.getTotalAmount());
        System.out.println("└────────────────────────────────────────┘");
    }

    private String readString(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    private int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Enter a valid number.");
            }
        }
    }
}
