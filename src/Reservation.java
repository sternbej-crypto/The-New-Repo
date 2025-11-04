/**
 * Reservation class
 *
 * This class defines a reservation as a combination of a Seat and Time.
 *
 * @author Jade Driscoll, L27
 *
 * @version Nov. 4, 2025
 */

public class Reservation {
    private Seat seat;
    private String time;
    private double price;

    /**
     * Creates new reservation of one given seat and time, with price set to 0
     * @param seat Seat to be included on the reservation
     * @param time Time of the reservation
     */
    public Reservation(Seat seat, String time) {
        this.seat = seat;
        this.time = time;
        price = 0;
    }

    /**
     * Creates new reservation of one given seat, time, and price paid
     * @param seat Seat to be included on the reservation
     * @param time Time of the reservation
     * @param price Price paid by the user (will be used for refunds)
     */
    public Reservation(Seat seat, String time, double price) {
        this.seat = seat;
        this.time = time;
        this.price = price;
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
        int theaterRoom = Integer.parseInt(line.substring(0), line.indexOf(';'));
        line = line.substring(line.indexOf(';') + 1);
        double price = Double.parseDouble(line);
        int rowIndex = -1;
        if (row.length() == 1) {
            char rowLetter = row.charAt(0);
            rowIndex = rowLetter - 64;
        } else {
            int temp = ((row.charAt(0) - 64) * 26) - 1;
            rowIndex = temp + (row.charAt(1) - 64);
        }
        this.seat = new Seat(row, rowIndex, seatNumber, theaterRoom);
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
     * Getter for the price paid for a reservation
     * @return Price paid
     */
    public double getPrice() {
        return price;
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
     * Setter to set a reservation's price
     * Will likely go unused
     * @param price Price of reservation
     */
    public void setPrice(double price) {
        this.price = price;
    }

    /**
     * Converts a reservation to a string
     * Price is listed as a double with two decimals (ex.: x.xx), no $
     * @return String in this format: [row];[seatNumber];[time];[theaterRoom];[price]
     */
    public String toString() {
        return seat.getRow() + ";" + seat.getSeatNumber() + ";" + time + ";" + seat.getTheaterRoomNumber() +
                String.format("%.2f", price);
    }
}
