import java.time.*;
//todo: add javadoc

public class TestArea {
    public static void main(String[] args) {
        System.out.println(System.currentTimeMillis());
        Clock clock = tickMinutes(ZoneId.systemDefault());
        System.out.println(clock.instant().toString());
    }

    public static Clock tickMinutes(ZoneId zone) {
        return Clock.tick(Clock.system(zone), Duration.ofMinutes(1));
    }
}
