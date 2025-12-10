package com.cinema.model;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Maintains system-wide statistics that persist across test case resets
 * This allows us to track overall system performance while isolating individual test cases
 */
public class SystemWideStatistics {
    private final ConcurrentHashMap<String, AtomicReference<Double>> totalRevenuePerCinema;
    private final ConcurrentHashMap<String, AtomicReference<Integer>> totalTicketsSoldPerCinema;
    private final ConcurrentHashMap<String, AtomicReference<Integer>> totalBookingsPerCinema;
    private final ConcurrentHashMap<String, AtomicReference<Integer>> totalCancellationsPerCinema;
    
    public SystemWideStatistics() {
        this.totalRevenuePerCinema = new ConcurrentHashMap<>();
        this.totalTicketsSoldPerCinema = new ConcurrentHashMap<>();
        this.totalBookingsPerCinema = new ConcurrentHashMap<>();
        this.totalCancellationsPerCinema = new ConcurrentHashMap<>();
    }
    
    /**
     * Update system-wide statistics from current cinema state
     */
    public void updateFromCinemas(java.util.Map<String, Cinema> cinemas) {
        for (Cinema cinema : cinemas.values()) {
            String cinemaName = cinema.getName();
            
            // Update revenue
            totalRevenuePerCinema.computeIfAbsent(cinemaName, k -> new AtomicReference<>(0.0))
                    .updateAndGet(current -> current + cinema.getTotalRevenue());
            
            // Update tickets sold
            totalTicketsSoldPerCinema.computeIfAbsent(cinemaName, k -> new AtomicReference<>(0))
                    .updateAndGet(current -> current + cinema.getTotalTicketsSold());
            
            // Update bookings
            totalBookingsPerCinema.computeIfAbsent(cinemaName, k -> new AtomicReference<>(0))
                    .updateAndGet(current -> current + cinema.getTotalBookings());
            
            // Update cancellations
            totalCancellationsPerCinema.computeIfAbsent(cinemaName, k -> new AtomicReference<>(0))
                    .updateAndGet(current -> current + cinema.getTotalCancellations());
        }
    }
    
    /**
     * Print system-wide statistics
     */
    public void printSystemWideStatistics() {
        System.out.println("\n SYSTEM-WIDE STATISTICS (Across All Test Cases) ");
        System.out.println("=" .repeat(60));
        
        if (totalRevenuePerCinema.isEmpty()) {
            System.out.println("No system-wide data available.");
            return;
        }
        
        totalRevenuePerCinema.entrySet().stream()
                .sorted((e1, e2) -> e1.getKey().compareTo(e2.getKey()))
                .forEach(entry -> {
                    String cinemaName = entry.getKey();
                    double totalRevenue = entry.getValue().get();
                    int totalTickets = totalTicketsSoldPerCinema.getOrDefault(cinemaName, new AtomicReference<>(0)).get();
                    int totalBookings = totalBookingsPerCinema.getOrDefault(cinemaName, new AtomicReference<>(0)).get();
                    int totalCancellations = totalCancellationsPerCinema.getOrDefault(cinemaName, new AtomicReference<>(0)).get();
                    
                    System.out.printf("%s, Total Revenue: %.0f%n", cinemaName, totalRevenue);
                    System.out.printf("   Total Tickets Sold: %d%n", totalTickets);
                    System.out.printf("   Total Bookings: %d%n", totalBookings);
                    System.out.printf("   Total Cancellations: %d%n", totalCancellations);
                });
        
        // Calculate overall totals
        double grandTotalRevenue = totalRevenuePerCinema.values().stream()
                .mapToDouble(AtomicReference::get)
                .sum();
        
        int grandTotalTickets = totalTicketsSoldPerCinema.values().stream()
                .mapToInt(AtomicReference::get)
                .sum();
        
        int grandTotalBookings = totalBookingsPerCinema.values().stream()
                .mapToInt(AtomicReference::get)
                .sum();
        
        int grandTotalCancellations = totalCancellationsPerCinema.values().stream()
                .mapToInt(AtomicReference::get)
                .sum();
        
        System.out.println("-".repeat(60));
        System.out.printf("GRAND TOTALS: Revenue: %.0f | Tickets: %d | Bookings: %d | Cancellations: %d%n",
                grandTotalRevenue, grandTotalTickets, grandTotalBookings, grandTotalCancellations);
        System.out.println("=" .repeat(60));
    }
    
    /**
     * Reset all system-wide statistics
     */
    public void reset() {
        totalRevenuePerCinema.clear();
        totalTicketsSoldPerCinema.clear();
        totalBookingsPerCinema.clear();
        totalCancellationsPerCinema.clear();
        System.out.println(" System-wide statistics reset");
    }
} 