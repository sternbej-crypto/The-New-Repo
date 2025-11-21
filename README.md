# Cinema Hall Reservation System  
**Project Information**  
**Course:** CS 18000-GLD  
**Institution:** Purdue University  
**Lab Section:** L27  
**Submission Date:** November XX, 2025  
**Team Members:** Juwon Adeyiolu, Jade Driscoll, Jack Sternberg, Matthew Titzer, Jacob Young  
____________________________________________________________________________
## Compilation and Execution Instructions

**Prerequisites**
- Java Development Kit (JDK) version 8 or higher
- JUnit 5 (for unit testing)

**Compilation**
From the project directory, run `javac *.java`

**Execution**
Once compiled, execute the main programs by running the following:
```
java MovieTheaterServer
java MovieTheaterClient
```
____________________________________________________________________________
## Submission Details
**Submitted on November XX, 2025 by [][]**
____________________________________________________________________________
## Detailed Class Descriptions
### MovieTheaterClient.java
**Functionality**
- Program to be run by the client. By default, it connects to localhost:443.
- Connects to a server (running MovieTheaterServer.java), and handles account creation, login, deletion, seat reservations, and payment processing
- All input/output is currently through the terminal. GUI implementation will be added in Phase 3.

**Testing**
- ClientTestCases.java tests various inputs and methods. Private methods are accessed via reflection.

**Relationships**
- Implements MovieTheaterClientInterface.
____________________________________________________________________________
### MovieTheaterServer.java
**Functionality**
- Runs a server on port 443 to be connected to by clients running MovieTheaterClient.
- Returns requested information to the client.

**Testing**
- todo

**Relationships**
- Implements MovieTheaterServerInterface and Runnable. 
____________________________________________________________________________
### Account.java
**Functionality**
- Represents a user profile for authentication and reservation tracking. Stores a username, password, and list of Reservation objects. Provides methods for credential validation and reservation management. Planned serialization will enable persistent storage between sessions.

**Testing**
- Test cases are included in AccountTestCases.java. Manual and automated tests verify correct login behavior and reservation record handling.

**Relationships**
- Implements AccountInterface and Serializable.
- Maintained by AccountDatabase; each Account may contain multiple reservations.
____________________________________________________________________________
### AccountDatabase.java
**Functionality**
- Manages a collection of Account objects and handles all user authentication operations. Provides methods for login validation, account retrieval, creation, and deletion. Supports file I/O for data persistence and object serialization (.ser files). Multiple constructors allow initialization from files or lists.

**Testing**
- Test cases are in AccountDatabaseTestCases.java. JUnit tests cover valid and invalid logins, account deletion, and serialization accuracy.

**Relationships**
- Implements AccountDatabaseInterface and Serializable.
- Is utilized by the server to authenticate users before reservations. Throws AccountNotFoundException for invalid credentials.
____________________________________________________________________________
### CinemaHall.java

**Functionality**
- Models the physical theater layout. It creates a two-dimensional ArrayList of Seat objects (seatsArray) representing rows and columns.
The class generates dynamic row labels (A–Z, AA–ZZ) for large halls, retrieves individual seats via getSeat(String row, int seat), and presents a formatted seating chart through displaySeatingChart(). It also calculates total capacity and provides comparative utilities (e.g., checkIfSameCinemaHall()).

**Testing**
- CinemaHallTestCases.java validates seat retrieval, boundary handling for invalid seats, and accurate seat counts.

**Relationships**
- Serves as the base class for CinemaHallReservations and is referenced by CinemaHallMovieEvent. Implements the TheaterRoom interface and throws SeatNotFoundException for invalid requests.
- Implements TheaterRoom and Serializable.
____________________________________________________________________________
### CinemaHallDriver.java
**TODO: either fill this out or delete if CHD is confirmed obsolete**

**Relationships**
- Implements MainInterface 
____________________________________________________________________________
### CinemaHallMovieEvent.java
**Functionality**
- Represents a single movie showing associated with a CinemaHall. Stores movie title, date, show time, ticket price, and duration. Links scheduling and seating data into one cohesive structure.

**Testing**
- CinemaHallMovieEventTestCases.java tests validate object construction and field access.

**Relationships**
- Implements CinemaHallMovieEventInterface and Serializable.
- References CinemaHallReservations for seat management and is aggregated by CinemaHallMovieSchedule.
____________________________________________________________________________
### CinemaHallMovieSchedule.java

**Functionality**
- Coordinates multiple movie events across different theaters and times. Provides methods to add, search, and retrieve CinemaHallMovieEvent objects using movie name, date, and time. Supports file I/O for schedule persistence.

**Testing**
- CinemaHallMovieScheduleTest.java verifies successful event lookup and proper exception handling for missing entries.

**Relationships**
- Implements CinemaHallMovieScheduleInterface.
- Contains a list of CinemaHallMovieEvent objects and throws CinemaHallEventNotFoundException when searches fail.
____________________________________________________________________________
### CinemaHallReservations.java
**Functionality**
- Extends CinemaHall by adding full reservation management. It tracks available seat counts, books and cancels reservations, and overrides displaySeatingChart() to visualize seat status ([O] available, [X] booked, [L] locked).
Helper methods (reduceSeats(), increaseSeats()) keep seat counts accurate, and validation prevents double booking or canceling non-booked seats.

**Testing**
- CinemaHallReservationsTestCases.java ensures that bookings decrease available seat counts, cancellations restore availability, and all invalid operations raise SeatUnavailableException.

**Relationships**
- Inherits from CinemaHall; used by CinemaHallMovieEvent to manage show-specific reservations.
- Implements CinemaHallReservationsInterface and Serializable.
____________________________________________________________________________
### Payment.java
**Functionality**
- "Handles" payment processing
- Verifies that the card details of are digits, valid length and the expiry is not expired based on the local system's time.
- Does not connect to the internet or external sources to further validate or transact payments.

**Testing**
- PaymentTest.java tests both card number and CVV validation, as well as the expiration date.

**Relationships**
- Implements PaymentInterface
____________________________________________________________________________
### Reservation.java
**Functionality**
- Encapsulates a single reservation record. Each instance links a Seat object with a specific show time and ticket price. Multiple constructors allow creation from direct parameters, string data (from files), or default values. The class parses both single- and double-letter row labels and formats data as row;seatNumber;time;theaterRoomNumber;price.

**Testing**
- ReservationTestCases.java confirms object construction, string parsing accuracy, seat consistency, and inequality between distinct reservations.

**Relationships**
- Implements ReservationInterface.
- Used within the Account class to store user reservations and depends on Seat for seat data retrieval.
____________________________________________________________________________
### Seat.java
**Functionality**
- Defines the core representation of an individual seat in a cinema hall. Each Seat object stores its row label, row index, seat number, and theater room identifier. It maintains Boolean flags for availability (isAvailable) and locked-out status (lockedOut).
The class provides accessor and mutator methods for all attributes and implements SeatInterface. It also includes isSeatEqual() for logical comparison between two seat instances and toString() for a readable textual representation.

**Testing**
- SeatTestCases.java verifies correct initialization, availability toggling, and equality logic. Both default and parameterized constructors are tested to ensure consistent state.

**Relationships**
- Implements SeatInterface and Serializable
- Seat objects are aggregated by CinemaHall to form the seating layout and are referenced by Reservation to link user bookings to physical locations.
____________________________________________________________________________
### Theater.java
**Functionality**
- The Theater class represents an entire theater building, made up of CinemaHalls
- Contains a basic constructor and methods to handle the objects in the array in order to handle/manipulate the Cinema Hall objects in the array.

**Testing**
- TheaterTestCases.java includes tests related to adding, removing, and finding CinemaHalls to the Theater. It also tests writing Theaters to file.

**Relationships**
- Implements TheaterInterface
____________________________________________________________________________
### Exception Classes
All exceptions inherit CustomErrorInterface. All exceptions extend RuntimeException unless otherwise stated.
- **AccountNotFoundException:** Indicates invalid account credentials.
- **CinemaHallEventNotFoundException:** Raised when a requested movie showing is not found.
- **CinemaHallNotFoundException:** Thrown when a CinemaHall is not found/does not exist.
- **InvalidCardDetailsException:** Indicates an invalid card number, invalid CVV, or invalid/expired expiration date.
- **SeatNotFoundException:** Thrown when a non-existent seat is accessed. Extends Exception.
- **SeatUnavailableException:** Thrown for invalid booking or cancellation attempts. Extends Exception.
____________________________________________________________________________
### Phase 1 Functionality Summary
- User account creation, login, and deletion with password protection
- Day and time selection for reservations (up to 7 days ahead)
- Display of available, booked, and locked seats
- Booking and cancellation for different party sizes
- Viewable pricing information per seat type
- Server-side control over seating layouts and operating hours
- Support for variable seating arrangements per event
