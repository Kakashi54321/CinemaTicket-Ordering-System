package com.cinema.service;

import com.cinema.exception.CinemaException;
import com.cinema.model.Cinema;
import com.cinema.model.Order;
import com.cinema.model.Show;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import java.util.stream.Collectors;

/**
 * Main service class for Cinema Ticket Ordering System
 * Implements thread-safe operations for all cinema operations
 */
public class CinemaTicketOrderingSystem {
    
    // Thread-safe data structures
    private final ConcurrentHashMap<String, Show> shows;
    private final ConcurrentHashMap<String, Cinema> cinemas;
    private final ConcurrentHashMap<String, Order> orders;
    private final AtomicLong showIdGenerator;
    private final ReentrantReadWriteLock systemLock;
    
    // Date formatter for parsing input dates
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy hh:mm a", Locale.ENGLISH);
    
    public CinemaTicketOrderingSystem() {
        this.shows = new ConcurrentHashMap<>();
        this.cinemas = new ConcurrentHashMap<>();
        this.orders = new ConcurrentHashMap<>();
        this.showIdGenerator = new AtomicLong(1);
        this.systemLock = new ReentrantReadWriteLock();
    }
    
    /**
     * Register a new show in the system
     * @param cinemaName name of the cinema
     * @param movieName name of the movie
     * @param dateTimeStr screening date and time as string
     * @param ticketPrice price per ticket
     * @param capacity seating capacity
     * @return unique show ID
     */
    public String registerShow(String cinemaName, String movieName, String dateTimeStr, 
                              double ticketPrice, int capacity) {
        
        // Input validation
        if (cinemaName == null || cinemaName.trim().isEmpty()) {
            throw new IllegalArgumentException("Cinema name cannot be null or empty");
        }
        if (movieName == null || movieName.trim().isEmpty()) {
            throw new IllegalArgumentException("Movie name cannot be null or empty");
        }
        if (ticketPrice <= 0) {
            throw new IllegalArgumentException("Ticket price must be positive");
        }
        if (capacity <= 0) {
            throw new IllegalArgumentException("Capacity must be positive");
        }
        
        LocalDateTime showDateTime;
        try {
            showDateTime = LocalDateTime.parse(dateTimeStr, DATE_FORMATTER);
        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid date format. Expected: dd/MM/yyyy hh:mm AM/PM");
        }
        
        systemLock.writeLock().lock();
        try {
            // Generate unique show ID
            String showId = "SHOW_" + showIdGenerator.getAndIncrement();
            
            // Create show
            Show show = new Show(showId, cinemaName, movieName, showDateTime, ticketPrice, capacity);
            shows.put(showId, show);
            
            // Create or get cinema
            cinemas.computeIfAbsent(cinemaName, Cinema::new);
            
            System.out.println(" Show registered successfully: " + show);
            return showId;
            
        } finally {
            systemLock.writeLock().unlock();
        }
    }
    
    /**
     * Update ticket price for a show
     * @param showId unique show identifier
     * @param newPrice new ticket price
     * @throws CinemaException if show not found
     */
    public void updateTicketPrice(String showId, double newPrice) throws CinemaException {
        if (newPrice <= 0) {
            throw new IllegalArgumentException("Ticket price must be positive");
        }
        
        Show show = shows.get(showId);
        if (show == null) {
            throw new CinemaException("Show not found: " + showId);
        }
        
        double oldPrice = show.getTicketPrice();
        show.setTicketPrice(newPrice);
        
        System.out.printf(" Ticket price updated for show %s: %.2f -> %.2f%n", 
                         showId, oldPrice, newPrice);
    }
    
    /**
     * Start a show
     * @param showId unique show identifier
     * @throws CinemaException if show not found or already started
     */
    public void startShow(String showId) throws CinemaException {
        Show show = shows.get(showId);
        if (show == null) {
            throw new CinemaException("Show not found: " + showId);
        }
        
        if (show.isStarted()) {
            throw new CinemaException("Show already started: " + showId);
        }
        
        show.startShow();
        System.out.println(" Show started: " + showId + " (" + show.getMovieName() + ")");
    }
    
    /**
     * End a show
     * @param showId unique show identifier
     * @throws CinemaException if show not found or not started
     */
    public void endShow(String showId) throws CinemaException {
        Show show = shows.get(showId);
        if (show == null) {
            throw new CinemaException("Show not found: " + showId);
        }
        
        if (!show.isStarted()) {
            throw new CinemaException("Cannot end show before starting it: " + showId);
        }
        
        if (show.isEnded()) {
            throw new CinemaException("Show already ended: " + showId);
        }
        
        show.endShow();
        System.out.println("Show ended: " + showId + " (" + show.getMovieName() + ")");
    }
    
    /**
     * Order tickets for a movie show
     * @param movieName name of the movie
     * @param dateTimeStr screening date and time
     * @param numberOfTickets number of tickets to book
     * @return booking result message
     */
    public String orderTicket(String movieName, String dateTimeStr, int numberOfTickets) {
        
        // Input validation
        if (movieName == null || movieName.trim().isEmpty()) {
            return "Booking not possible. Reason: Invalid movie name";
        }
        if (numberOfTickets <= 0) {
            return "Booking not possible. Reason: Invalid number of tickets";
        }
        
        LocalDateTime showDateTime;
        try {
            showDateTime = LocalDateTime.parse(dateTimeStr, DATE_FORMATTER);
        } catch (Exception e) {
            return "Booking not possible. Reason: Invalid date format";
        }
        
        systemLock.readLock().lock();
        try {
            // Find all matching shows
            List<Show> matchingShows = shows.values().stream()
                    .filter(show -> show.getMovieName().equalsIgnoreCase(movieName) &&
                                   show.getShowDateTime().equals(showDateTime))
                    .collect(Collectors.toList());
            
            if (matchingShows.isEmpty()) {
                return "Booking not possible. Reason: No matching shows found";
            }
            
            // Find show with lowest price and available seats
            Show selectedShow = matchingShows.stream()
                    .filter(show -> show.getAvailableSeats() >= numberOfTickets)
                    .filter(show -> !show.isStarted()) // Cannot book if show already started
                    .min(Comparator.comparing(Show::getTicketPrice))
                    .orElse(null);
            
            if (selectedShow == null) {
                // Check if it's because show started or insufficient seats
                boolean showStarted = matchingShows.stream().anyMatch(Show::isStarted);
                if (showStarted) {
                    return "Booking not possible. Reason: Show Already Started";
                } else {
                    return "Booking not possible. Reason: Booking Unavailable Insufficient Seats";
                }
            }
            
            // CONCURRENCY HANDLING BLOCK START
            synchronized (selectedShow) {
                // Double-check availability after acquiring lock
                if (selectedShow.getAvailableSeats() < numberOfTickets) {
                    return "Booking not possible. Reason: Booking Unavailable Insufficient Seats";
                }
                
                if (selectedShow.isStarted()) {
                    return "Booking not possible. Reason: Show Already Started";
                }
                
                // Book tickets
                if (selectedShow.bookTickets(numberOfTickets)) {
                    double totalAmount = numberOfTickets * selectedShow.getTicketPrice();
                    
                    // Create order
                    Order order = new Order(selectedShow.getShowId(), movieName, 
                                          showDateTime, numberOfTickets, totalAmount);
                    orders.put(order.getOrderId(), order);
                    
                    // Update cinema statistics
                    Cinema cinema = cinemas.get(selectedShow.getCinemaName());
                    if (cinema != null) {
                        cinema.addRevenue(totalAmount);
                        cinema.addTicketsSold(numberOfTickets);
                        cinema.incrementBookings();
                    }
                    
                    String result = String.format("(%d) tickets booked with total bill: %.2f", 
                                                 numberOfTickets, totalAmount);
                    System.out.println(result + " [Cinema: " + selectedShow.getCinemaName() + 
                                     ", Order ID: " + order.getOrderId() + "]");
                    return result;
                } else {
                    return "Booking not possible. Reason: Booking Unavailable Insufficient Seats";
                }
            }
            // CONCURRENCY HANDLING BLOCK END
            
        } finally {
            systemLock.readLock().unlock();
        }
    }
    
    /**
     * Cancel a ticket order
     * @param orderId unique order identifier
     * @return cancellation result message
     */
    public String cancelOrder(String orderId) {
        Order order = orders.get(orderId);
        if (order == null) {
            return "Cancellation failed. Reason: Order not found";
        }
        
        if (order.isCancelled()) {
            return "Cancellation failed. Reason: Order already cancelled";
        }
        
        Show show = shows.get(order.getShowId());
        if (show == null) {
            return "Cancellation failed. Reason: Show not found";
        }
        
        // CONCURRENCY HANDLING BLOCK START
        systemLock.readLock().lock();
        try {
            // Check if the specific show has started
            if (show.isStarted()) {
                return "Cancellation failed. Reason: No refunds after show starts";
            }
            
            // Check if any show for the same movie/time has started
            boolean anyShowStarted = shows.values().stream()
                    .anyMatch(s -> s.getMovieName().equalsIgnoreCase(show.getMovieName()) &&
                                  s.getShowDateTime().equals(show.getShowDateTime()) &&
                                  s.getCinemaName().equals(show.getCinemaName()) &&
                                  s.isStarted());
            
            if (anyShowStarted) {
                return "Cancellation failed. Reason: No refunds after show starts";
            }
            
            synchronized (show) {
            
            // Cancel tickets in show
            if (show.cancelTickets(order.getNumberOfTickets())) {
                order.cancel();
                
                // Calculate refund (50% before show starts)
                double refundAmount = order.getTotalAmount() * 0.5;
                
                // Update cinema statistics
                Cinema cinema = cinemas.get(show.getCinemaName());
                if (cinema != null) {
                    cinema.subtractRevenue(order.getTotalAmount() - refundAmount);
                    cinema.subtractTicketsSold(order.getNumberOfTickets());
                    cinema.incrementCancellations();
                }
                
                String result = String.format("Order cancelled. Refund amount: %.2f", refundAmount);
                System.out.println(result + " [Order ID: " + orderId + "]");
                return result;
            } else {
                return "Cancellation failed. Reason: Unable to cancel tickets";
            }
            }
        } finally {
            systemLock.readLock().unlock();
        }
        // CONCURRENCY HANDLING BLOCK END
    }
    
    /**
     * Print system-wide statistics
     */
    public void printSystemStats() {
        systemLock.readLock().lock();
        try {
            System.out.println("\n=== CINEMA SYSTEM STATISTICS ===");
            
            if (cinemas.isEmpty()) {
                System.out.println("No cinema data available.");
                return;
            }
            
            cinemas.values().stream()
                    .sorted(Comparator.comparing(Cinema::getName))
                    .forEach(cinema -> {
                        System.out.printf("%s, Revenue: %.0f%n", 
                                        cinema.getName(), cinema.getTotalRevenue());
                        System.out.printf("  Total Tickets Sold: %d%n", cinema.getTotalTicketsSold());
                        System.out.printf("  Total Bookings: %d%n", cinema.getTotalBookings());
                        System.out.printf("  Total Cancellations: %d%n", cinema.getTotalCancellations());
                    });
            
            System.out.println("================================\n");
            
        } finally {
            systemLock.readLock().unlock();
        }
    }
    
    /**
     * Get all shows for debugging/testing
     */
    public Map<String, Show> getAllShows() {
        return new HashMap<>(shows);
    }
    
    /**
     * Get all orders for debugging/testing
     */
    public Map<String, Order> getAllOrders() {
        return new HashMap<>(orders);
    }
    
    /**
     * Get all cinemas for debugging/testing
     */
    public Map<String, Cinema> getAllCinemas() {
        return new HashMap<>(cinemas);
    }
    
    /**
     * Reset system statistics - clears all shows, orders, and cinemas
     * Used to isolate test cases
     */
    public void resetSystemStatistics() {
        systemLock.writeLock().lock();
        try {
            shows.clear();
            orders.clear();
            cinemas.clear();
            showIdGenerator.set(1); // Reset show ID counter
            System.out.println(" System statistics reset - Starting fresh");
        } finally {
            systemLock.writeLock().unlock();
        }
    }
} 