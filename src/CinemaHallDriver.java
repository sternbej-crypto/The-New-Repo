import java.util.Scanner;
import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.time.Clock;

/* 
 * CS 18000 Team Project
 * Main method for handling the server side of this application, plus laying out a blueprint for what the GUI should ask.
 * @author Jack Sternberg, Jade Driscoll, Jacob Young, Matthew Titzer, Juwon Adeyioou
 * @version November 9, 2025
*/

//TODO: Add a Javadoc header similar to the other classes
//TODO: Add a interface which this class implements
//TODO: Make sure that when you take inputs for constructors, that inputs are vali
// Ex. for dates for a movie event constructor, make sure that the dates are actually valid dates

//TODO: This should be a complete server side implementation without the gui and multi threading


public class CinemaHallDriver implements MainInterface {
    private Clock clock;
    public static void main(String[] args) {
        try {
            boolean done = false;
            ArrayList<CinemaHallMovieEvent> cif = new ArrayList<>();
            int numEvents = 0;
            File movieFile = new File(".vscode/Movies.txt");
            String openingHours = "00:00";
            String closingHours = "23:59";
            BufferedReader bReader = new BufferedReader(new FileReader("DatabaseObjects.ser"));
            BufferedWriter bfw =  new BufferedWriter(new FileWriter("DatabaseObjects.ser"));
            do {
                int movieLen = 0;
                System.out.println(System.currentTimeMillis());
                Scanner scanner = new Scanner(System.in);
                List<String> movieList = new ArrayList<>();


                System.out.println("Welcome to Not Your Mom's Cinema!");

                System.out.println("Please make a request for a theater.");
                String theater = scanner.nextLine();
                Theater t1 = new Theater(theater);

                System.out.println("How many CinemaHalls are in the theater?");
                int tg = scanner.nextInt();
                bfw.write(t1.toString());
                String re = bReader.readLine();
                if (re != null) {
                    System.out.println("Theater created");
                } else {
                    System.out.println("Error when creating the theater");
                    continue;
                }


                System.out.print("Enter Theater Room Number: ");
                int theaterRoomNumber = scanner.nextInt();
                scanner.nextLine();
                System.out.print("Enter Total Rows: ");
                int totalRows = scanner.nextInt();
                scanner.nextLine();
                System.out.print("Enter Seats Per Row: ");
                int seatsPerRow = scanner.nextInt();
                scanner.nextLine();
                List<CinemaHall> cinemaHallList = t1.getCinemaHalls();

                for (int i = 0; i < tg; i++) {
                    CinemaHall cinemaHall = new CinemaHall(theaterRoomNumber, totalRows, seatsPerRow);
                    cinemaHallList.add(cinemaHall);
                }
                ArrayList<ArrayList<Seat>> seating = cinemaHallList.get(theaterRoomNumber).getSeatsArray();

                CinemaHallReservations cinemaHallReservations = new CinemaHallReservations
                        (theaterRoomNumber, totalRows, seatsPerRow);



                BufferedReader br = new BufferedReader(new FileReader(".vscode/Movies.txt"));
                String line = br.readLine();
                while (line != null) {
                    movieList.add(line);
                    line = br.readLine();

                }
                // We can insert a movie event object implementation here later

                System.out.println("Available Movies:");
                for (String movie : movieList) {
                    String[] ma = movie.split(",");
                    int runTime = Integer.parseInt(ma[1]);

                    System.out.println("- " + ma[0] + " (Runtime: " + runTime + " minutes)");
                }



                System.out.println("Enter Movie Name from the list above: ");

                String movieName = scanner.nextLine();
                for (int i = 0; i < movieList.size(); i++) {
                    String[] ma = movieList.get(i).split(",");
                    if (ma[0].equalsIgnoreCase(movieName)) {
                        System.out.println("You have selected: " + ma[0]);
                        movieLen = Integer.parseInt(ma[1]);
                        break;
                    } else {
                        if (i == movieList.size() - 1) {
                            System.out.println("Movie not found. Please restart and select a movie from the list.");

                        }


                    }
                }

                System.out.println("Enter Movie Start Time (e.g., 14:30): ");
                String startTime = scanner.nextLine();


                System.out.println("Enter Movie Date: (e.g., 2023-11-25): ");
                String date = scanner.nextLine();

                String[] ster = startTime.split(":");
                if (Integer.parseInt(ster[0]) < 0 || Integer.parseInt(ster[1]) < 0 ||
                        Integer.parseInt(ster[0]) > 23 || Integer.parseInt(ster[1]) > 59
                        || ster.length > 2) {
                    continue;
                }
                numEvents++;
                for (int i = 0; i < numEvents; i++) {
                    CinemaHallMovieEvent movieEvent = new CinemaHallMovieEvent
                            (cinemaHallList.get(theaterRoomNumber), movieLen, startTime, date, movieName, 10);
                    cif.add(movieEvent);

                }
                System.out.println("Choose Your Seat: ");
                cinemaHallReservations.displaySeatingChart();
                String row = scanner.next();
                int col = scanner.nextInt();
                cinemaHallReservations.bookSeats(row, col);

                LocalDate eventDate = LocalDate.parse(date);




                System.out.println("You have successfully reserved your movie. Exit now? Y/N");
                String yn =  scanner.nextLine();
                if (yn.equalsIgnoreCase("Y")) {
                    done = false;
                } else if (yn.equalsIgnoreCase("N")) {
                    done = true;
                }
                br.close();



            } while (done);

            CinemaHallMovieSchedule c = new CinemaHallMovieSchedule(cif, movieFile, openingHours, closingHours);
            bfw.write(c.toString());
            bReader.close();
            bfw.close();
        } catch (IOException e) {
            System.out.println("An error occurred while reading the file: " + e.getMessage());
        } catch (SeatNotFoundException h) {
            System.out.println("Seat not found. Please try again.");
        } catch (SeatUnavailableException f) {
            System.out.println("Seat unavailable. Please try again.");
        }



    }

    public void process(LocalDate eventDate) {
        if (eventDate.isAfter(LocalDate.now(clock))) {
            throw new CinemaHallNotFound("That time has already passed.");
        }
    }
}

