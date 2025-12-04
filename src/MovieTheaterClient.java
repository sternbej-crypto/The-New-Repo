import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.*;
import java.util.Scanner;
import java.net.*;
import java.time.Clock;
import javax.swing.*;

/**
 * Client-side interface for theater reservations
 * Connects to server to handle account management, seat bookings, and reservations
 * All data stored on server; just sends/receives commands.
 *
 * @author Juwon Adeyiolu
 * @version Nov. 21, 2025
 */

public class MovieTheaterClient {
    private final String TITLE = "Movie Reservation Manager";
    private Socket socket;
    private BufferedReader br;
    private PrintWriter pw;
    private String currentUser;
    private Clock clock;
    private static boolean keepGoing = false;

    private static String username;
    private static String password;

    //Swing vars
    JFrame frame;
    JButton loginButton;
    JButton cancelButton;
    JButton createAccountButton;
    JButton deleteAccountButton;
    JTextField usernameField;
    JPasswordField passwordField;

    Object gatekeeper = new Object();
    private JFrame mainMenuFrame; // Main Menu Frame

    ActionListener actionListener = new ActionListener() {
        @Override
        public void actionPerformed(ActionEvent e) {
            if (e.getSource() == loginButton) {
                username = usernameField.getText();
                password = passwordField.getText();

                try {
                    // Send login request to server
                    pw.println("LOGIN|" + username + "|" + password);
                    pw.flush();

                    String response = br.readLine();
                    String[] parts = response.split("\\|");

                    if (parts[0].equals("SUCCESS")) {
                        currentUser = username;
                        System.out.println(parts[1]);
                    } else {
                        JOptionPane.showMessageDialog(null, "Username or Password is incorrect.",
                            TITLE, JOptionPane.ERROR_MESSAGE);
                        username = "";
                        password = "";
                    }
                } catch (IOException ex) {
                    JOptionPane.showMessageDialog(null, "Error communicating with server.",
                        TITLE, JOptionPane.ERROR_MESSAGE);
                    ex.printStackTrace();
                }
                frame.setVisible(false);
                synchronized (gatekeeper) {
                    gatekeeper.notifyAll();
                }
            }
            if (e.getSource() == createAccountButton) {
                username = usernameField.getText();
                password = passwordField.getText();
                if (username.isEmpty() || password.isEmpty()) {
                    JOptionPane.showMessageDialog(null, "Username and password cannot be empty.",
                        TITLE, JOptionPane.ERROR_MESSAGE);
                    username = "";
                    password = "";
                    return;
                }

                try {
                    // Send create account request to server
                    pw.println("CREATE_ACCOUNT|" + username + "|" + password);
                    pw.flush();

                    String response = br.readLine();
                    String[] parts = response.split("\\|");

                    if (parts[0].equals("SUCCESS")) {
                        System.out.println(parts[1]);
                    } else {
                        System.out.println(parts[1]);
                    }
                } catch (IOException ex) {
                    JOptionPane.showMessageDialog(null, "Error communicating with server.",
                        TITLE, JOptionPane.ERROR_MESSAGE);
                    ex.printStackTrace();
                }
                frame.setVisible(false);
                synchronized (gatekeeper) {
                    gatekeeper.notifyAll();
                }
            }
            if (e.getSource() == cancelButton) {
                frame.setVisible(false);
                synchronized (gatekeeper) {
                    gatekeeper.notifyAll();
                }
                if (currentUser != null) {
                    showMainMenu();
                }
            }
            if (e.getSource() == deleteAccountButton) {
                password = passwordField.getText();

                try {
                    // Request to delete account
                    pw.println("DELETE_ACCOUNT|" + currentUser + "|" + password);
                    pw.flush();

                    String response = br.readLine();
                    String[] parts = response.split("\\|");

                    if (parts[0].equals("SUCCESS")) {
                        frame.dispose();
                        JOptionPane.showMessageDialog(null, "Account deleted successfully!",
                            TITLE, JOptionPane.INFORMATION_MESSAGE);
                        currentUser = null;
                    } else {
                        JOptionPane.showMessageDialog(null, parts[1], TITLE, JOptionPane.ERROR_MESSAGE);
                    }
                } catch (IOException ex) {
                    JOptionPane.showMessageDialog(null, "Error communicating with server.",
                        TITLE, JOptionPane.ERROR_MESSAGE);
                }
                synchronized (gatekeeper) {
                    gatekeeper.notifyAll();
                }
                frame.dispose();
                currentUser = null;
                showLoginMenu();
            }
        }
    };

    public MovieTheaterClient() {
        this.currentUser = null;
        while (true) {
            try {
                this.socket = new Socket("localhost", 4443);
                this.br = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                this.pw = new PrintWriter(socket.getOutputStream());
                keepGoing = true;
                break;

            } catch (IOException e) {
                Object[] options = {"Retry", "Exit"};
                int option = JOptionPane.showInternalOptionDialog(null, "Error connecting to server.", TITLE,
                    JOptionPane.DEFAULT_OPTION, JOptionPane.ERROR_MESSAGE, null, options, options[0]);
                System.out.println(option);
                if (Math.abs(option) == 1) {
                    break;
                }
            }
        }
    }

    public static void main(String[] args) {
        Scanner scan = new Scanner(System.in);
        MovieTheaterClient client = new MovieTheaterClient();
        if (keepGoing) {
            client.run();
            scan.close();
        } else {
            throw new RuntimeException("User closed program");
        }
    }

    public void run() {
        System.out.println("Welcome to Cinema Hall Reservation");
        boolean running = true;

        // Main loop - show login or main menu based on login status
        while (running) {
            if (currentUser == null) {
                running = showLoginMenu();
            } else {
                showMainMenu();
            }
        }

        JOptionPane.showMessageDialog(null, "Thank you for using Cinema Hall Reservations!",
            TITLE, JOptionPane.INFORMATION_MESSAGE);
        try {
            socket.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    //fixme: cannot login after logging out or deleting account
    private boolean showLoginMenu() {
        Object[] options = {"Login", "Create Account", "Exit"};
        int choice = -1;
        do {
            choice = JOptionPane.showInternalOptionDialog(null, "Please select an option:", TITLE,
                JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE, null, options, options[0]);
            switch (choice) {
                case 1:
                    createAccount();
                    break;
                case 0:
                    login();
                    break;
                case 2:
                    return false;
            }

            synchronized (gatekeeper) {
                try {
                    gatekeeper.wait();
                } catch (InterruptedException e) {
                    continue;
                }
            }
        } while (choice != -1 && currentUser == null);
        return true;
    }

    private void showMainMenu() {
        if (mainMenuFrame != null && mainMenuFrame.isVisible()) {
            //mainMenuFrame.toFront(); // frame already exists
            return;
        }

        mainMenuFrame = new JFrame();

        mainMenuFrame.setSize(400, 350);
        mainMenuFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        mainMenuFrame.setLayout(new BorderLayout());
        mainMenuFrame.setTitle(TITLE);

        // Header
        JLabel welcomeLabel = new JLabel("Welcome, " + currentUser + "!", SwingConstants.CENTER);
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 18));
        mainMenuFrame.add(welcomeLabel, BorderLayout.NORTH);

        // Button panel
        JPanel panel = new JPanel();
        // Panel layout(grid)
        panel.setLayout(new GridLayout(3, 2, 10, 10));

        JButton btnViewSchedule = new JButton("View Movie Schedule");
        JButton btnReserveSeats = new JButton("Reserve Seats");
        JButton btnViewReservations = new JButton("View My Reservations");
        JButton btnCancelReservation = new JButton("Cancel Reservation");
        JButton btnDeleteAccount = new JButton("Delete Account");
        JButton btnLogout = new JButton("Logout");

        // Add buttons to panel
        panel.add(btnViewSchedule);
        panel.add(btnReserveSeats);
        panel.add(btnViewReservations);
        panel.add(btnCancelReservation);
        panel.add(btnDeleteAccount);
        panel.add(btnLogout);


        mainMenuFrame.add(panel, BorderLayout.CENTER);

        // --- ACTION LISTENERS for the buttons. They use lambda version of Action Listeners. Feel free to change them
        // if it is confusing. More information can be found in the Java docs
        // Commented out code are methods which are not compatible with the current implementation of the main menu
        btnViewSchedule.addActionListener(e -> viewMovieSchedule());
        //btnReserveSeats.addActionListener(e -> reserveSeats());
        btnViewReservations.addActionListener(e -> viewMyReservations());
        //btnCancelReservation.addActionListener(e -> cancelReservation());
        btnDeleteAccount.addActionListener(e -> {
            deleteAccount();
            mainMenuFrame.dispose();
        });
        btnLogout.addActionListener(e -> {
            mainMenuFrame.dispose();
            logout();
        });

        mainMenuFrame.setLocationRelativeTo(null);
        mainMenuFrame.setVisible(true);
    }

    private void createAccount() {
        frame = new JFrame();
        Container content = frame.getContentPane();
        content.setLayout(new BorderLayout());

        JPanel south = new JPanel();
        createAccountButton = new JButton("Create Account");
        createAccountButton.addActionListener(actionListener);
        cancelButton = new JButton("Cancel");
        cancelButton.addActionListener(actionListener);
        south.add(createAccountButton);
        south.add(cancelButton);
        content.add(south, BorderLayout.SOUTH);

        JPanel north = new JPanel();
        JLabel usernameLabel = new JLabel("Username:");
        usernameField = new JTextField(15);
        north.add(usernameLabel);
        north.add(usernameField);
        content.add(north, BorderLayout.NORTH);

        JPanel center = new JPanel();
        JLabel passwordLabel = new JLabel("Password:");
        passwordField = new JPasswordField(15);

        center.add(passwordLabel);
        center.add(passwordField);
        content.add(center, BorderLayout.CENTER);

        frame.setTitle(TITLE);
        frame.setSize(400, 150);
        frame.setLocationRelativeTo(null);
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.setVisible(true);
    }

    private void login() {
        frame = new JFrame();
        Container content = frame.getContentPane();
        content.setLayout(new BorderLayout());

        JPanel south = new JPanel();
        loginButton = new JButton("Login");
        loginButton.addActionListener(actionListener);
        cancelButton = new JButton("Cancel");
        cancelButton.addActionListener(actionListener);
        south.add(loginButton);
        south.add(cancelButton);
        content.add(south, BorderLayout.SOUTH);

        JPanel north = new JPanel();
        JLabel usernameLabel = new JLabel("Username:");
        usernameField = new JTextField(15);
        north.add(usernameLabel);
        north.add(usernameField);
        content.add(north, BorderLayout.NORTH);

        JPanel center = new JPanel();
        JLabel passwordLabel = new JLabel("Password:");
        passwordField = new JPasswordField(15);

        center.add(passwordLabel);
        center.add(passwordField);
        content.add(center, BorderLayout.CENTER);

        frame.setTitle(TITLE);
        frame.setSize(400, 150);
        frame.setLocationRelativeTo(null);
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.setVisible(true);
    }

    private void logout() {
        currentUser = null;
        username = "";
        password = "";
        JOptionPane.showMessageDialog(null, "Logged out successfully.", TITLE, JOptionPane.INFORMATION_MESSAGE);
        try {
            this.socket = new Socket("localhost", 4443);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        try {
            this.br = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        try {
            this.pw = new PrintWriter(socket.getOutputStream());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        keepGoing = true;
        showLoginMenu();
    }

    private void deleteAccount() {
        frame = new JFrame();
        Container content = frame.getContentPane();
        content.setLayout(new BorderLayout());
        JPanel north = new JPanel();
        JLabel deleteLabel = new JLabel("<html>To delete your account, please enter your password " +
            "or click \"Cancel\" to cancel.<br>Warning: This cannot be undone!</html>");
        north.add(deleteLabel);
        content.add(north, BorderLayout.NORTH);
        JPanel center = new JPanel();
        JLabel passwordLabel = new JLabel("Password:");
        passwordField = new JPasswordField(25);
        center.add(passwordLabel);
        center.add(passwordField);
        content.add(center, BorderLayout.CENTER);

        JPanel south = new JPanel();
        deleteAccountButton = new JButton("Delete Account");
        deleteAccountButton.addActionListener(actionListener);
        south.add(deleteAccountButton);
        cancelButton = new JButton("Cancel");
        cancelButton.addActionListener(actionListener);
        south.add(cancelButton);
        content.add(south, BorderLayout.SOUTH);

        frame.setTitle(TITLE);
        frame.setSize(500, 150);
        frame.setLocationRelativeTo(null);
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.setVisible(true);
    }

    private void viewMovieSchedule() {
        try {
            pw.println("VIEW_SCHEDULE");
            pw.flush();

            String response = br.readLine();
            String[] parts = response.split("\\|");

            if (parts[0].equals("EMPTY")) {
                JOptionPane.showMessageDialog(null, parts[1], TITLE, JOptionPane.INFORMATION_MESSAGE);
            } else if (parts[0].equals("SCHEDULE")) {
                // Create a frame to display the schedule
                JFrame scheduleFrame = new JFrame("Movie Schedule");
                scheduleFrame.setSize(900, 600);
                scheduleFrame.setLayout(new BorderLayout());

                JLabel headerLabel = new JLabel("Available Movie Screenings", SwingConstants.CENTER);
                headerLabel.setFont(new Font("Arial", Font.BOLD, 18));
                scheduleFrame.add(headerLabel, BorderLayout.NORTH);

                JPanel moviesPanel = new JPanel();
                moviesPanel.setLayout(new BoxLayout(moviesPanel, BoxLayout.Y_AXIS));

                for (int i = 1; i < parts.length; i++) {
                    JPanel moviePanel = new JPanel();
                    moviePanel.setLayout(new BorderLayout());
                    moviePanel.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(Color.GRAY, 1),
                        BorderFactory.createEmptyBorder(10, 10, 10, 10)
                    ));

                    String eventInfo = parts[i];

                    JTextArea movieDetails = new JTextArea(eventInfo);
                    movieDetails.setEditable(false);
                    movieDetails.setWrapStyleWord(true);
                    movieDetails.setLineWrap(true);
                    movieDetails.setFont(new Font("Arial", Font.PLAIN, 12));
                    movieDetails.setBackground(moviePanel.getBackground());

                    moviePanel.add(movieDetails, BorderLayout.CENTER);
                    moviesPanel.add(moviePanel);
                    moviesPanel.add(Box.createRigidArea(new java.awt.Dimension(0, 10))); // Spacing
                }

                JScrollPane scrollPane = new JScrollPane(moviesPanel);
                scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
                scheduleFrame.add(scrollPane, BorderLayout.CENTER);

                JPanel buttonPanel = new JPanel();
                JButton closeButton = new JButton("Close");
                closeButton.addActionListener(e -> scheduleFrame.dispose());
                buttonPanel.add(closeButton);
                scheduleFrame.add(buttonPanel, BorderLayout.SOUTH);

                scheduleFrame.setLocationRelativeTo(null);
                scheduleFrame.setVisible(true);
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "Error communicating with server.",
                TITLE, JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    private void reserveSeats(Scanner scan) {
        try {
            System.out.println("Enter the theater room:");
            int theaterRoom = Integer.parseInt(scan.nextLine().trim());

            System.out.println("Enter row:");
            String row = scan.nextLine().trim();

            System.out.println("Enter seat number:");
            int seatNum = Integer.parseInt(scan.nextLine().trim());

            System.out.println("Enter showtime:");
            String time = scan.nextLine().trim();

            System.out.println("Enter price:");
            double price = Double.parseDouble(scan.nextLine().trim());

            // Send reservation request to server
            pw.println("RESERVE_SEAT|" + currentUser + "|" + row + "|" + seatNum + "|" + theaterRoom + "|" +
                time + "|" + price);
            pw.flush();

            String response = br.readLine();
            String[] parts = response.split("\\|");

            System.out.println(parts[0]);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(null, "Please enter valid numbers.",
                TITLE, JOptionPane.ERROR_MESSAGE);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "Error communicating with server.",
                TITLE, JOptionPane.ERROR_MESSAGE);
        }
    }

    private void viewMyReservations() {
        System.out.println("\nMy Reservations");

        try {
            // User's reservations Request
            pw.println("VIEW_RESERVATIONS|" + currentUser);
            pw.flush();

            String response = br.readLine();
            String[] parts = response.split("\\|");
            System.out.println(parts[0]);
            if (parts[0].equals("EMPTY")) {
                System.out.println(parts[1]);
                JOptionPane.showMessageDialog(null, parts[1], TITLE, JOptionPane.INFORMATION_MESSAGE);
                return;
            }

            // Parse and display each reservation
            if (parts[0].equals("RESERVATIONS")) {
                for (int i = 1; i < parts.length; i++) {
                    String[] reservationData = parts[i].split(",");
                    String row = reservationData[0];
                    int seatNum = Integer.parseInt(reservationData[1]);
                    int theaterNum = Integer.parseInt(reservationData[2]);
                    String time = reservationData[3];
                    double price = Double.parseDouble(reservationData[4]);

                    System.out.printf("%d. Seat %s%d - %s - Theater %d - $%.2f%n",
                        i, row, seatNum, time, theaterNum, price);
                }
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "Error communicating with server.",
                TITLE, JOptionPane.ERROR_MESSAGE);
        }
    }

    private void cancelReservation(Scanner scan) {
        System.out.println("\nCancel Reservation");

        viewMyReservations();

        System.out.println("\nSelect reservation to cancel (enter number):");
        int choice;

        try {
            choice = Integer.parseInt(scan.nextLine().trim());

            System.out.println("Are you sure you want to cancel this reservation? (y/n):");
            String confirmation = scan.nextLine().trim().toLowerCase();

            if (confirmation.equals("n")) {
                System.out.println("Cancellation aborted.");
                return;
            }

            // Send cancel request to server
            pw.println("CANCEL_RESERVATION|" + currentUser + "|" + (choice - 1));
            pw.flush();

            String response = br.readLine();
            String[] parts = response.split("\\|");

            System.out.println(parts[1]);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(null, "Please enter a valid number.",
                TITLE, JOptionPane.ERROR_MESSAGE);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "Error communicating with server.",
                TITLE, JOptionPane.ERROR_MESSAGE);
        }
    }
}
