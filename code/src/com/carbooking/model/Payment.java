package com.carbooking.model;

import java.util.Date;

public class Payment {
    public enum Method { CREDIT_CARD, DEBIT_CARD, UPI, NET_BANKING, CASH }
    public enum Status { PENDING, SUCCESS, FAILED }

    private int id;
    private int bookingId;
    private double amount;
    private Method method;
    private Status status;
    private String transactionId;
    private Date paymentDate;

    public Payment() {}

    public Payment(int id, int bookingId, double amount, Method method) {
        this.id = id;
        this.bookingId = bookingId;
        this.amount = amount;
        this.method = method;
        this.status = Status.PENDING;
        this.paymentDate = new Date();
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getBookingId() { return bookingId; }
    public void setBookingId(int bookingId) { this.bookingId = bookingId; }
    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }
    public Method getMethod() { return method; }
    public void setMethod(Method method) { this.method = method; }
    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }
    public String getTransactionId() { return transactionId; }
    public void setTransactionId(String transactionId) { this.transactionId = transactionId; }
    public Date getPaymentDate() { return paymentDate; }
    public void setPaymentDate(Date paymentDate) { this.paymentDate = paymentDate; }

    @Override
    public String toString() {
        return String.format("Payment{id=%d, bookingId=%d, amount=%.2f, method=%s, status=%s, txn=%s}",
            id, bookingId, amount, method, status, transactionId);
    }
}
