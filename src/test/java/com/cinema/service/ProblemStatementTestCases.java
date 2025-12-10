package com.cinema.service;

import com.cinema.exception.CinemaException;
import com.cinema.model.Cinema;
import com.cinema.model.Order;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test cases covering all scenarios from the problem statement
 * These tests match exactly the test cases provided in the requirements
 */
public class ProblemStatementTestCases {
    
    private CinemaTicketOrderingSystem system;
    
    @BeforeEach
    void setUp() {
        system = new CinemaTicketOrderingSystem();
    }
    
    @Test
    @DisplayName("Test Case 1: Simple Registration and Booking")
    void testCase1_SimpleRegistrationAndBooking() {
        System.out.println("\n=== TEST CASE 1: Simple Registration and Booking ===");
        
        // cinema, movie, date time, price, capacity/seats
        String showId = system.registerShow("Grand Cinema", "Avengers", "02/05/2025 10:00 AM", 15.0, 100);
        
        String bookingResult = system.orderTicket("Avengers", "02/05/2025 10:00 AM", 60);
        System.out.println("Booking Result: " + bookingResult);
        assertTrue(bookingResult.contains("(60) tickets booked"));
        assertTrue(bookingResult.contains("900.00")); // 60 * 15.0
        
        try {
            system.startShow(showId);
            system.endShow(showId);
        } catch (CinemaException e) {
            fail("Should not throw exception: " + e.getMessage());
        }
        
        system.printSystemStats();
        
        // Verify output: Grand Cinema, Revenue: 900
        Cinema grandCinema = system.getAllCinemas().get("Grand Cinema");
        assertEquals(900.0, grandCinema.getTotalRevenue(), "Grand Cinema should have revenue of 900");
        assertEquals(60, grandCinema.getTotalTicketsSold(), "Grand Cinema should have sold 60 tickets");
    }
    
    @Test
    @DisplayName("Test Case 2: Ending Show Before Starting")
    void testCase2_EndingShowBeforeStarting() {
        System.out.println("\n=== TEST CASE 2: Ending Show Before Starting ===");
        
        String showId1 = system.registerShow("Grand Cinema", "Avengers", "02/05/2025 10:00 AM", 15.0, 100);
        String showId2 = system.registerShow("PVR", "X-Men", "02/05/2025 11:00 AM", 15.0, 100);
        
        String bookingResult = system.orderTicket("Avengers", "02/05/2025 10:00 AM", 60);
        System.out.println("Booking Result: " + bookingResult);
        assertTrue(bookingResult.contains("(60) tickets booked"));
        
        // Try to end show before starting - should throw error
        CinemaException exception = assertThrows(CinemaException.class, () -> {
            system.endShow(showId1);
        });
        System.out.println("Expected Error: " + exception.getMessage());
        assertTrue(exception.getMessage().contains("Cannot end show before starting"));
        
        // Now start the show - should work
        try {
            system.startShow(showId1);
            System.out.println("Show started successfully after error");
        } catch (CinemaException e) {
            fail("Should be able to start show: " + e.getMessage());
        }
    }
    
    @Test
    @DisplayName("Test Case 3: Cheapest Show Selection")
    void testCase3_CheapestShowSelection() {
        System.out.println("\n=== TEST CASE 3: Cheapest Show Selection ===");
        
        String showId1 = system.registerShow("Grand Cinema", "Avengers", "02/05/2025 10:00 AM", 15.0, 100);
        String showId2 = system.registerShow("PVR", "Avengers", "02/05/2025 10:00 AM", 10.0, 100);
        
        // Should book at PVR (cheaper at 10.0)
        String bookingResult = system.orderTicket("Avengers", "02/05/2025 10:00 AM", 60);
        System.out.println("Booking Result: " + bookingResult);
        assertTrue(bookingResult.contains("(60) tickets booked"));
        assertTrue(bookingResult.contains("600.00")); // 60 * 10.0 (PVR price)
        
        try {
            system.startShow(showId1);
            system.endShow(showId1);
            system.startShow(showId2);
            system.endShow(showId2);
        } catch (CinemaException e) {
            fail("Should not throw exception: " + e.getMessage());
        }
        
        system.printSystemStats();
        
        // Verify output: PVR, Revenue: 600 and Grand Cinema, Revenue: 0
        Cinema pvrCinema = system.getAllCinemas().get("PVR");
        Cinema grandCinema = system.getAllCinemas().get("Grand Cinema");
        
        assertEquals(600.0, pvrCinema.getTotalRevenue(), "PVR should have revenue of 600");
        assertEquals(0.0, grandCinema.getTotalRevenue(), "Grand Cinema should have revenue of 0");
        assertEquals(60, pvrCinema.getTotalTicketsSold(), "PVR should have sold 60 tickets");
        assertEquals(0, grandCinema.getTotalTicketsSold(), "Grand Cinema should have sold 0 tickets");
    }
    
    @Test
    @DisplayName("Test Case 4: Booking Unavailability")
    void testCase4_BookingUnavailability() {
        System.out.println("\n=== TEST CASE 4: Booking Unavailability ===");
        
        String showId1 = system.registerShow("Grand Cinema", "Avengers", "02/05/2025 10:00 AM", 15.0, 100);
        String showId2 = system.registerShow("PVR", "Avengers", "02/05/2025 10:00 AM", 10.0, 100);
        
        // First booking - should go to PVR (cheaper)
        String booking1 = system.orderTicket("Avengers", "02/05/2025 10:00 AM", 60);
        System.out.println("Booking 1: " + booking1);
        assertTrue(booking1.contains("(60) tickets booked"));
        assertTrue(booking1.contains("600.00")); // 60 * 10.0 at PVR
        
        // Second booking - should go to Grand Cinema (PVR has only 40 seats left)
        String booking2 = system.orderTicket("Avengers", "02/05/2025 10:00 AM", 100);
        System.out.println("Booking 2: " + booking2);
        assertTrue(booking2.contains("(100) tickets booked"));
        assertTrue(booking2.contains("1500.00")); // 100 * 15.0 at Grand Cinema
        
        // Third booking - should fail, no seats available
        String booking3 = system.orderTicket("Avengers", "02/05/2025 10:00 AM", 50);
        System.out.println("Booking 3: " + booking3);
        assertTrue(booking3.contains("Booking not possible"));
        assertTrue(booking3.contains("Booking Unavailable"));
        
        try {
            system.startShow(showId2);
        } catch (CinemaException e) {
            fail("Should be able to start show: " + e.getMessage());
        }
        
        // Fourth booking - should fail, show started
        String booking4 = system.orderTicket("Avengers", "02/05/2025 10:00 AM", 10);
        System.out.println("Booking 4: " + booking4);
        assertTrue(booking4.contains("Booking not possible"));
        assertTrue(booking4.contains("Show Already Started"));
        
        try {
            system.endShow(showId2);
        } catch (CinemaException e) {
            fail("Should be able to end show: " + e.getMessage());
        }
        
        // Verify final state
        Cinema pvrCinema = system.getAllCinemas().get("PVR");
        Cinema grandCinema = system.getAllCinemas().get("Grand Cinema");
        
        assertEquals(600.0, pvrCinema.getTotalRevenue(), "PVR should have revenue of 600");
        assertEquals(1500.0, grandCinema.getTotalRevenue(), "Grand Cinema should have revenue of 1500");
    }
    
    @Test
    @DisplayName("Test Case 5: Revenue Calculation with Refunds")
    void testCase5_RevenueCalculationWithRefunds() {
        System.out.println("\n=== TEST CASE 5: Revenue Calculation with Refunds ===");
        
        String showId1 = system.registerShow("Grand Cinema", "Avengers", "02/05/2025 10:00 AM", 15.0, 100);
        String showId2 = system.registerShow("PVR", "Avengers", "02/05/2025 10:00 AM", 10.0, 100);
        
        // First booking - should go to PVR (cheaper)
        String booking1Result = system.orderTicket("Avengers", "02/05/2025 10:00 AM", 60);
        System.out.println("Booking 1: " + booking1Result);
        assertTrue(booking1Result.contains("(60) tickets booked"));
        assertTrue(booking1Result.contains("600.00")); // 60 * 10.0 at PVR
        
        // Second booking - should go to Grand Cinema
        String booking2Result = system.orderTicket("Avengers", "02/05/2025 10:00 AM", 100);
        System.out.println("Booking 2: " + booking2Result);
        assertTrue(booking2Result.contains("(100) tickets booked"));
        assertTrue(booking2Result.contains("1500.00")); // 100 * 15.0 at Grand Cinema
        
        // Get booking IDs for cancellation
        String bookingId1 = null;
        String bookingId2 = null;
        
        for (Order order : system.getAllOrders().values()) {
            if (order.getShowId().equals(showId2) && order.getNumberOfTickets() == 60) {
                bookingId1 = order.getOrderId(); // PVR booking
            } else if (order.getShowId().equals(showId1) && order.getNumberOfTickets() == 100) {
                bookingId2 = order.getOrderId(); // Grand Cinema booking
            }
        }
        
        assertNotNull(bookingId1, "Should find PVR booking ID");
        assertNotNull(bookingId2, "Should find Grand Cinema booking ID");
        
        // Cancel first booking (PVR) - should get 50% refund
        String cancellation1 = system.cancelOrder(bookingId1);
        System.out.println("Cancellation 1: " + cancellation1);
        assertTrue(cancellation1.contains("Order cancelled"));
        assertTrue(cancellation1.contains("300.00")); // 50% of 600
        
        try {
            system.startShow(showId2);
        } catch (CinemaException e) {
            fail("Should be able to start show: " + e.getMessage());
        }
        
        // Try to cancel second booking after show started - should get no refund
        String cancellation2 = system.cancelOrder(bookingId2);
        System.out.println("Cancellation 2: " + cancellation2);
        assertTrue(cancellation2.contains("Cancellation failed") || 
                  cancellation2.contains("No refunds after show starts")); // Should fail after show starts
        
        try {
            system.endShow(showId2);
            system.startShow(showId1);
            system.endShow(showId1);
        } catch (CinemaException e) {
            fail("Should be able to manage shows: " + e.getMessage());
        }
        
        system.printSystemStats();
        
        // Verify final revenues
        Cinema pvrCinema = system.getAllCinemas().get("PVR");
        Cinema grandCinema = system.getAllCinemas().get("Grand Cinema");
        
        // PVR: 600 (initial) - 300 (refund) = 300
        assertEquals(300.0, pvrCinema.getTotalRevenue(), "PVR should have revenue of 300 after refund");
        
        // Grand Cinema: No refund allowed after show starts, so keeps full amount
        // So: 1500 (initial) - 0 (no refund) = 1500
        assertEquals(1500.0, grandCinema.getTotalRevenue(), "Grand Cinema should have revenue of 1500 (no refund after show starts)");
        
        System.out.println("Final verification:");
        System.out.println("PVR Revenue: " + pvrCinema.getTotalRevenue());
        System.out.println("Grand Cinema Revenue: " + grandCinema.getTotalRevenue());
    }
    
    @Test
    @DisplayName("Comprehensive Integration Test - All Scenarios Combined")
    void comprehensiveIntegrationTest() {
        System.out.println("\n=== COMPREHENSIVE INTEGRATION TEST ===");
        
        // Test all scenarios in sequence to ensure system consistency
        
        // Setup multiple cinemas and shows
        String show1 = system.registerShow("Cinema A", "Movie1", "01/06/2025 02:00 PM", 12.0, 80);
        String show2 = system.registerShow("Cinema B", "Movie1", "01/06/2025 02:00 PM", 10.0, 60);
        String show3 = system.registerShow("Cinema C", "Movie2", "01/06/2025 04:00 PM", 18.0, 120);
        
        // Test lowest price selection
        String booking1 = system.orderTicket("Movie1", "01/06/2025 02:00 PM", 30);
        assertTrue(booking1.contains("300.00")); // Should book at Cinema B (cheaper)
        
        // Test capacity limits - Cinema B has 30 seats left, but we're trying to book 40
        // The system should book all 40 at Cinema A since Cinema B doesn't have enough capacity
        String booking2 = system.orderTicket("Movie1", "01/06/2025 02:00 PM", 40);
        assertTrue(booking2.contains("480.00")); // 40 * 12.0 at Cinema A
        
        // Test unavailability
        String booking3 = system.orderTicket("Movie1", "01/06/2025 02:00 PM", 50);
        assertTrue(booking3.contains("Booking not possible"));
        
        // Test show lifecycle
        try {
            system.startShow(show1);
            system.startShow(show2);
            
            // Test booking after show starts
            String booking4 = system.orderTicket("Movie1", "01/06/2025 02:00 PM", 5);
            assertTrue(booking4.contains("Show Already Started"));
            
            system.endShow(show1);
            system.endShow(show2);
        } catch (CinemaException e) {
            fail("Show lifecycle should work: " + e.getMessage());
        }
        
        // Verify final statistics
        system.printSystemStats();
        
        Cinema cinemaA = system.getAllCinemas().get("Cinema A");
        Cinema cinemaB = system.getAllCinemas().get("Cinema B");
        Cinema cinemaC = system.getAllCinemas().get("Cinema C");
        
        assertEquals(480.0, cinemaA.getTotalRevenue()); // 40 tickets * 12.0
        assertEquals(300.0, cinemaB.getTotalRevenue()); // 30 tickets * 10.0
        assertEquals(0.0, cinemaC.getTotalRevenue());   // No bookings
        
        System.out.println("✅ All integration test scenarios passed!");
    }
} 