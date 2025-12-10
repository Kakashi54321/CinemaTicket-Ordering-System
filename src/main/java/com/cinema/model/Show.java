package com.cinema.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.locks.ReentrantReadWriteLock;

/**
 * Represents a movie show with all its properties and thread-safe operations
 */
public class Show {
    private final String showId;
    private final String cinemaName;
    private final String movieName;
    private final LocalDateTime showDateTime;
    private volatile double ticketPrice;
    private final int totalCapacity;
    private final AtomicInteger bookedSeats;
    private final AtomicBoolean isStarted;
    private final AtomicBoolean isEnded;
    private final ReentrantReadWriteLock lock;
    
    public Show(String showId, String cinemaName, String movieName, 
                LocalDateTime showDateTime, double ticketPrice, int capacity) {
        this.showId = showId;
        this.cinemaName = cinemaName;
        this.movieName = movieName;
        this.showDateTime = showDateTime;
        this.ticketPrice = ticketPrice;
        this.totalCapacity = capacity;
        this.bookedSeats = new AtomicInteger(0);
        this.isStarted = new AtomicBoolean(false);
        this.isEnded = new AtomicBoolean(false);
        this.lock = new ReentrantReadWriteLock();
    }
    
    public String getShowId() {
        return showId;
    }
    
    public String getCinemaName() {
        return cinemaName;
    }
    
    public String getMovieName() {
        return movieName;
    }
    
    public LocalDateTime getShowDateTime() {
        return showDateTime;
    }
    
    public double getTicketPrice() {
        lock.readLock().lock();
        try {
            return ticketPrice;
        } finally {
            lock.readLock().unlock();
        }
    }
    
    public void setTicketPrice(double ticketPrice) {
        lock.writeLock().lock();
        try {
            this.ticketPrice = ticketPrice;
        } finally {
            lock.writeLock().unlock();
        }
    }
    
    public int getTotalCapacity() {
        return totalCapacity;
    }
    
    public int getBookedSeats() {
        return bookedSeats.get();
    }
    
    public int getAvailableSeats() {
        return totalCapacity - bookedSeats.get();
    }
    
    public boolean isStarted() {
        return isStarted.get();
    }
    
    public boolean isEnded() {
        return isEnded.get();
    }
    
    public void startShow() {
        isStarted.set(true);
    }
    
    public void endShow() {
        isEnded.set(true);
    }
    
    /**
     * Thread-safe method to book tickets
     * @param numberOfTickets number of tickets to book
     * @return true if booking successful, false otherwise
     */
    public boolean bookTickets(int numberOfTickets) {
        int newBookedSeats = bookedSeats.addAndGet(numberOfTickets);
        if (newBookedSeats <= totalCapacity) {
            return true;
        } else {
            // Rollback if exceeded capacity
            bookedSeats.addAndGet(-numberOfTickets);
            return false;
        }
    }
    
    /**
     * Thread-safe method to cancel tickets
     * @param numberOfTickets number of tickets to cancel
     * @return true if cancellation successful, false otherwise
     */
    public boolean cancelTickets(int numberOfTickets) {
        while (true) {
            int currentBooked = bookedSeats.get();
            if (currentBooked < numberOfTickets) {
                return false; // Not enough booked seats to cancel
            }
            
            int newBookedSeats = currentBooked - numberOfTickets;
            if (bookedSeats.compareAndSet(currentBooked, newBookedSeats)) {
                return true; // Successfully cancelled
            }
            // Retry if compareAndSet failed due to concurrent modification
        }
    }
    
    public String getFormattedDateTime() {
        return showDateTime.format(DateTimeFormatter.ofPattern("dd/MM/yyyy hh:mm a", java.util.Locale.ENGLISH));
    }
    
    @Override
    public String toString() {
        return String.format("Show{id='%s', cinema='%s', movie='%s', dateTime='%s', price=%.1f, capacity=%d, booked=%d}", 
                showId, cinemaName, movieName, getFormattedDateTime(), ticketPrice, totalCapacity, bookedSeats.get());
    }
} 