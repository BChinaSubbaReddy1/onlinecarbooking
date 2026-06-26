package com.carbooking.service;

import com.carbooking.dao.BookingDAO;
import com.carbooking.dao.CarDAO;
import com.carbooking.model.Booking;
import com.carbooking.model.Car;

import java.sql.SQLException;
import java.util.Date;
import java.util.List;

/**
 * BookingService - orchestrates booking creation, cancellation, and history.
 * Demonstrates date arithmetic and multi-DAO coordination.
 */
public class BookingService {

    private final BookingDAO bookingDAO;
    private final CarDAO     carDAO;

    public BookingService() throws SQLException {
        this.bookingDAO = new BookingDAO();
        this.carDAO     = new CarDAO();
    }

    /**
     * Creates a booking for the given user and car over the specified period.
     * @return the newly created Booking with computed totals
     */
    public Booking createBooking(int userId, int carId,
                                 Date fromDate, Date toDate,
                                 String pickupLocation)
            throws SQLException, IllegalArgumentException {

        if (fromDate == null || toDate == null)
            throw new IllegalArgumentException("Both dates are required.");
        if (!toDate.after(fromDate))
            throw new IllegalArgumentException("Return date must be after pickup date.");

        Car car = carDAO.findById(carId);
        if (car == null)
            throw new IllegalArgumentException("Car not found.");
        if (!car.isAvailable())
            throw new IllegalArgumentException("This car is currently unavailable.");

        // Calculate duration in days
        long diffMs = toDate.getTime() - fromDate.getTime();
        int days = (int) (diffMs / (1000L * 60 * 60 * 24));
        if (days < 1)
            throw new IllegalArgumentException("Minimum rental period is 1 day.");

        Booking booking = new Booking(0, userId, carId, car.getFullName(),
                                      fromDate, toDate,
                                      car.getDailyRate(), pickupLocation);

        int id = bookingDAO.create(booking);
        booking.setId(id);

        // Mark car as unavailable
        carDAO.setAvailability(carId, false);

        return booking;
    }

    /** Returns booking history for a user, newest first */
    public List<Booking> getBookingHistory(int userId) throws SQLException {
        return bookingDAO.findByUser(userId);
    }

    public Booking getBookingById(int id) throws SQLException {
        return bookingDAO.findById(id);
    }

    /** Cancels a booking and returns the car to the fleet */
    public void cancelBooking(int bookingId) throws SQLException {
        Booking b = bookingDAO.findById(bookingId);
        if (b == null) throw new IllegalArgumentException("Booking not found.");
        if (b.getStatus() == Booking.Status.CANCELLED)
            throw new IllegalArgumentException("Booking is already cancelled.");

        bookingDAO.updateStatus(bookingId, Booking.Status.CANCELLED);
        carDAO.setAvailability(b.getCarId(), true);
    }

    /** Marks a booking as completed (e.g. car returned) */
    public void completeBooking(int bookingId) throws SQLException {
        bookingDAO.updateStatus(bookingId, Booking.Status.COMPLETED);
        Booking b = bookingDAO.findById(bookingId);
        if (b != null) carDAO.setAvailability(b.getCarId(), true);
    }

    public void setPaymentMethod(int bookingId, String method) throws SQLException {
        bookingDAO.setPaymentMethod(bookingId, method);
    }
}
