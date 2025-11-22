import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;


/**
 * CS 18000 Group Project -- CinemaHallMovieEvent class
 *
 * Each CinemaHallMovieEvent object represents one Cinema Hall movie screening
 *
 * The CinemaHallMovieEvent class contains attributes such as the CinemaHall it is taking place in, however it uses
 * a subclass of cinemaHall(cinemaHallReservations) which has additional methods to keep track of which seats are
 * reserved and available. It also has values of movie length, available seats, start times, end times and the date.
 * It has a reserveSeats method to reserve seats in the cinemaHallReservations class. It will throw oen of two errors
 * depending on the type of error which occurs
 *
 * @author Jacob Young & Jade Driscoll, L27
 *
 * @version November 8, 2025
 *
 */



public class CinemaHallMovieEvent implements CinemaHallMovieEventInterface, Serializable {
    protected CinemaHallReservations cinemaHallReservations; // CinemaHall object to represent the
    // cinemaObject that the movie is taking place in
    // Need to implement a Event time
    protected int movieLength; // integer represents the length of the movie(minutes)end
    protected int availableSeats; // integer represents the amount of unbooked seats in the event
    protected int totalSeats;

    protected String startTime; // String value which represents the time the movie starts
    protected String endTime; // String value which represents the time the movie ends
    protected String date; // String value which represents the date
    protected String movieName; // String value which represents the name of the movie being played
    protected double baseTicketPrice; // double value which represents the base ticket price for the movie event
    protected double currentTicketPrice; // double value which represents the current ticket price for the movie event
    protected int theaterNumber; // integer value which represents the theater room number

    /**
     * CinemaHallMovieEvent constructor. It creates a CinemaHallMovieEvent object.
     * @param cinemaHall cinemaHall object of where the event takes place
     * @param movieLength integer representation of the length of the movie(minutes)
     */

    public CinemaHallMovieEvent(CinemaHall cinemaHall, int movieLength, String startTime,
                                String date, String movieName, double baseTicketPrice) {
        int theaterNumber = cinemaHall.getTheaterRoomNumber();
        int theaterRows = cinemaHall.getTotalRows();
        int theaterSeatsPerRow = cinemaHall.getSeatsPerRow();
        this.theaterNumber = theaterNumber;


        this.cinemaHallReservations = new CinemaHallReservations(theaterNumber, theaterRows, theaterSeatsPerRow);
        this.availableSeats = cinemaHall.getTotalSeats();
        this.movieLength = movieLength;
        this.startTime = startTime;
        this.date = date;
        this.movieName = movieName;
        this.baseTicketPrice = baseTicketPrice;
        this.endTime = endTimeCalculator();
        this.currentTicketPrice = baseTicketPrice;
        this.totalSeats = cinemaHall.getTotalSeats();
    }

    /**
     * Method which calculates the end time from the startTime string the the movieLength(in minutes)
     * Ex. A movie with a length of 90 minutes with a startTime of 11:30 should end at 12:00
     * Ex. A movie with a length of 85 minutes with a start time of 12:00 ends at 13:25
     *
     * @return String the end time of the movie in HH:mm format
     */

    public String endTimeCalculator() {

        String[] timeParts = startTime.split(":");
        int startHour = Integer.parseInt(timeParts[0]);
        int startMinute = Integer.parseInt(timeParts[1]);

        // Add the movie length to the start time in minutes
        int totalMinutes = startHour * 60 + startMinute + movieLength;

        // Calculate the end hour and minute
        int endHour = totalMinutes / 60;
        int endMinute = totalMinutes % 60;

        // Adjust the hour if it exceeds 23 (wrap around for 24-hour format)
        endHour = endHour % 24;

        // Return the end time in HH:mm format
        return String.format("%02d:%02d", endHour, endMinute);
    }

    /**
     * @param startTime   represents the start time of the movie
     * @param movieLength represents the length of the movie in minutes
     * @return
     */
    @Override
    public String endTimeCalculator(String startTime, int movieLength) {
        return "";
    }

    /**
     * Simple getter method to get the CinemaHallResevations object
     * @return CinemaHallResevations object
     */

    public CinemaHallReservations getCinemaHallReservations() {
        return cinemaHallReservations;
    }

    /**
     * Simple getter method to get the current amount of unreserved seats
     * @return integer represents the amount of unbooked seats
     */

    public int getAvailableSeats() {
        return cinemaHallReservations.getAvailableSeats();
    }

    /**
     * Simple getter method which returns the movie length(in minutes)
     * @return integer value which represents the length of the movie in minutes
     */

    public int getMovieLength() {
        return movieLength;
    }

    /**
     * simple getter method which returns the start time of the movie event
     * @return String value represents when the movie starts
     */

    public String getStartTime() {
        return startTime;
    }

    /**
     * Simple getter method which returns the date of the movie
     * @return String value which represents the date the movie event occurs at
     */

    public String getDate() {
        return date;
    }

    /**
     * Method reserves a seat in the cinemaHallReservations field and returns the Seat which was reserved if it is
     * successful
     * @param row row of the Seat
     * @param seatNumber number of the seat
     * @return Seat object which was successfully reserved
     * @throws SeatNotFoundException Seat was not found/did not exist
     * @throws SeatUnavailableException Seat was already reserved and could not be booked
     */

    public synchronized Seat seatReserver(String row, int seatNumber) throws SeatNotFoundException,
            SeatUnavailableException {
        cinemaHallReservations.bookSeats(row, seatNumber);
        availableSeats = cinemaHallReservations.getAvailableSeats();
        return cinemaHallReservations.getSeat(row, seatNumber);
    }

    /**
     * Method cancels a seat reservation in the cinemaHallReservations field
     * @param row row of the Seat
     * @param seatNumber number of the seat
     * @throws SeatNotFoundException Seat was not found/did not exist
     * @throws SeatUnavailableException Seat was not reserved and could not be cancelled
     */

    public synchronized void seatCancellation(String row, int seatNumber) throws SeatNotFoundException,
            SeatUnavailableException {
        cinemaHallReservations.cancelBooking(row, seatNumber);
        availableSeats = cinemaHallReservations.getAvailableSeats();
    }


    /**
     * Method to lock a seat in a cinemaHall to prevent users from booking it
     * @param row row of the seat to lock
     * @param seatNumber seat number of the seat to lock
     * @throws SeatNotFoundException Error thrown if the seat to lock does not exist.
     */


    public void seatLock(String row, int seatNumber) throws SeatNotFoundException, SeatUnavailableException {
        Seat lockSeat = cinemaHallReservations.getSeat(row, seatNumber);

        if (lockSeat.isLockedOut()) {
            throw new SeatUnavailableException("Seat unavailable to lock! Seat is already locked!");
        }

        cinemaHallReservations.reduceSeats();
        availableSeats = cinemaHallReservations.getAvailableSeats();
        totalSeats =  cinemaHallReservations.getTotalSeats();
        lockSeat.setLockedOut(true);

    }

    /**
     * Method to unlock a seat in the cinemaHall to allow users to book it
     * @param row row of the seat to unlock
     * @param seatNumber seat number of the seat to lock
     * @throws SeatNotFoundException Error thrown if the seat to unlock does not exist
     */

    public void seatUnlock(String row, int seatNumber) throws SeatNotFoundException, SeatUnavailableException {
        Seat unlockSeat = cinemaHallReservations.getSeat(row, seatNumber);

        if (!unlockSeat.isLockedOut()) {
            throw new SeatUnavailableException("Seat unavailable to unlock! Seat is already unlocked!");
        }

        cinemaHallReservations.increaseSeats();
        availableSeats = cinemaHallReservations.getAvailableSeats();
        totalSeats = cinemaHallReservations.getTotalSeats();
        unlockSeat.setLockedOut(false);
    }

    /**
     * Simple getter method which returns the movie name
     * @return String value which represents the name of the movie being played
     */

    public String getMovieName() {
        return movieName;
    }

    /**
     * Simple setter method which sets the movie name
     * @param movieName String value which represents the name of the movie being played
     */

    public void setMovieName(String movieName) {
        this.movieName = movieName;
    }

    /**
     * Simple getter method to get the CinemaHallReservations object
     * @return CinemaHallReservations object
     */

    public CinemaHallReservations getCinemaHallResevations() {
        return cinemaHallReservations;
    }

    /**
     * Simple getter method which returns the base ticket price for the movie event
     * @return double value which represents the base ticket price for the movie event
     */

    public double getBaseTicketPrice() {
        return baseTicketPrice;
    }

    /**
     * Simple setter method which sets the base ticket price for the movie event
     * @param baseTicketPrice double value which represents the base ticket price for the movie event
     */

    public void setBaseTicketPrice(double baseTicketPrice) {
        this.baseTicketPrice = baseTicketPrice;
    }

    /**
     * Simple getter method which returns the current ticket price for the movie event
     * @return double value which represents the current ticket price for the movie event
     */

    public double getCurrentTicketPrice() {
        return currentTicketPrice;
    }

    /**
     * Simple getter method which returns the end time for the movie event
     * @return String value in HH:MM which represents the end time of the movie
     */

    public String getEndtimeString() {
        return endTime;
    }

    /**
     * Simple toString method which returns a string representation of the movie event
     * @return String value which represents this specific movie event
     */

    @Override
    public String toString() {
        return  "Movie Name: '" + movieName + '\'' + ", Date: '" + date + '\'' + ", Start Time: '" + startTime + '\'' +
                ", End Time: '" + endTime + '\'' +
                ", Movie Length: " + movieLength + " minutes" +
                ", Available Seats: " + availableSeats +
                ", Total Seats: " + totalSeats +
                ", Base Ticket Price: $" + baseTicketPrice +
                ", Current Ticket Price: $" + currentTicketPrice +
                '}';
    }

    /**
     * Simple setter method which sets the ticket price for the method
     * @param currentTicketPrice Integer which represents the current price of the tickets
     */

    public void setCurrentTicketPrice(double currentTicketPrice) {
        this.currentTicketPrice = currentTicketPrice;
    }

    public synchronized List<Seat> massBookMethod(int numberOfSeats)throws SeatUnavailableException {
        List<Seat> reservedSeats = new ArrayList<>();
        // Check if there are enough available seats
        if (numberOfSeats > availableSeats) {
            throw new SeatUnavailableException("Not enough available seats for the requested number of tickets.");
        }

        int reservedCount = 0;

        for (int rowIndex = 0; rowIndex < cinemaHallReservations.getTotalRows(); rowIndex++) {
            // Iterates through each row in the cinemaHallReservations room
            if (reservedCount >= numberOfSeats) break; // Stop once we have reserved the required number of seats

            String row = cinemaHallReservations.rowLabelGenerator(rowIndex);

            for (int seatIndex = 0; seatIndex < cinemaHallReservations.getSeatsPerRow(); seatIndex++) {
                // Nested loop iterates through each row of the seat
                if (reservedCount >= numberOfSeats) {
                    break; // Stops when enough seats are booked
                }

                try {
                    // Try to reserve the seat
                    Seat reservedSeat = seatReserver(row, seatIndex + 1); // Seats are 1-indexed
                    reservedSeats.add(reservedSeat);
                    reservedCount++; // increases reserved amount of the
                } catch (SeatUnavailableException | SeatNotFoundException e) {
                    // If a seat is unavailable, continue trying the next one
                    continue;
                }
            }
        }

        return reservedSeats;
    }

    /**
     * Updates the price based on days until reservation and availability of theater
     * P1 = 1.1B | T <= 28 days
     * P1 = 0.9B | T > 56 days
     * else P1 = B
     * P2 = [((Available Seats / Total Seats) * 0.002) + 0.9] * B
     * P = (P1 + P2) / 2
     */
    public synchronized void updatePrice() {
        double price1;
        double price2;
        LocalDate currentDate = LocalDate.now();
        int eventYear = Integer.parseInt(date.substring(date.length() - 4));
        int nowYear = currentDate.getYear();
        int eventMonth = Integer.parseInt(date.substring(0, 2));
        int nowMonth = currentDate.getMonthValue();
        int eventDay = Integer.parseInt(date.substring(3, 5));
        int nowDay = currentDate.getDayOfMonth();
        int deltaDays = ((eventYear - nowYear) * 336) + ((eventMonth - nowMonth) * 28) + (eventDay - nowDay);
        if (deltaDays <= 28) {
            price1 = baseTicketPrice * 1.1;
        } else if (deltaDays > 56) {
            price1 = baseTicketPrice * 0.9;
        } else {
            price1 = baseTicketPrice;
        }
        price2 = ((((totalSeats - availableSeats) / totalSeats) * 0.002) + 0.9) * baseTicketPrice;
        double totalPrice = (price1 + price2) / 2;
        currentTicketPrice = Double.parseDouble(String.format("%.2f", totalPrice));
    }

    /**
     * Simple getter method to get the TheaterNumber
     * @return integer value from the theaterNumber value
     */
    public int getTheaterNumber() {
        return theaterNumber;
    }
}