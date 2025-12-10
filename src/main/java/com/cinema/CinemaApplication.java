package com.cinema;

import com.cinema.exception.CinemaException;
import com.cinema.service.CinemaTicketOrderingSystem;
import com.cinema.model.SystemWideStatistics;

/**
 * Main application class demonstrating the Cinema Ticket Ordering System
 * Includes all test cases from the problem statement
 */
public class CinemaApplication {
    
    public static void main(String[] args) {
        CinemaTicketOrderingSystem system = new CinemaTicketOrderingSystem();
        SystemWideStatistics systemWideStats = new SystemWideStatistics();
        
        System.out.println(" CINEMA TICKET ORDERING SYSTEM DEMO ");
        System.out.println("=" .repeat(50));
        
        try {
            // Test Case 1: Simple Registration and Booking
            System.out.println("\n TEST CASE 1: Simple Registration and Booking");
            System.out.println("-".repeat(45));
            
            String showId1 = system.registerShow("Grand Cinema", "Avengers", "02/05/2025 10:00 AM", 15.0, 30);
            String showId51 = system.registerShow("Grand Cinema", "Avengers", "03/05/2025 10:00 AM", 15.0, 100);
            String bookingResult1 = system.orderTicket("Avengers", "03/05/2025 10:00 AM", 60);
            System.out.println("Booking Result: " + bookingResult1);
            
            system.startShow(showId51);
            system.endShow(showId51);
            system.printSystemStats();
            
            // Update system-wide stats and reset for next test case
            systemWideStats.updateFromCinemas(system.getAllCinemas());
            system.resetSystemStatistics();
            
            // Test Case 2: Error handling - ending show before starting
            System.out.println("\n TEST CASE 2: Error Handling - End Show Before Start");
            System.out.println("-".repeat(50));
            
            String showId2 = system.registerShow("Grand Cinema", "Avengers", "02/05/2025 10:00 AM", 15.0, 100);
            String showId3 = system.registerShow("PVR", "X-Men", "02/05/2025 11:00 AM", 15.0, 100);
            
            String bookingResult2 = system.orderTicket("Avengers", "02/05/2025 10:00 AM", 60);
            System.out.println("Booking Result: " + bookingResult2);
            
            try {
                system.endShow(showId2); // This should throw an error
            } catch (CinemaException e) {
                System.out.println("Error (Expected): " + e.getMessage());
            }
            
            system.startShow(showId2);
            system.endShow(showId2);
            
            // Update system-wide stats and reset for next test case
            systemWideStats.updateFromCinemas(system.getAllCinemas());
            system.resetSystemStatistics();
            
            // Test Case 3: Multiple cinemas with same movie - lowest price selection
            System.out.println("\n TEST CASE 3: Multiple Cinemas - Lowest Price Selection");
            System.out.println("-".repeat(55));
            
            String showId4 = system.registerShow("Grand Cinema", "Avengers", "02/05/2025 10:00 AM", 15.0, 100);
            String showId5 = system.registerShow("PVR", "Avengers", "02/05/2025 10:00 AM", 10.0, 100);
            
            String bookingResult3 = system.orderTicket("Avengers", "02/05/2025 10:00 AM", 60);
            System.out.println("Booking Result: " + bookingResult3);
            
            system.startShow(showId4);
            system.endShow(showId4);
            system.startShow(showId5);
            system.endShow(showId5);
            system.printSystemStats();
            
            // Update system-wide stats and reset for next test case
            systemWideStats.updateFromCinemas(system.getAllCinemas());
            system.resetSystemStatistics();
            
            // Test Case 4: Booking Unavailability
            System.out.println("\n Test Case 4: Booking Unavailability");
            System.out.println("-".repeat(55));
            String showId10 = system.registerShow("Grand Cinema", "Avengers", "02/05/2025 10:00 AM", 15.0, 100);
            String showId11 = system.registerShow("PVR", "Avengers", "02/05/2025 10:00 AM", 10.0, 100);
            
            // First booking - should go to PVR (cheaper)
            String bookingResult8 = system.orderTicket("Avengers", "02/05/2025 10:00 AM", 60);
            System.out.println("Booking 1 (60 tickets): " + bookingResult8);
            
            // Second booking - should go to Grand Cinema (PVR has only 40 seats left)
            String bookingResult9 = system.orderTicket("Avengers", "02/05/2025 10:00 AM", 100);
            System.out.println("Booking 2 (100 tickets): " + bookingResult9);
            
            // Third booking - should fail, no seats available
            String bookingResult10 = system.orderTicket("Avengers", "02/05/2025 10:00 AM", 50);
            System.out.println("Booking 3 (50 tickets): " + bookingResult10);
            
            // Start show and try booking after show starts
            system.startShow(showId11); // Start PVR show
            String bookingResult11 = system.orderTicket("Avengers", "02/05/2025 10:00 AM", 10);
            System.out.println("Booking 4 (after show start): " + bookingResult11);
            
            system.endShow(showId11);
            
            // Update system-wide stats and reset for next test case
            systemWideStats.updateFromCinemas(system.getAllCinemas());
            system.resetSystemStatistics();
            
            // Test Case 5: Revenue Calculation with Refunds
            System.out.println("\n Test Case 5: Revenue Calculation with Refunds");
            System.out.println("-".repeat(55));
            String showId12 = system.registerShow("Grand Cinema", "Avengers", "02/05/2025 10:00 AM", 15.0, 100);
            String showId13 = system.registerShow("PVR", "Avengers", "02/05/2025 10:00 AM", 10.0, 100);
            
            // First booking - should go to PVR (cheaper)
            String bookingResult12 = system.orderTicket("Avengers", "02/05/2025 10:00 AM", 60);
            System.out.println("Booking 1 (60 tickets at PVR): " + bookingResult12);
            
            //system.startShow(showId12);
            
            // Second booking - should go to Grand Cinema
            String bookingResult13 = system.orderTicket("Avengers", "02/05/2025 10:00 AM", 100);
            System.out.println("Booking 2 (100 tickets at Grand Cinema): " + bookingResult13);
            
            // Get booking IDs for cancellation
            String bookingId1 = null;
            String bookingId2 = null;
            
            for (var order : system.getAllOrders().values()) {
                if (order.getShowId().equals(showId13) && order.getNumberOfTickets() == 60) {
                    bookingId1 = order.getOrderId(); // PVR booking
                } else if (order.getShowId().equals(showId12) && order.getNumberOfTickets() == 100) {
                    bookingId2 = order.getOrderId(); // Grand Cinema booking
                }
            }
            
            // Cancel first booking (PVR) - should get 50% refund
            if (bookingId1 != null) {
                String cancellationResult1 = system.cancelOrder(bookingId1);
                System.out.println("Cancellation 1 (PVR booking): " + cancellationResult1);
            }
            
            // Start PVR show (show_id_2 in reference)
            system.startShow(showId13);
            
            // Try to cancel Grand Cinema booking (booking_id_2) - should fail with no refund
            if (bookingId2 != null) {
                String cancellationResult2 = system.cancelOrder(bookingId2);
                System.out.println("Cancellation 2 (after show start): " + cancellationResult2);
            }
            
            system.endShow(showId13);
            system.startShow(showId12);
            system.endShow(showId12);
            system.printSystemStats();
            
            // Update system-wide stats and reset for next test case
            systemWideStats.updateFromCinemas(system.getAllCinemas());
            system.resetSystemStatistics();
            
            // Additional Test Cases
            System.out.println("\n ADDITIONAL TEST CASES");
            System.out.println("-".repeat(25));
            
            // Test Case 4: Booking unavailable (insufficient seats)
            System.out.println("\n Test Case 4: Booking Unavailable (Insufficient Seats)");
            String showId6 = system.registerShow("Multiplex", "Spider-Man", "03/05/2025 02:00 PM", 12.0, 50);
            String bookingResult4 = system.orderTicket("Spider-Man", "03/05/2025 02:00 PM", 60); // More than capacity
            System.out.println("Booking Result: " + bookingResult4);
            
            // Test Case 5: Show already started
            System.out.println("\n Test Case 5: Show Already Started");
            String showId7 = system.registerShow("IMAX", "Batman", "04/05/2025 08:00 PM", 20.0, 80);
            system.startShow(showId7);
            String bookingResult5 = system.orderTicket("Batman", "04/05/2025 08:00 PM", 10);
            System.out.println("Booking Result: " + bookingResult5);
            
            // Test Case 6: Ticket cancellation
            System.out.println("\n Test Case 6: Ticket Cancellation");
            String showId8 = system.registerShow("Plaza", "Wonder Woman", "05/05/2025 06:00 PM", 18.0, 120);
            String bookingResult6 = system.orderTicket("Wonder Woman", "05/05/2025 06:00 PM", 25);
            System.out.println("Booking Result: " + bookingResult6);
            
            // Get order ID for cancellation (in real scenario, this would be provided by user)
            String orderId = system.getAllOrders().values().stream()
                    .filter(order -> order.getMovieName().equals("Wonder Woman"))
                    .findFirst()
                    .map(order -> order.getOrderId())
                    .orElse(null);
            
            if (orderId != null) {
                String cancellationResult = system.cancelOrder(orderId);
                System.out.println("Cancellation Result: " + cancellationResult);
            }
            
            // Test Case 7: Price update
            System.out.println("\n Test Case 7: Price Update");
            String showId9 = system.registerShow("Cineplex", "Thor", "06/05/2025 09:00 PM", 16.0, 100);
            system.updateTicketPrice(showId9, 22.0);
            String bookingResult7 = system.orderTicket("Thor", "06/05/2025 09:00 PM", 15);
            System.out.println("Booking Result: " + bookingResult7);
            
            // Final system statistics for additional test cases
            System.out.println("\n ADDITIONAL TEST CASES STATISTICS");
            system.printSystemStats();
            
            // Update system-wide stats with additional test cases
            systemWideStats.updateFromCinemas(system.getAllCinemas());
            
            // Display system-wide statistics
            systemWideStats.printSystemWideStatistics();
            
        } catch (Exception e) {
            System.err.println(" Unexpected error: " + e.getMessage());
            e.printStackTrace();
        }
        
        System.out.println(" DEMO COMPLETED SUCCESSFULLY! ");
    }
} 