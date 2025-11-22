package com.trs.model;

import java.sql.Timestamp;

public class Ticket {
    private int ticketId;
    private int bookingId;
    private int seatId;
    private Timestamp issueDate;

    public Ticket() {
    }

    public Ticket(int ticketId, int bookingId, int seatId, Timestamp issueDate) {
        this.ticketId = ticketId;
        this.bookingId = bookingId;
        this.seatId = seatId;
        this.issueDate = issueDate;
    }

    // Getters and Setters
    public int getTicketId() {
        return ticketId;
    }

    public void setTicketId(int ticketId) {
        this.ticketId = ticketId;
    }

    public int getBookingId() {
        return bookingId;
    }

    public void setBookingId(int bookingId) {
        this.bookingId = bookingId;
    }

    public int getSeatId() {
        return seatId;
    }

    public void setSeatId(int seatId) {
        this.seatId = seatId;
    }

    public Timestamp getIssueDate() {
        return issueDate;
    }

    public void setIssueDate(Timestamp issueDate) {
        this.issueDate = issueDate;
    }
}
