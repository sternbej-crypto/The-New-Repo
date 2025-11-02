// TODO: JavaDoc

public class Reservation {
    private Seat seat; //todo: change later
    private String time;

    /**
     * Creates new reservation of one given seat and time
     * @param seat
     * @param time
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
     * Getter for a reservation's seat
     * @return seat
     */
    public Seat getSeat() {
        return seat;
    }

    /**
     * Getter for a reservation's time
     * @return time
     */
    public String getTime() {
        return time;
    }

    /**
     * Setter to set a reservation's seat
     * @param seat
     */
    public void setSeat(Seat seat) {
        this.seat = seat;
    }

    /**
     * Setter to set a reservation's time
     * @param time
     */
    public void setTime(String time) {
        this.time = time;
    }

    /**
     * Converts a reservation to a string
     * @return String representing the seat and time, separated by ,
     */
    public String toString() {
        return seat.toString() + "," + time;
    }
}
