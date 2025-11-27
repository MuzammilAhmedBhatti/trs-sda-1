package com.trs.service;

import com.trs.dao.BookingDAO;
import com.trs.dao.PaymentDAO;
import com.trs.dao.SeatDAO;
import com.trs.dao.TicketDAO;
import com.trs.model.Booking;
import com.trs.model.Payment;
import com.trs.util.SessionManager;

import java.util.List;

import java.sql.Timestamp;
import java.time.Instant;

public class BookingService {
    private BookingDAO bookingDAO;
    private PaymentDAO paymentDAO;
    private SeatDAO seatDAO;
    private TicketDAO ticketDAO;

    public BookingService() {
        this.bookingDAO = new BookingDAO();
        this.paymentDAO = new PaymentDAO();
        this.seatDAO = new SeatDAO();
        this.ticketDAO = new TicketDAO();
    }

    public int createBooking(int scheduleId, double totalAmount) {
        if (!SessionManager.getInstance().isLoggedIn()) {
            return -1;
        }
        int userId = SessionManager.getInstance().getCurrentUser().getUserId();
        Booking booking = new Booking();
        booking.setUserId(userId);
        booking.setScheduleId(scheduleId);
        booking.setTotalAmount(totalAmount);
        booking.setStatus("PENDING");
        booking.setBookingDate(Timestamp.from(Instant.now()));

        return bookingDAO.createBooking(booking);
    }

    public boolean processPayment(int bookingId, double amount, String paymentMethod) {
        Payment payment = new Payment();
        payment.setBookingId(bookingId);
        payment.setAmount(amount);
        payment.setPaymentMethod(paymentMethod);
        payment.setStatus("SUCCESS");
        payment.setPaymentDate(Timestamp.from(Instant.now()));

        if (paymentDAO.processPayment(payment)) {
            return bookingDAO.updateBookingStatus(bookingId, "CONFIRMED");
        }
        return false;
    }

    public boolean completeBooking(int bookingId, int scheduleId, List<String> seatNumbers, double amount,
            String paymentMethod) {
        // Update booking amount with discounted price
        bookingDAO.updateBookingAmount(bookingId, amount);

        // Reserve seats
        if (!seatDAO.reserveSeats(scheduleId, seatNumbers)) {
            return false;
        }

        // Create tickets for each seat
        for (String seatNumber : seatNumbers) {
            int seatId = seatDAO.getSeatId(scheduleId, seatNumber);
            if (seatId != -1) {
                ticketDAO.createTicket(bookingId, seatId);
            }
        }

        // Process payment
        return processPayment(bookingId, amount, paymentMethod);
    }
}
