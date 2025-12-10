package com.cinema.model;

import java.util.concurrent.atomic.AtomicReference;

/**
 * Represents a cinema with its statistics and information
 */
public class Cinema {
    private final String name;
    private final AtomicReference<Double> totalRevenue;
    private final AtomicReference<Integer> totalTicketsSold;
    private final AtomicReference<Integer> totalBookings;
    private final AtomicReference<Integer> totalCancellations;
    
    public Cinema(String name) {
        this.name = name;
        this.totalRevenue = new AtomicReference<>(0.0);
        this.totalTicketsSold = new AtomicReference<>(0);
        this.totalBookings = new AtomicReference<>(0);
        this.totalCancellations = new AtomicReference<>(0);
    }
    
    public String getName() {
        return name;
    }
    
    public double getTotalRevenue() {
        return totalRevenue.get();
    }
    
    public int getTotalTicketsSold() {
        return totalTicketsSold.get();
    }
    
    public int getTotalBookings() {
        return totalBookings.get();
    }
    
    public int getTotalCancellations() {
        return totalCancellations.get();
    }
    
    /**
     * Thread-safe method to add revenue
     */
    public void addRevenue(double amount) {
        totalRevenue.updateAndGet(current -> current + amount);
    }
    
    /**
     * Thread-safe method to subtract revenue (for cancellations)
     */
    public void subtractRevenue(double amount) {
        totalRevenue.updateAndGet(current -> Math.max(0, current - amount));
    }
    
    /**
     * Thread-safe method to add tickets sold
     */
    public void addTicketsSold(int tickets) {
        totalTicketsSold.updateAndGet(current -> current + tickets);
    }
    
    /**
     * Thread-safe method to subtract tickets sold (for cancellations)
     */
    public void subtractTicketsSold(int tickets) {
        totalTicketsSold.updateAndGet(current -> Math.max(0, current - tickets));
    }
    
    /**
     * Thread-safe method to increment bookings
     */
    public void incrementBookings() {
        totalBookings.updateAndGet(current -> current + 1);
    }
    
    /**
     * Thread-safe method to increment cancellations
     */
    public void incrementCancellations() {
        totalCancellations.updateAndGet(current -> current + 1);
    }
    
    @Override
    public String toString() {
        return String.format("Cinema{name='%s', revenue=%.2f, ticketsSold=%d, bookings=%d, cancellations=%d}", 
                name, totalRevenue.get(), totalTicketsSold.get(), totalBookings.get(), totalCancellations.get());
    }
} 