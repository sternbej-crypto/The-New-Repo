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
 * @author Jacob Young, L27
 *
 * @version November 2, 2025
 *
 */

public class CinemaHallMovieEvent {
    protected CinemaHallReservations cinemaHallReservations; // CinemaHall object to represent the
    // cinemaObject that the movie is taking place in
    // Need to implement a Event time
    protected int movieLength; // integer represents the length of the movie(minutes)
    protected int availableSeats; // integer represents the amount of unbooked seats in the event
    protected String startTime; // String value which represents the time the movie starts
    protected String endTime; // String value which represents the time the movie ends
    protected String date; // String value which represents the date
    protected String movieName; // String value which represents the name of the movie being played

    /**
     * CinemaHallMovieEvent constructor. It creates a CinemaHallMovieEvent object.
     * @param cinemaHall cinemaHall object of where the event takes place
     * @param movieLength // integer representation of the length of the movie(minutes)
     */

    public CinemaHallMovieEvent(CinemaHall cinemaHall, int movieLength, String startTime, String date, String movieName) {
        int theaterNumber = cinemaHall.getTheaterRoomNumber();
        int theaterRows = cinemaHall.getTotalRows();
        int theaterSeatsPerRow = cinemaHall.getSeatsPerRow();


        this.cinemaHallReservations = new CinemaHallReservations(theaterNumber, theaterRows, theaterSeatsPerRow);
        this.availableSeats = cinemaHall.getTotalSeats();
        this.movieLength = movieLength;
        this.startTime = startTime;
        this.date = date;
        this.movieName = movieName;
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
     * Method reserves a seat in the cinemaHallResevations field and returns the Seat which was reserved if it is
     * sucessful
     * @param row row of the Seat
     * @param seatNumber number of the seat
     * @return Seat object which was sucessfully reserved
     * @throws SeatNotFoundException Seat was not found/did not exist
     * @throws SeatUnavailableException Seat was already reserved and could not be booked
     */

    public Seat seatReserver(String row, int seatNumber) throws SeatNotFoundException, SeatUnavailableException {
        cinemaHallReservations.bookSeats(row, seatNumber);
        availableSeats = cinemaHallReservations.getAvailableSeats();
        return cinemaHallReservations.getSeat(row, seatNumber);


    }

    public String getMovieName() {
        return movieName;
    }

    public void setMovieName(String movieName) {
        this.movieName = movieName;
    }





}
