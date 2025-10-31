public class Reservation {
    private String seat; //todo: change later
    private String time;

    public Reservation(String seat, String time) {
        this.seat = seat;
        this.time = time;
    }

    public Reservation() {
        seat = "";
        time = "";
    }

    public String getSeat() {
        return seat;
    }
    public String getTime() {
        return time;
    }

    public void setSeat(String seat) {
        this.seat = seat;
    }
    public void setTime(String time) {
        this.time = time;
    }

    public String toString() {
        return seat + ";" + time;
    }
}
