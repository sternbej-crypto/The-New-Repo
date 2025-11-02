// TODO: Add a JavaDoc

public class CinemaHallMovieEvent {
    protected CinemaHall cinemaHall; // CinemaHall object to represent the cinemaObject that the movie is taking place in
    // Need to implement a Event time
    protected int movieLength; // integer represents the length of the movie(minutes)
    protected int availableSeats; // integer represents the amount of unbooked seats in the event

    /**
     * CinemaHallMovieEvent constructor. It creates a CinemaHallMovieEvent object.
     * @param cinemaHall cinemaHall object of where the event takes place
     * @param movieLength // integer representation of the length of the movie(minutes)
     */

    public CinemaHallMovieEvent(CinemaHall cinemaHall, int movieLength) {
        this.cinemaHall = cinemaHall;
        this.availableSeats = cinemaHall.getTotalSeats();
        this.movieLength = movieLength;
    }

    /**
     * CinemaHallMovieEvent constructor. It creates a CinemaHallMovieEvent object.
     * @param cinemaHall cinemaHall object of where the event takes place
     * @param movieLength // double representation of the length of the movie(hours)
     */

    public CinemaHallMovieEvent(CinemaHall cinemaHall, double movieLength) {
        this.cinemaHall = cinemaHall;
        this.availableSeats = cinemaHall.getTotalSeats();
        this.movieLength = (int) (movieLength * 60);
    }

    /**
     * CinemaHallMovieEvent constructor. It creates a CinemaHalMovieEvent Object.
     * Note: Input should be like 1(hour), 24(minutes)
     * @param cinemaHall cinemaHall object of where the event takes place
     * @param movieHourLength Length of hours part of the movie
     * @param movieLengthMinutes Length of the minutes part of the movie
     *
     */


    public CinemaHallMovieEvent(CinemaHall cinemaHall, double movieHourLength, int movieLengthMinutes) {
        this.cinemaHall = cinemaHall;
        this.availableSeats = cinemaHall.getTotalSeats();
        this.movieLength = (int) (movieHourLength * 60) + movieLengthMinutes;
    }







}
