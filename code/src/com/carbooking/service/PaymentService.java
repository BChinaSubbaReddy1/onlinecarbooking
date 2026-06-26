package com.carbooking.service;

import com.carbooking.dao.PaymentDAO;
import com.carbooking.model.Payment;
import com.carbooking.model.Payment.Method;
import com.carbooking.model.Payment.Status;

import java.sql.SQLException;
import java.util.UUID;

/**
 * PaymentService - simulates a payment gateway integration.
 * In a real system, this layer would call an external API (Razorpay, Stripe, etc.).
 * Demonstrates enums, UUID generation, and service-layer design.
 */
public class PaymentService {

    private final PaymentDAO paymentDAO;

    public PaymentService() throws SQLException {
        this.paymentDAO = new PaymentDAO();
    }

    /**
     * Processes a payment for a booking.
     * @param bookingId  the booking being paid for
     * @param amount     total amount in INR
     * @param methodCode 1=Credit Card, 2=Debit Card, 3=UPI, 4=Net Banking, 5=Cash
     * @return the completed Payment record
     */
    public Payment processPayment(int bookingId, double amount, int methodCode)
            throws SQLException, IllegalArgumentException {

        Method method = resolveMethod(methodCode);
        Payment payment = new Payment(0, bookingId, amount, method);

        // Persist as PENDING first
        int id = paymentDAO.create(payment);
        payment.setId(id);

        // Simulate gateway call
        boolean success = simulateGateway(method, amount);

        if (success) {
            String txnId = "TXN" + UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase();
            payment.setStatus(Status.SUCCESS);
            payment.setTransactionId(txnId);
            paymentDAO.updateStatus(id, Status.SUCCESS, txnId);
            System.out.println("[Gateway] Payment processed: ₹" + String.format("%.2f", amount)
                + " via " + method + " | TXN: " + txnId);
        } else {
            payment.setStatus(Status.FAILED);
            paymentDAO.updateStatus(id, Status.FAILED, null);
        }

        return payment;
    }

    /**
     * Simulated gateway — always returns true for demo purposes.
     * Replace with real HTTP call to Razorpay / Stripe API.
     */
    private boolean simulateGateway(Method method, double amount) {
        // Simulate a small processing delay
        try { Thread.sleep(500); } catch (InterruptedException ignored) {}
        return true; // Always succeeds in simulation
    }

    private Method resolveMethod(int code) {
        switch (code) {
            case 1: return Method.CREDIT_CARD;
            case 2: return Method.DEBIT_CARD;
            case 3: return Method.UPI;
            case 4: return Method.NET_BANKING;
            case 5: return Method.CASH;
            default: throw new IllegalArgumentException("Invalid payment method. Choose 1–5.");
        }
    }

    public Payment getPaymentByBookingId(int bookingId) throws SQLException {
        return paymentDAO.findByBookingId(bookingId);
    }
}
