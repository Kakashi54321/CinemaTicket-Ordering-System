package com.cinema.model;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Represents a ticket order with all booking details
 */
public class Order {
    private final String orderId;
    private final String showId;
    private final String movieName;
    private final LocalDateTime showDateTime;
    private final int numberOfTickets;
    private final double totalAmount;
    private final LocalDateTime bookingTime;
    private boolean isCancelled;
    
    public Order(String showId, String movieName, LocalDateTime showDateTime, 
                 int numberOfTickets, double totalAmount) {
        this.orderId = UUID.randomUUID().toString();
        this.showId = showId;
        this.movieName = movieName;
        this.showDateTime = showDateTime;
        this.numberOfTickets = numberOfTickets;
        this.totalAmount = totalAmount;
        this.bookingTime = LocalDateTime.now();
        this.isCancelled = false;
    }
    
    public String getOrderId() {
        return orderId;
    }
    
    public String getShowId() {
        return showId;
    }
    
    public String getMovieName() {
        return movieName;
    }
    
    public LocalDateTime getShowDateTime() {
        return showDateTime;
    }
    
    public int getNumberOfTickets() {
        return numberOfTickets;
    }
    
    public double getTotalAmount() {
        return totalAmount;
    }
    
    public LocalDateTime getBookingTime() {
        return bookingTime;
    }
    
    public boolean isCancelled() {
        return isCancelled;
    }
    
    public void cancel() {
        this.isCancelled = true;
    }
    
    @Override
    public String toString() {
        return String.format("Order{id='%s', showId='%s', movie='%s', tickets=%d, amount=%.2f, cancelled=%s}", 
                orderId, showId, movieName, numberOfTickets, totalAmount, isCancelled);
    }
} 