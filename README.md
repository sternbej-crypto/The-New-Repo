# Cinema Hall Reservation System  
**Project Information**  
**Course:** CS 18000  
**Institution:** Purdue University  
**Lab Section:** L27  
**Submission Date:** November 10, 2025  
**Team Members:** Jacob Young, Jade Driscoll, Matthew Titzer, Juwon Adeyiolu, Jack Sternberg  
____________________________________________________________________________
## Compilation and Execution Instructions

**Prerequisites**
- Java Development Kit (JDK) version 8 or higher
- JUnit 5 (for unit testing)

**Compilation**
From the project directory, run:
javac *.java

**Execution**
Once compiled, execute the main program:
Java [MainClassName]

Replace [MainClassName] with the program’s entry point once implemented.
____________________________________________________________________________
## Submission Details
Jacob Young
Jade Driscoll
Matthew Titzer
Juwon Adeyiolu
Jack Sternberg
____________________________________________________________________________
## Detailed Class Descriptions
### Seat.java
Functionality
- Defines the core representation of an individual seat in a cinema hall. Each Seat object stores its row label, row index, seat number, and theater room identifier. It maintains Boolean flags for availability (isAvailable) and locked-out status (lockedOut).
The class provides accessor and mutator methods for all attributes and implements SeatInterface. It also includes isSeatEqual() for logical comparison between two seat instances and toString() for a readable textual representation.
Testing
- SeatTestCases.java verifies correct initialization, availability toggling, and equality logic. Both default and parameterized constructors are tested to ensure consistent state.
Relationships
- Seat objects are aggregated by CinemaHall to form the seating layout and are referenced by Reservation to link user bookings to physical locations.
____________________________________________________________________________
### CinemaHall.java
Functionality
- Models the physical theater layout. It creates a two-dimensional ArrayList of Seat objects (seatsArray) representing rows and columns.
The class generates dynamic row labels (A–Z, AA–ZZ) for large halls, retrieves individual seats via getSeat(String row, int seat), and presents a formatted seating chart through displaySeatingChart(). It also calculates total capacity and provides comparative utilities (e.g., checkIfSameCinemaHall()).
Testing
- CinemaHallTestCases.java validates seat retrieval, boundary handling for invalid seats, and accurate seat counts.
Relationships
- Serves as the base class for CinemaHallReservations and is referenced by CinemaHallMovieEvent. Implements the TheaterRoom interface and throws SeatNotFoundException for invalid requests.
____________________________________________________________________________
### CinemaHallReservations.java
Functionality
- Extends CinemaHall by adding full reservation management. It tracks available seat counts, books and cancels reservations, and overrides displaySeatingChart() to visualize seat status ([O] available, [X] booked, [L] locked).
Helper methods (reduceSeats(), increaseSeats()) keep seat counts accurate, and validation prevents double booking or canceling non-booked seats.
Testing
- CinemaHallReservationsTestCases.java ensures that bookings decrease available seat counts, cancellations restore availability, and all invalid operations raise SeatUnavailableException.
Relationships
- Inherits from CinemaHall; used by CinemaHallMovieEvent to manage show-specific reservations. Implements CinemaHallReservationsInterface.
____________________________________________________________________________
### Reservation.java
Functionality
- Encapsulates a single reservation record. Each instance links a Seat object with a specific show time and ticket price. Multiple constructors allow creation from direct parameters, string data (from files), or default values. The class parses both single- and double-letter row labels and formats data as row;seatNumber;time;theaterRoomNumber;price.
Testing
- ReservationTestCases.java confirms object construction, string parsing accuracy, seat consistency, and inequality between distinct reservations.
Relationships
- Used within the Account class to store user reservations and depends on Seat for seat data retrieval. Implements ReservationInterface.
____________________________________________________________________________
### Account.java
Functionality
- Represents a user profile for authentication and reservation tracking. Stores a username, password, and list of Reservation objects. Provides methods for credential validation and reservation management. Planned serialization will enable persistent storage between sessions.
Testing
- Manual and automated tests verify correct login behavior and reservation record handling.
Relationships
- Maintained by AccountDatabase; each Account may contain multiple reservations.
____________________________________________________________________________
### AccountDatabase.java
Functionality
- Manages a collection of Account objects and handles all user authentication operations. Provides methods for login validation, account retrieval, creation, and deletion. Supports file I/O for data persistence and object serialization (.ser files). Multiple constructors allow initialization from files or lists.
Testing
- Planned JUnit tests cover valid and invalid logins, account deletion, and serialization accuracy.
Relationships
- Implements AccountDatabaseInterface and is utilized by the server to authenticate users before reservations. Throws AccountNotFoundException for invalid credentials.
____________________________________________________________________________
### CinemaHallMovieEvent.java
Functionality
- Represents a single movie showing associated with a CinemaHall. Stores movie title, date, show time, ticket price, and duration. Links scheduling and seating data into one cohesive structure.
Testing
- Preliminary tests validate object construction and field access.
Relationships
- References CinemaHallReservations for seat management and is aggregated by CinemaHallMovieSchedule.
____________________________________________________________________________
### CinemaHallMovieSchedule.java
Functionality
- Coordinates multiple movie events across different theaters and times. Provides methods to add, search, and retrieve CinemaHallMovieEvent objects using movie name, date, and time. Supports file I/O for schedule persistence.
Testing
- CinemaHallMovieScheduleTest.java verifies successful event lookup and proper exception handling for missing entries.
Relationships
- Contains a list of CinemaHallMovieEvent objects and throws CinemaHallEventNotFoundException when searches fail.
____________________________________________________________________________
### Exception Classes
- SeatNotFoundException: Thrown when a non-existent seat is accessed.
- SeatUnavailableException: Thrown for invalid booking or cancellation attempts.
- AccountNotFoundException: Indicates invalid account credentials.
- CinemaHallEventNotFoundException: Raised when a requested movie showing is not found.
____________________________________________________________________________
### Phase 1 Functionality Summary
- User account creation, login, and deletion with password protection
- Day and time selection for reservations (up to 7 days ahead)
- Display of available, booked, and locked seats
- Booking and cancellation for different party sizes
- Viewable pricing information per seat type
- Server-side control over seating layouts and operating hours
- Support for variable seating arrangements per event
