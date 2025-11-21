import java.io.*;
import java.net.*;
import java.util.ArrayList;
import java.util.List;
import java.time.Clock;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;

/**
 * CS 18000 MovieTheaterServer.java for Team Project
 * Handles all the data inputted by the client for their account credentials, movie events choices, and theater hall instances
 * @author Jack Sternberg sternbej-crypto, Email: sternbej@purdue.edu
 * @version November 21, 2025
 */
public class MovieTheaterServer implements Runnable, MovieTheaterServerInterface {
    private static ArrayList<String> accounts;
    private Clock clock;
    public MovieTheaterServer() {
        accounts = new ArrayList<>();
        clock = Clock.systemDefaultZone();
    }
    public static void main(String[] args) {
        try {

            ServerSocket serverSocket = new ServerSocket(443);
            Socket clientSocket = serverSocket.accept();
            BufferedReader br = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
            PrintWriter output = new PrintWriter(clientSocket.getOutputStream());
            List<String> usernames = new ArrayList<String>();
            List<String> passwords = new ArrayList<String>();
            boolean uVerify = false;
            MovieTheaterServer movieTheaterServer = new MovieTheaterServer();
            do {
                // Loop will continue to read
                String line = br.readLine();
                if (usernames.isEmpty()) {
                    usernames.add(line);
                }

                for (int i = 0; i < usernames.size(); i++) {
                    if (line.equals(usernames.get(i))) {
                        uVerify = true;
                        output.println("N");
                        output.flush();
                        break;
                    }
                    if (i == usernames.size() - 1) {
                        usernames.add(line);
                    }
                }


            } while (!uVerify);
            boolean uDo = false;
            do {
                String line2 = br.readLine();
                if (passwords.isEmpty()) {
                    passwords.add(line2);

                }
                for (int i = 0; i < passwords.size(); i++) {
                    if (line2.equals(passwords.get(i))) {
                        uDo = true;
                        output.println("N");
                        output.flush();
                        break;
                    }
                    if (i == passwords.size() - 1) {
                        passwords.add(line2);
                    }
                }

            } while (!uDo);



            String confirm = br.readLine();
            if (!confirm.equals("n")) {
                String pass = br.readLine();
                for (int i = 0; i < passwords.size(); i++) {
                    if (passwords.get(i).equals(pass)) {
                        output.write("this");
                        output.flush();
                    }
                }

                output.write("n");
                output.flush();
            }
            for (int i = 0; i < usernames.size(); i++) {
                String acc = usernames.get(i) + " " + passwords.get(i);
                accounts.add(acc);
            }
            String time = br.readLine();
            LocalTime localTime = LocalTime.parse(time);
            long millis = localTime.toNanoOfDay() / 1_000_000;
            if (millis > System.currentTimeMillis()) {
                output.write("X");
                output.flush();
            }


            for (String element : usernames) {
                Thread tr = new Thread();
                tr.start();
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    public synchronized void run() {
        try {
            BufferedReader br = new BufferedReader(new FileReader("MovieFileTest.txt"));
            BufferedReader deta = new BufferedReader(new FileReader("DatabaseObjects.ser"));
            BufferedReader weta = new BufferedReader(new FileReader("CinemaHallObjects.ser"));
            String line = br.readLine();
            String lin1 = deta.readLine();
            String lin2 = weta.readLine();
            ArrayList<String> movies = new ArrayList<>();
            ArrayList<String> out = new ArrayList<>();
            ArrayList<String> in = new ArrayList<>();
            while (line != null && lin1 != null && lin2 != null) {
                movies.add(line);
                out.add(lin1);
                in.add(lin2);
                line = br.readLine();
                lin1 = deta.readLine();
                lin2 = weta.readLine();

            }



        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
