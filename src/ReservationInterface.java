/**
 * ReservationInterface
 *
 * Methods used in Reservation
 *
 * @author Jade Driscoll, L27
 *
 * @version Nov. 5, 2025
 */
public interface ReservationInterface {
    /**
     * Getter for a reservation's seat
     * @return The reservation's seat
     */
    public Seat getSeat();
    /**
     * Getter for a reservation's time
     * @return The reservation's time
     */
    public String getTime();
    /**
     * Getter for the price paid for a reservation
     * @return Price paid
     */
    public double getPrice();

    /**
     * Setter to set a reservation's seat
     * @param seat Seat of reservation
     */
    public void setSeat(Seat seat);
    /**
     * Setter to set a reservation's time
     * @param time Time of reservation
     */
    public void setTime(String time);
    /**
     * Setter to set a reservation's price
     * Will likely go unused
     * @param price Price of reservation
     */
    public void setPrice(double price);

    /**
     * Converts a reservation to a string
     * Price is listed as a double with two decimals (ex.: x.xx), no $
     * @return String in this format: [row];[seatNumber];[time];[theaterRoom];[price]
     */
    public String toString();
}
