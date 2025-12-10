package com.cinema.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for Cinema model class
 */
public class CinemaTest {
    
    private Cinema cinema;
    
    @BeforeEach
    void setUp() {
        cinema = new Cinema("Grand Cinema");
    }
    
    @Test
    @DisplayName("Should create cinema with correct initial state")
    void shouldCreateCinemaWithCorrectInitialState() {
        assertEquals("Grand Cinema", cinema.getName());
        assertEquals(0.0, cinema.getTotalRevenue());
        assertEquals(0, cinema.getTotalTicketsSold());
        assertEquals(0, cinema.getTotalBookings());
        assertEquals(0, cinema.getTotalCancellations());
    }
    
    @Test
    @DisplayName("Should add revenue correctly")
    void shouldAddRevenueCorrectly() {
        cinema.addRevenue(150.0);
        assertEquals(150.0, cinema.getTotalRevenue());
        
        cinema.addRevenue(75.0);
        assertEquals(225.0, cinema.getTotalRevenue());
    }
    
    @Test
    @DisplayName("Should subtract revenue correctly")
    void shouldSubtractRevenueCorrectly() {
        cinema.addRevenue(200.0);
        cinema.subtractRevenue(50.0);
        assertEquals(150.0, cinema.getTotalRevenue());
    }
    
    @Test
    @DisplayName("Should not allow negative revenue")
    void shouldNotAllowNegativeRevenue() {
        cinema.addRevenue(100.0);
        cinema.subtractRevenue(150.0);
        assertEquals(0.0, cinema.getTotalRevenue()); // Should be clamped to 0
    }
    
    @Test
    @DisplayName("Should add tickets sold correctly")
    void shouldAddTicketsSoldCorrectly() {
        cinema.addTicketsSold(25);
        assertEquals(25, cinema.getTotalTicketsSold());
        
        cinema.addTicketsSold(15);
        assertEquals(40, cinema.getTotalTicketsSold());
    }
    
    @Test
    @DisplayName("Should subtract tickets sold correctly")
    void shouldSubtractTicketsSoldCorrectly() {
        cinema.addTicketsSold(50);
        cinema.subtractTicketsSold(20);
        assertEquals(30, cinema.getTotalTicketsSold());
    }
    
    @Test
    @DisplayName("Should not allow negative tickets sold")
    void shouldNotAllowNegativeTicketsSold() {
        cinema.addTicketsSold(10);
        cinema.subtractTicketsSold(20);
        assertEquals(0, cinema.getTotalTicketsSold()); // Should be clamped to 0
    }
    
    @Test
    @DisplayName("Should increment bookings correctly")
    void shouldIncrementBookingsCorrectly() {
        cinema.incrementBookings();
        assertEquals(1, cinema.getTotalBookings());
        
        cinema.incrementBookings();
        assertEquals(2, cinema.getTotalBookings());
    }
    
    @Test
    @DisplayName("Should increment cancellations correctly")
    void shouldIncrementCancellationsCorrectly() {
        cinema.incrementCancellations();
        assertEquals(1, cinema.getTotalCancellations());
        
        cinema.incrementCancellations();
        assertEquals(2, cinema.getTotalCancellations());
    }
    
    @Test
    @DisplayName("Should generate correct string representation")
    void shouldGenerateCorrectStringRepresentation() {
        cinema.addRevenue(500.0);
        cinema.addTicketsSold(25);
        cinema.incrementBookings();
        cinema.incrementCancellations();
        
        String toString = cinema.toString();
        assertTrue(toString.contains("Grand Cinema"));
        assertTrue(toString.contains("500.00"));
        assertTrue(toString.contains("25"));
        assertTrue(toString.contains("bookings=1"));
        assertTrue(toString.contains("cancellations=1"));
    }
} 