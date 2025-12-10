package com.cinema.service;

import com.cinema.exception.CinemaException;
import com.cinema.model.Cinema;
import com.cinema.model.Order;
import com.cinema.model.Show;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Comprehensive unit tests for Cinema Ticket Ordering System
 * Tests all functional requirements including concurrency
 */
public class CinemaTicketOrderingSystemTest {
    
    private CinemaTicketOrderingSystem system;
    
    @BeforeEach
    void setUp() {
        system = new CinemaTicketOrderingSystem();
    }
    
    
    @Nested
    @DisplayName("Concurrency Tests")
    class ConcurrencyTests {
        
        @Test
        @DisplayName("Should handle concurrent bookings safely")
        void shouldHandleConcurrentBookingsSafely() throws InterruptedException {
            String showId = system.registerShow("Grand Cinema", "Avengers", "02/05/2025 10:00 AM", 15.0, 100);
            
            ExecutorService executor = Executors.newFixedThreadPool(10);
            AtomicInteger successfulBookings = new AtomicInteger(0);
            AtomicInteger failedBookings = new AtomicInteger(0);
            
            // Submit 20 concurrent booking requests for 10 tickets each
            for (int i = 0; i < 20; i++) {
                executor.submit(() -> {
                    String result = system.orderTicket("Avengers", "02/05/2025 10:00 AM", 10);
                    if (result.contains("tickets booked")) {
                        successfulBookings.incrementAndGet();
                    } else {
                        failedBookings.incrementAndGet();
                    }
                });
            }
            
            executor.shutdown();
            assertTrue(executor.awaitTermination(5, TimeUnit.SECONDS));
            
            // Verify that only 10 bookings succeeded (100 capacity / 10 tickets per booking)
            assertEquals(10, successfulBookings.get());
            assertEquals(10, failedBookings.get());
            
            // Verify show is fully booked
            Show show = system.getAllShows().get(showId);
            assertEquals(100, show.getBookedSeats());
            assertEquals(0, show.getAvailableSeats());
        }
        
        @Test
        @DisplayName("Should handle concurrent price updates safely")
        void shouldHandleConcurrentPriceUpdatesSafely() throws InterruptedException, CinemaException {
            String showId = system.registerShow("Grand Cinema", "Avengers", "02/05/2025 10:00 AM", 15.0, 100);
            
            ExecutorService executor = Executors.newFixedThreadPool(5);
            
            // Submit concurrent price updates
            for (int i = 0; i < 5; i++) {
                final double newPrice = 20.0 + i;
                executor.submit(() -> {
                    try {
                        system.updateTicketPrice(showId, newPrice);
                    } catch (CinemaException e) {
                        // Expected in concurrent scenario
                    }
                });
            }
            
            executor.shutdown();
            assertTrue(executor.awaitTermination(5, TimeUnit.SECONDS));
            
            // Verify price is one of the expected values
            Show show = system.getAllShows().get(showId);
            double finalPrice = show.getTicketPrice();
            assertTrue(finalPrice >= 20.0 && finalPrice <= 24.0);
        }
        
        @Test
        @DisplayName("Should handle concurrent booking and cancellation safely")
        void shouldHandleConcurrentBookingAndCancellationSafely() throws InterruptedException {
            String showId = system.registerShow("Grand Cinema", "Avengers", "02/05/2025 10:00 AM", 15.0, 100);
            
            // First, make some bookings to get order IDs
            system.orderTicket("Avengers", "02/05/2025 10:00 AM", 10);
            system.orderTicket("Avengers", "02/05/2025 10:00 AM", 15);
            
            ExecutorService executor = Executors.newFixedThreadPool(10);
            
            // Submit concurrent bookings
            for (int i = 0; i < 5; i++) {
                executor.submit(() -> 
                    system.orderTicket("Avengers", "02/05/2025 10:00 AM", 5));
            }
            
            // Submit concurrent cancellations
            system.getAllOrders().keySet().forEach(orderId -> 
                executor.submit(() -> system.cancelOrder(orderId)));
            
            executor.shutdown();
            assertTrue(executor.awaitTermination(5, TimeUnit.SECONDS));
            
            // Verify system is in consistent state
            Show show = system.getAllShows().get(showId);
            assertTrue(show.getBookedSeats() >= 0);
            assertTrue(show.getAvailableSeats() <= 100);
            assertEquals(100, show.getBookedSeats() + show.getAvailableSeats());
        }
    }
} 