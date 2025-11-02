// TODO: Add a JavaDoc

public class CinemaHallMovieEvent {
    protected CinemaHallReservations cinemaHallReservations; // CinemaHall object to represent the cinemaObject that the movie is taking place in
    // Need to implement a Event time
    protected int movieLength; // integer represents the length of the movie(minutes)
    protected int availableSeats; // integer represents the amount of unbooked seats in the event
    protected String startTime; // String value which represents the time the movie starts
    protected String endTime; // String value which represents the time the movie ends
    protected String date; // String value which represents the date

    /**
     * CinemaHallMovieEvent constructor. It creates a CinemaHallMovieEvent object.
     * @param cinemaHall cinemaHall object of where the event takes place
     * @param movieLength // integer representation of the length of the movie(minutes)
     */

    public CinemaHallMovieEvent(CinemaHall cinemaHall, int movieLength, String startTime, String date) {
        int theaterNumber = cinemaHall.getTheaterRoomNumber();
        int theaterRows = cinemaHall.getTotalRows();
        int theaterSeatsPerRow = cinemaHall.getSeatsPerRow();

        this.cinemaHallReservations = new CinemaHallReservations(theaterNumber, theaterRows, theaterSeatsPerRow);
        this.availableSeats = cinemaHall.getTotalSeats();
        this.movieLength = movieLength;
        this.startTime = startTime;
        this.date = date;
    }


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
     * Seat Getter method
     * @param row
     * @param seatNumber
     * @return
     * @throws SeatNotFoundException
     */

     public Seat getSeat(String row, int seatNumber) throws SeatNotFoundException{
        try {
            Seat seat = cinemaHallReservations.getSeat(row, seatNumber);
            return seat;
        } catch (SeatNotFoundException e) {
            throw new SeatNotFoundException(e.getMessage());
        }
     }





}
