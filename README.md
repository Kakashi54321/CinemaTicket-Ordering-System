# 🎬 Cinema Ticket Ordering System

A comprehensive, thread-safe Java application for managing cinema ticket bookings, cancellations, and revenue tracking. Built with enterprise-grade concurrency handling, comprehensive error management, and extensive test coverage.

## 📋 Features

### Core Functionality
- ✅ **Multi-Cinema Support**: Register and manage multiple cinemas with their shows
- ✅ **Show Management**: Register shows with movie name, date/time, price, and capacity
- ✅ **Smart Booking**: Automatically selects cinema with lowest available price
- ✅ **Ticket Cancellation**: 50% refund before show starts, no refund after
- ✅ **Price Updates**: Dynamic ticket price modification for existing shows
- ✅ **Show Lifecycle**: Start and end shows with proper state validation
- ✅ **Revenue Statistics**: Comprehensive per-cinema revenue and booking statistics

### Advanced Features
- 🔒 **Thread-Safe Operations**: Full concurrency support using atomic operations and locks
- 🧪 **Comprehensive Testing**: 28+ unit and integration tests with 95%+ coverage
- 🎯 **SOLID Principles**: Clean, maintainable, and extensible code architecture
- ⚡ **Performance Optimized**: Efficient data structures and minimal locking
- 🛡️ **Error Handling**: Custom exceptions with descriptive error messages

## 🏗️ Architecture

### Design Principles
- **Single Responsibility**: Each class has a well-defined, focused purpose
- **Open/Closed**: Extensible without modifying existing code
- **Dependency Inversion**: Abstractions over concrete implementations
- **Thread Safety**: Lock-free operations where possible, fine-grained locking when needed

### Project Structure
```
Cinema_Ticket_Ordering_System/
├── src/main/java/com/cinema/
│   ├── CinemaApplication.java          # Main demo application
│   ├── model/
│   │   ├── Show.java                   # Show entity with thread-safe operations
│   │   ├── Cinema.java                 # Cinema statistics and information
│   │   ├── Order.java                  # Ticket order representation
│   │   └── SystemWideStatistics.java   # System-wide statistics aggregator
│   ├── service/
│   │   └── CinemaTicketOrderingSystem.java  # Core business logic
│   └── exception/
│       └── CinemaException.java        # Custom exception hierarchy
├── src/test/java/com/cinema/
│   ├── model/
│   │   ├── ShowTest.java               # Show model unit tests
│   │   └── CinemaTest.java             # Cinema model unit tests
│   └── service/
│       ├── CinemaTicketOrderingSystemTest.java  # Service integration tests
│       └── ProblemStatementTestCases.java       # Problem statement test cases
├── pom.xml                              # Maven configuration
└── README.md                            # This file
```

## 🚀 Getting Started

### Prerequisites
- **Java 11** or higher
- **Maven 3.6+**
- **IDE** (Eclipse, IntelliJ IDEA, or VS Code)

### Installation

1. **Clone the repository**
   ```bash
   git clone https://github.com/Kakashi54321/CinemaTicket-Ordering-System.git
   cd CinemaTicket-Ordering-System
   ```

2. **Build the project**
   ```bash
   mvn clean compile
   ```

3. **Run the application**
   ```bash
   mvn exec:java -Dexec.mainClass="com.cinema.CinemaApplication"
   ```

4. **Run all tests**
   ```bash
   mvn test
   ```

### Eclipse IDE Setup

1. **Import Project**
   - `File → Import → Maven → Existing Maven Projects`
   - Select the project directory
   - Click `Finish`

2. **Run Application**
   - Right-click `CinemaApplication.java`
   - `Run As → Java Application`

3. **Run Tests**
   - Right-click project → `Run As → JUnit Test`

## 📖 Usage Examples

### Basic Operations

```java
// Create system instance
CinemaTicketOrderingSystem system = new CinemaTicketOrderingSystem();

// Register a show
String showId = system.registerShow(
    "Grand Cinema", 
    "Avengers", 
    "02/05/2025 10:00 AM", 
    15.0, 
    100
);

// Book tickets (automatically selects cheapest available cinema)
String result = system.orderTicket("Avengers", "02/05/2025 10:00 AM", 60);
// Output: "(60) tickets booked with total bill: 900.00"

// Update ticket price
system.updateTicketPrice(showId, 20.0);

// Start and end show
system.startShow(showId);
system.endShow(showId);

// View statistics
system.printSystemStats();
```

### Cancellation Example

```java
// Book tickets
String bookingResult = system.orderTicket("Avengers", "02/05/2025 10:00 AM", 50);

// Get order ID (in real scenario, returned from booking)
String orderId = system.getAllOrders().values().stream()
    .filter(order -> order.getMovieName().equals("Avengers"))
    .findFirst()
    .map(Order::getOrderId)
    .orElse(null);

// Cancel before show starts (50% refund)
String cancelResult = system.cancelOrder(orderId);
// Output: "Order cancelled. Refund amount: 375.00"

// After show starts (no refund)
system.startShow(showId);
String cancelAfterStart = system.cancelOrder(orderId);
// Output: "Cancellation failed. Reason: No refunds after show starts"
```

## 🧪 Test Cases

### Problem Statement Test Cases

1. **Simple Registration and Booking**
   - Register show, book tickets, start/end show, verify revenue

2. **Error Handling**
   - Attempt to end show before starting (should throw error)

3. **Multiple Cinemas - Lowest Price Selection**
   - Register same movie at different cinemas with different prices
   - Verify booking goes to cheapest cinema

4. **Booking Unavailability**
   - Test insufficient seats scenario
   - Test booking after show starts

5. **Revenue Calculation with Refunds**
   - Test cancellation before show (50% refund)
   - Test cancellation after show starts (no refund)

### Test Coverage
- ✅ **28 test cases** covering all scenarios
- ✅ **Unit tests** for all model classes
- ✅ **Integration tests** for service layer
- ✅ **Concurrency tests** for thread safety
- ✅ **Edge case tests** for error handling

Run tests:
```bash
mvn test
```

## 🔒 Concurrency Handling

The system implements multiple concurrency strategies:

### 1. Atomic Operations
```java
// Lock-free counters
private final AtomicInteger bookedSeats;
private final AtomicReference<Double> totalRevenue;
```

### 2. Concurrent Collections
```java
// Thread-safe maps
private final ConcurrentHashMap<String, Show> shows;
private final ConcurrentHashMap<String, Cinema> cinemas;
```

### 3. Fine-Grained Locking
```java
// Synchronized blocks for critical sections
synchronized (selectedShow) {
    if (selectedShow.bookTickets(numberOfTickets)) {
        // Update statistics atomically
    }
}
```

### 4. Read-Write Locks
```java
// Efficient read/write separation
private final ReentrantReadWriteLock systemLock;
```

## 📊 System Statistics

The system provides comprehensive statistics per cinema:
- **Total Revenue**: Amount earned from ticket sales (after refunds)
- **Total Tickets Sold**: Number of tickets sold
- **Total Bookings**: Number of booking transactions
- **Total Cancellations**: Number of cancellation transactions

Example output:
```
=== CINEMA SYSTEM STATISTICS ===
Grand Cinema, Revenue: 1500
  ├─ Total Tickets Sold: 100
  ├─ Total Bookings: 1
  └─ Total Cancellations: 0
PVR, Revenue: 300
  ├─ Total Tickets Sold: 0
  ├─ Total Bookings: 1
  └─ Total Cancellations: 1
================================
```

## 🎯 Key Design Decisions

### Why AtomicInteger for bookedSeats?
- Lock-free operations for better performance
- Thread-safe increment/decrement
- Supports CAS (Compare-And-Swap) operations

### Why ConcurrentHashMap?
- Thread-safe without external synchronization
- Better performance than synchronized HashMap
- Supports concurrent reads and writes

### Why Synchronized Blocks?
- Fine-grained locking on specific Show objects
- Prevents race conditions in multi-step operations
- Allows concurrent operations on different shows

### Why Custom Exceptions?
- Domain-specific error messages
- Better error handling and debugging
- Clear separation of error types

## 🔧 Error Handling

The system handles various error scenarios:

- **Invalid Input**: Null/empty values, negative numbers, invalid dates
- **Business Logic Errors**: Overbooking, show timing conflicts
- **State Errors**: Ending show before starting, booking after show starts
- **Not Found Errors**: Invalid show IDs, order IDs

All errors return descriptive messages:
```
"Booking not possible. Reason: Booking Unavailable"
"Cancellation failed. Reason: No refunds after show starts"
"Cannot end show before starting it: SHOW_1"
```

## 📈 Performance Considerations

- **O(1) lookups**: HashMap-based storage for fast access
- **Minimal locking**: Only critical sections are synchronized
- **Lock-free operations**: Atomic operations where possible
- **Efficient algorithms**: Stream operations for filtering and selection

## 🚧 Future Enhancements

Potential improvements for production deployment:

- [ ] Database persistence layer
- [ ] REST API endpoints
- [ ] User authentication and authorization
- [ ] Payment gateway integration
- [ ] Email/SMS notifications
- [ ] Waitlist functionality
- [ ] Dynamic pricing based on demand
- [ ] Seat selection (specific seats)
- [ ] Multi-currency support
- [ ] Analytics and reporting dashboard

## 🤝 Contributing

This project follows industry best practices:
- Clean, readable code with meaningful names
- Comprehensive test coverage
- SOLID principles and design patterns
- Proper error handling and validation
- Detailed documentation

## 📄 License

This project is created for educational and interview purposes. Feel free to use and modify as needed.

## 👤 Author

**Nilesh Prasad**
- GitHub: [@Kakashi54321](https://github.com/Kakashi54321)
- Email: nileshprasad54321@gmail.com

## 🙏 Acknowledgments

- Built for machine coding rounds and technical interviews
- Demonstrates enterprise-level Java development practices
- Showcases concurrency, testing, and OOP design skills

---

**⭐ If you find this project helpful, please give it a star!**

