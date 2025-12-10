package com.cinema.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for Show model class
 */
public class ShowTest {
    
    private Show show;
    private LocalDateTime showDateTime;
    
    @BeforeEach
    void setUp() {
        showDateTime = LocalDateTime.of(2025, 5, 2, 10, 0);
        show = new Show("SHOW_1", "Grand Cinema", "Avengers", showDateTime, 15.0, 100);
    }
    
    @Test
    @DisplayName("Should create show with correct properties")
    void shouldCreateShowWithCorrectProperties() {
        assertEquals("SHOW_1", show.getShowId());
        assertEquals("Grand Cinema", show.getCinemaName());
        assertEquals("Avengers", show.getMovieName());
        assertEquals(showDateTime, show.getShowDateTime());
        assertEquals(15.0, show.getTicketPrice());
        assertEquals(100, show.getTotalCapacity());
        assertEquals(0, show.getBookedSeats());
        assertEquals(100, show.getAvailableSeats());
        assertFalse(show.isStarted());
        assertFalse(show.isEnded());
    }
    
    @Test
    @DisplayName("Should update ticket price correctly")
    void shouldUpdateTicketPriceCorrectly() {
        show.setTicketPrice(20.0);
        assertEquals(20.0, show.getTicketPrice());
    }
    
    @Test
    @DisplayName("Should start and end show correctly")
    void shouldStartAndEndShowCorrectly() {
        show.startShow();
        assertTrue(show.isStarted());
        assertFalse(show.isEnded());
        
        show.endShow();
        assertTrue(show.isStarted());
        assertTrue(show.isEnded());
    }
    
    @Test
    @DisplayName("Should book tickets correctly")
    void shouldBookTicketsCorrectly() {
        boolean result = show.bookTickets(50);
        assertTrue(result);
        assertEquals(50, show.getBookedSeats());
        assertEquals(50, show.getAvailableSeats());
    }
    
    @Test
    @DisplayName("Should not allow overbooking")
    void shouldNotAllowOverbooking() {
        show.bookTickets(80);
        boolean result = show.bookTickets(30); // Total would be 110, exceeding capacity of 100
        assertFalse(result);
        assertEquals(80, show.getBookedSeats()); // Should remain at 80
    }
    
    @Test
    @DisplayName("Should cancel tickets correctly")
    void shouldCancelTicketsCorrectly() {
        show.bookTickets(60);
        boolean result = show.cancelTickets(20);
        assertTrue(result);
        assertEquals(40, show.getBookedSeats());
        assertEquals(60, show.getAvailableSeats());
    }
    
    @Test
    @DisplayName("Should not cancel more tickets than booked")
    void shouldNotCancelMoreTicketsThanBooked() {
        show.bookTickets(30);
        boolean result = show.cancelTickets(50);
        assertFalse(result);
        assertEquals(30, show.getBookedSeats()); // Should remain unchanged
    }
    
    @Test
    @DisplayName("Should format date time correctly")
    void shouldFormatDateTimeCorrectly() {
        String formattedDateTime = show.getFormattedDateTime();
        assertEquals("02/05/2025 10:00 AM", formattedDateTime);
    }
    
    @Test
    @DisplayName("Should generate correct string representation")
    void shouldGenerateCorrectStringRepresentation() {
        String toString = show.toString();
        assertTrue(toString.contains("SHOW_1"));
        assertTrue(toString.contains("Grand Cinema"));
        assertTrue(toString.contains("Avengers"));
        assertTrue(toString.contains("15.0"));
        assertTrue(toString.contains("100"));
    }
} 