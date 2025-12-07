# Cinema Hall Reservation System  
**Project Information**  
**Course:** CS 18000-GLD  
**Institution:** Purdue University  
**Lab Section:** L27  
**Submission Date:** December 7, 2025  
**Team Members:** Juwon Adeyiolu, Jade Driscoll, Jack Sternberg, Matthew Titzer, Jacob Young
___
## Compilation and Execution Instructions

**Prerequisites**
- Java Development Kit (JDK) version 8 or higher
- JUnit 5 (for unit testing)

**Compilation**  
From the project directory, run `javac *.java`

**Execution**  
Once compiled, to open up the server and a client, run
```
java MovieTheaterServer
java MovieTheaterClient
```
Repeat the second line as needed to open more clients.  

**Admin Login**  
In order to access admin menu:  
- After running the server, type "yes"/"y" when prompted to access the admin login. 
- Login using an account created on a client. This can be done using an account created on the client side or any login included in accounts.txt. (If you do not have an account or accounts.txt is blank, skip the admin menu and create an account on the client side, then restart the server and login with that account.)
- If this is the first time accessing the admin menu, type "yes" when prompted to perform first-time setup. Type in the theater name.
- Type in the number of the option you want to access. Follow prompts as needed.
- After you are done, type "7" to exit. The server will automatically open up for clients to access afterwards.

**Test Details**  
You can test the functionality by adding CinemaHalls and events via the admin menu, and then booking seats on the client side.
___
## Submission Details
Submitted on December 7, 2025 by Jade Driscoll  
**Authors:**  
Juwon Adeyiolu  
Jade Driscoll  
Jack Sternberg  
Matthew Titzer  
Jacob Young
___
## Detailed Class Descriptions
### MovieTheaterClient.java
**Functionality**
- Client-side main movie theater reservations to be run by clients.
- Includes fully-developed Swing GUIs for user input.
- Handles account creation, login, deletion, seat reservations, and payment processing.  

**Testing**
- ClientTestCases.java tests various inputs, methods, and console outputs via reflection.
- Connection to server tested manually.
- Swing GUIs tested manually.  

**Relationships**
- Implements MovieTheaterClientInterface
- Connects to MovieTheaterServer.java @ localhost:4443
___
### MovieTheaterServer.java
**Functionality**
- Server-side program to be run by a server
- Opens up a connection at port 4443 and creates threads for each connected socket.
- Allows access to "admin menu" to perform first-time setup and change various settings related to the theater.
- Admin menu uses console input.

**Testing**
- ServerTestCases.java contains tests for receiving and processing simple inputs that would be sent by clients.
- Much of the testing related to communicating with clients has been done manually.
- Functionality with multiple clients connected tested manually.
- - Note about running the ServerTestCases: Do not run the ServerTestCases if the MovieTheaterServerClass is running or run the MovieTheaterServer class if the ServerTestCases is currently running. Doing so will result in a binding error.

**Relationships**
- Implements MovieTheaterServerInterface and Runnable
- Receives, analyzes, and sends inputs to and from MovieTheaterServer.java
___
### Account.java
**Functionality**
- Represents a user profile for authentication and reservation tracking. 
- Stores a username, password, and list of Reservation objects. 
- Provides methods for credential validation and reservation management. 
- Serialization enables persistent storage between sessions.  

**Testing**
- AccountTestCases.java as well as manual testing verifies correct login behavior and reservation record handling. 

**Relationships**
- Implements AccountInterface and Serializable.
- Maintained by AccountDatabase; each Account may contain multiple reservations.
___
### AccountDatabase.java
**Functionality**
- Manages a collection of Account objects and handles all user authentication operations. 
- Provides methods for login validation, account retrieval, creation, and deletion. 
- Supports file I/O for data persistence and object serialization (.ser files). 
- Multiple constructors allow initialization from files or lists.  

**Testing**
- AccountDatabaseTestCases.java covers valid and invalid logins, account deletion, and serialization accuracy.  

**Relationships**
- Implements AccountDatabaseInterface and Serializable.
- Utilized by the server to authenticate users before reservations. 
- Throws AccountNotFoundException for invalid credentials.
___
### CinemaHall.java
**Functionality**
- Models the physical theater layout. It creates a two-dimensional ArrayList of Seat objects (seatsArray) representing rows and columns. 
- The class generates dynamic row labels (A–Z, AA–ZZ) for large halls, retrieves individual seats via getSeat(String row, int seat), and presents a formatted seating chart through displaySeatingChart(). 
- It also calculates total capacity and provides comparative utilities (e.g., checkIfSameCinemaHall()).  

**Testing**
- CinemaHallTestCases.java validates seat retrieval, boundary handling for invalid seats, and accurate seat counts.  

**Relationships**
- Implements TheaterRoom and Serializable interface.
- Serves as the base class for CinemaHallReservations and is referenced by CinemaHallMovieEvent.
- Throws SeatNotFoundException for invalid requests.
___
### CinemaHallMovieEvent.java
**Functionality**
- Represents a single movie showing associated with a CinemaHall. 
- Stores movie title, date, show time, ticket price, and duration. 
- Links scheduling and seating data into one cohesive structure.

**Testing**
- CinemaHallMovieEventTestCases validate object construction and field access.

**Relationships**
- Implements CinemaHallMovieEventInterface and Serializable.
- References CinemaHallReservations for seat management and is aggregated by CinemaHallMovieSchedule.
___
### CinemaHallMovieSchedule.java
**Functionality**
- Coordinates multiple movie events across different theaters and times. 
- Provides methods to add, search, and retrieve CinemaHallMovieEvent objects using movie name, date, and time. 
- Supports file I/O for schedule persistence.

**Testing**
- CinemaHallMovieScheduleTest.java verifies successful event lookup and proper exception handling for missing entries.

**Relationships**
- Implements CinemaHallMovieScheduleInterface.
- Contains a list of CinemaHallMovieEvent objects
- Throws CinemaHallEventNotFoundException when searches fail.
___
### CinemaHallReservations.java
**Functionality**
- Extends CinemaHall by adding full reservation management. 
- Tracks available seat counts, books and cancels reservations, and overrides displaySeatingChart() to visualize seat status ([O] available, [X] booked, [L] locked).
- Helper methods (reduceSeats(), increaseSeats()) keep seat counts accurate, and validation prevents double booking or canceling non-booked seats.

**Testing**
- CinemaHallReservationsTestCases.java ensures that bookings decrease available seat counts, cancellations restore availability, and all invalid operations raise SeatUnavailableException.

**Relationships**
- Inherits from CinemaHall.
- Implements CinemaHallReservationsInterface and Serializable.
- Used by CinemaHallMovieEvent to manage show-specific reservations. Implements CinemaHallReservationsInterface.
___
### Payment.java
**Functionality**
- "Handles" payment processing.
- Fieldless class which verifies that the card details of are digits, valid length and the expiry is not expired based on the local system's time.

**Testing**
- PaymentTest.java tests valid and invalid inputs of the card number, CVV, and expiration dates.

**Relationships**
- Implements PaymentInterface.
- Used by MovieTheaterServer to verify user input is valid.
- Throws InvalidCardDetailsException if any field is of an incorrect format or if card is expired.
___
### Reservation.java
**Functionality**
- Encapsulates a single reservation record. 
- Each instance links a Seat object with a specific showtime and ticket price. 
- Multiple constructors allow creation from direct parameters, string data (from files), or default values. 
- The class parses both single- and double-letter row labels and formats data as row;seatNumber;time;theaterRoomNumber;price.

**Testing**
- ReservationTestCases.java confirms object construction, string parsing accuracy, seat consistency, and inequality between distinct reservations.

**Relationships**
- Implements ReservationInterface and Serializable.
- Used within the Account class to store user reservations and depends on Seat for seat data retrieval. Implements ReservationInterface.
___
### Seat.java
**Functionality**
- Defines the core representation of an individual seat in a cinema hall. 
- Each Seat object stores its row label, row index, seat number, and theater room identifier. 
- It maintains Boolean flags for availability (isAvailable) and locked-out status (lockedOut).
- The class provides accessor and mutator methods for all attributes and implements SeatInterface. 
- It also includes isSeatEqual() for logical comparison between two seat instances and toString() for a readable textual representation.  

**Testing**
- SeatTestCases.java verifies correct initialization, availability toggling, and equality logic. 
- Both default and parameterized constructors are tested to ensure consistent state.  

**Relationships**
- Implements SeatInterface and Serializable.
- Seat objects are aggregated by CinemaHall to form the seating layout and are referenced by Reservation to link user bookings to physical locations.
___
### Theater.java
**Functionality**
- The Theater class represents an entire theater, made of individual CinemaHalls.
- The class which implements a basic constructor and methods to handle the objects in the array in order to handle/manipulate the Cinema Hall objects in the array.  

**Testing**
- TheaterTestCases.java includes testing to add, remove, and find CinemaHalls, and writing CinemaHalls to file.  

**Relationships**
- Implements TheaterInterface.
- Used by other classes to track, differentiate, and modify CinemaHalls.
___
### Exception Classes
All Exceptions implement CustomErrorInterface.
- **AccountNotFoundException:** Thrown when an account has invalid credentials. Extends RuntimeException.
- **CinemaHallEventNotFoundException:** Thrown when a requested movie showing is not found. Extends RuntimeException.
- **CinemaHallNotFoundException:** Thrown when a non-existent CinemaHall is accessed. Extends RuntimeException.
- **InvalidCardDetailsException:** Thrown when any payment field is invalid or a card is expired. Extends RuntimeException.
- **SeatNotFoundException:** Thrown when a non-existent seat is accessed. Extends Exception.
- **SeatUnavailableException:** Thrown for invalid booking or cancellation attempts. Extends Exception.
___
### Phase 3 Functionality Summary
- Swing GUIs to handle client input and output. (Server-side administration features still use the console.)
- Client sends and receives information with Server.
- Server opens up on port 4443 and accepts multiple Sockets as needed.
- User account creation, login, and deletion with password protection
- Day and time selection for reservations (up to 7 days ahead)
- Display of available, booked, and locked seats
- Booking and cancellation for different party sizes
- Viewable pricing information per seat type
- Server-side control over seating layouts and operating hours
- Support for variable seating arrangements per event
