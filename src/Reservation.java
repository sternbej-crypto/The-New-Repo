/**
 * Reservation class
 *
 * This class defines a reservation as a combination of a Seat and Time.
 *
 * @author Jade Driscoll, L27
 *
 * @version Nov. 2, 2025
 */

public class Reservation {
    private Seat seat;
    private String time;

    /**
     * Creates new reservation of one given seat and time
     * @param seat Seat to be included on the reservation
     * @param time Time of the reservation
     */
    public Reservation(Seat seat, String time) {
        this.seat = seat;
        this.time = time;
    }

    /**
     * Default seat constructor, returns invalid seat and blank time
     */
    public Reservation() {
        seat = new Seat();
        time = "";
    }

    /**
     * Constructor to create a reservation from a String
     * Used in tandem with toString in Reservation class
     * @param line String created by Reservation's toString method
     */
    public Reservation(String line) {
        String row = line.substring(0, line.indexOf(';'));
        line = line.substring(line.indexOf(';') + 1);
        int seatNumber = Integer.parseInt(line.substring(0, line.indexOf(';')));
        line = line.substring(line.indexOf(';') + 1);
        String time = line.substring(0, line.indexOf(';'));
        line = line.substring(line.indexOf(';') + 1);
        int theaterRoom = Integer.parseInt(line.substring(0));
        //todo: call CinemaHall to get seat
        this.time = time;
    }

    /**
     * Getter for a reservation's seat
     * @return The reservation's seat
     */
    public Seat getSeat() {
        return seat;
    }

    /**
     * Getter for a reservation's time
     * @return The reservation's time
     */
    public String getTime() {
        return time;
    }

    /**
     * Setter to set a reservation's seat
     * @param seat Seat of reservation
     */
    public void setSeat(Seat seat) {
        this.seat = seat;
    }

    /**
     * Setter to set a reservation's time
     * @param time Time of reservation
     */
    public void setTime(String time) {
        this.time = time;
    }

    /**
     * Converts a reservation to a string
     * @return String in this format: [row];[seatNumber];[time];[theaterRoom]
     */
    public String toString() {
        return seat.getRow() + ";" + seat.getSeatNumber() + ";" + time + ";" + seat.getTheaterRoomNumber();
    }
}
