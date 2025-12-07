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
                        JOptionPane.showMessageDialog(null, "Account deleted successfully. Thank you for using " +
                                "Movie Reservation Manager.", TITLE, JOptionPane.INFORMATION_MESSAGE);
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
                keepGoing = false;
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
        showLoginMenu();
        // Main loop - show login or main menu based on login status
        /* while (running) {
            if (currentUser == null) {
                running = showLoginMenu();
            } else {
                showMainMenu();
            }
        } */
        while (true) {
            if (!running) {
                JOptionPane.showMessageDialog(null, "Thank you for using Cinema Hall Reservations!",
                    TITLE, JOptionPane.INFORMATION_MESSAGE);
                try {
                    socket.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
                break;
            }
        }
    }

    private void showLoginMenu() {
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
                    return;
            }

            synchronized (gatekeeper) {
                try {
                    gatekeeper.wait();
                } catch (InterruptedException e) {
                    continue;
                }
            }
        } while (choice != -1 && currentUser == null);
        showMainMenu();
    }

    private void showMainMenu() {
        if (mainMenuFrame != null && mainMenuFrame.isVisible()) {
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

        btnViewSchedule.addActionListener(e -> viewMovieSchedule());
        btnReserveSeats.addActionListener(e -> reserveSeats());
        btnViewReservations.addActionListener(e -> viewMyReservations());
        btnCancelReservation.addActionListener(e -> cancelReservation());
        btnDeleteAccount.addActionListener(e -> {
            deleteAccount();
            mainMenuFrame.dispose();
        });
        btnLogout.addActionListener(e -> {
            keepGoing = false;
            mainMenuFrame.dispose();
            mainMenuFrame = null;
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
        keepGoing = false;
        JOptionPane.showMessageDialog(null, "Logged out successfully. Thank you for using Movie Reservation Manager.",
                TITLE, JOptionPane.INFORMATION_MESSAGE);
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
                    moviesPanel.add(Box.createRigidArea(new java.awt.Dimension(0, 10)));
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

    private void reserveSeats() {
        try {
            pw.println("VIEW_SCHEDULE");
            pw.flush();

            String response = br.readLine();
            String[] parts = response.split("\\|");

            if (parts[0].equals("EMPTY")) {
                JOptionPane.showMessageDialog(null, parts[1], TITLE, JOptionPane.INFORMATION_MESSAGE);
                return;
            }

            if (parts[0].equals("SCHEDULE")) {
                JFrame selectMovieFrame = new JFrame("Select Movie");
                selectMovieFrame.setSize(900, 600);
                selectMovieFrame.setLayout(new BorderLayout());

                JLabel headerLabel = new JLabel("Select a Movie Screening", SwingConstants.CENTER);
                headerLabel.setFont(new Font("Arial", Font.BOLD, 18));
                headerLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
                selectMovieFrame.add(headerLabel, BorderLayout.NORTH);

                JPanel moviesPanel = new JPanel();
                moviesPanel.setLayout(new BoxLayout(moviesPanel, BoxLayout.Y_AXIS));
                moviesPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

                ButtonGroup group = new ButtonGroup();
                JRadioButton[] radioButtons = new JRadioButton[parts.length - 1];

                for (int i = 1; i < parts.length; i++) {
                    JPanel moviePanel = new JPanel();
                    moviePanel.setLayout(new BorderLayout());
                    moviePanel.setBorder(BorderFactory.createCompoundBorder(
                            BorderFactory.createLineBorder(Color.LIGHT_GRAY, 1),
                            BorderFactory.createEmptyBorder(10, 10, 10, 10)
                    ));

                    JRadioButton radioButton = new JRadioButton();
                    radioButton.setPreferredSize(new Dimension(30, 30));
                    radioButtons[i - 1] = radioButton;
                    group.add(radioButton);

                    JTextArea movieDetails = new JTextArea(parts[i]);
                    movieDetails.setEditable(false);
                    movieDetails.setWrapStyleWord(true);
                    movieDetails.setLineWrap(true);
                    movieDetails.setFont(new Font("Arial", Font.PLAIN, 12));
                    movieDetails.setBackground(moviePanel.getBackground());
                    movieDetails.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 0));

                    moviePanel.add(radioButton, BorderLayout.WEST);
                    moviePanel.add(movieDetails, BorderLayout.CENTER);
                    moviesPanel.add(moviePanel);
                    moviesPanel.add(Box.createRigidArea(new Dimension(0, 10)));
                }

                JScrollPane scrollPane = new JScrollPane(moviesPanel);
                scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
                selectMovieFrame.add(scrollPane, BorderLayout.CENTER);

                JPanel buttonPanel = new JPanel();
                JButton nextButton = new JButton("Next");
                JButton cancelButton = new JButton("Cancel");

                nextButton.addActionListener(e -> {
                    int selectedIndex = -1;
                    for (int i = 0; i < radioButtons.length; i++) {
                        if (radioButtons[i].isSelected()) {
                            selectedIndex = i;
                            break;
                        }
                    }

                    if (selectedIndex == -1) {
                        JOptionPane.showMessageDialog(null, "Please select a movie screening.",
                                TITLE, JOptionPane.WARNING_MESSAGE);
                        return;
                    }

                    String eventInfo = parts[selectedIndex + 1];

                    // Parse the event info to get details
                    String movieName = extractMovieName(eventInfo);
                    String date = extractDate(eventInfo);
                    String time = extractStartTime(eventInfo);
                    double price = extractPrice(eventInfo);

                    selectMovieFrame.dispose();
                    showSeatSelectionWithLookup(movieName, date, time, price);
                });

                cancelButton.addActionListener(e -> selectMovieFrame.dispose());

                buttonPanel.add(nextButton);
                buttonPanel.add(cancelButton);
                selectMovieFrame.add(buttonPanel, BorderLayout.SOUTH);

                selectMovieFrame.setLocationRelativeTo(null);
                selectMovieFrame.setVisible(true);
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "Error communicating with server.",
                    TITLE, JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    private void showSeatSelection(int theaterNum, String time, double price) {
        try {
            pw.println("GET_SEATING|" + theaterNum + "|" + time);
            pw.flush();

            String response = br.readLine();
            String[] parts = response.split("\\|");

            if (parts[0].equals("ERROR")) {
                JOptionPane.showMessageDialog(null, "Could not load seating information.",
                        TITLE, JOptionPane.ERROR_MESSAGE);
                return;
            }

            int rows = Integer.parseInt(parts[1]);
            int seatsPerRow = Integer.parseInt(parts[2]);
            String[] seatStatus = parts[3].split(",");

            JFrame seatFrame = new JFrame("Select Your Seat");
            seatFrame.setSize(800, 600);
            seatFrame.setLayout(new BorderLayout());

            JLabel headerLabel = new JLabel("Click on an available seat - Price: $" +
                    String.format("%.2f", price), SwingConstants.CENTER);
            headerLabel.setFont(new Font("Arial", Font.BOLD, 16));
            seatFrame.add(headerLabel, BorderLayout.NORTH);

            JPanel seatingPanel = new JPanel();
            seatingPanel.setLayout(new GridLayout(rows + 1, seatsPerRow + 1, 5, 5));
            seatingPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

            seatingPanel.add(new JLabel(""));
            for (int i = 1; i <= seatsPerRow; i++) {
                JLabel colLabel = new JLabel(String.valueOf(i), SwingConstants.CENTER);
                colLabel.setFont(new Font("Arial", Font.BOLD, 12));
                seatingPanel.add(colLabel);
            }

            JButton[][] seatButtons = new JButton[rows][seatsPerRow];
            int statusIndex = 0;

            for (int i = 0; i < rows; i++) {
                String rowLabel = getRowLabel(i);
                JLabel label = new JLabel(rowLabel, SwingConstants.CENTER);
                label.setFont(new Font("Arial", Font.BOLD, 12));
                seatingPanel.add(label);

                for (int j = 0; j < seatsPerRow; j++) {
                    JButton seatButton = new JButton();
                    seatButton.setPreferredSize(new Dimension(40, 40));

                    String status = seatStatus[statusIndex];
                    statusIndex++;

                    if (status.equals("A")) {
                        seatButton.setBackground(Color.GREEN);
                        seatButton.setText("O");
                        final String finalRow = rowLabel;
                        final int finalSeat = j + 1;
                        seatButton.addActionListener(e -> {
                            int confirm = JOptionPane.showConfirmDialog(null,
                                    String.format("Confirm reservation:\nSeat: %s%d\nPrice: $%.2f",
                                            finalRow, finalSeat, price),
                                    TITLE, JOptionPane.YES_NO_OPTION);

                            if (confirm == JOptionPane.YES_OPTION) {
                                // Show  payment input dialog
                                JPanel paymentPanel = new JPanel(new GridLayout(4, 2, 5, 5));
                                JTextField cardField = new JTextField(16);
                                JTextField expiryField = new JTextField(5);
                                JTextField cvvField = new JPasswordField(3);
                                JTextField nameField = new JTextField(20);

                                paymentPanel.add(new JLabel("Card Number:"));
                                paymentPanel.add(cardField);
                                paymentPanel.add(new JLabel("Expiry (MM/YY):"));
                                paymentPanel.add(expiryField);
                                paymentPanel.add(new JLabel("CVV:"));
                                paymentPanel.add(cvvField);
                                paymentPanel.add(new JLabel("Name on Card:"));
                                paymentPanel.add(nameField);

                                int paymentResult = JOptionPane.showConfirmDialog(seatFrame, paymentPanel,
                                        "Payment Information - $" + String.format("%.2f", price),
                                        JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

                                if (paymentResult == JOptionPane.OK_OPTION) {
                                    String card = cardField.getText().trim();
                                    String expiry = expiryField.getText().trim();
                                    String cvv = cvvField.getText().trim();
                                    String name = nameField.getText().trim();

                                    // Basic validation
                                    if (card.isEmpty() || expiry.isEmpty() || cvv.isEmpty() || name.isEmpty()) {
                                        JOptionPane.showMessageDialog(seatFrame,
                                                "All payment fields are required!",
                                                "Payment Error", JOptionPane.ERROR_MESSAGE);
                                        return;
                                    }

                                    // Regex validation
                                    if (!card.matches("\\d{13,16}")) {
                                        JOptionPane.showMessageDialog(seatFrame,
                                                "Card number must be 13-16 digits!",
                                                "Payment Error", JOptionPane.ERROR_MESSAGE);
                                        return;
                                    }

                                    if (!expiry.matches("(0[1-9]|1[0-2])/\\d{2}")) {
                                        JOptionPane.showMessageDialog(seatFrame,
                                                "Expiry must be MM/YY format!",
                                                "Payment Error", JOptionPane.ERROR_MESSAGE);
                                        return;
                                    }

                                    if (!cvv.matches("\\d{3,4}")) {
                                        JOptionPane.showMessageDialog(seatFrame,
                                                "CVV must be 3 or 4 digits!",
                                                "Payment Error", JOptionPane.ERROR_MESSAGE);
                                        return;
                                    }

                                    // If validation passes, send to server with payment info
                                    reserveSeatOnServer(finalRow, finalSeat, theaterNum, time, price,
                                            seatFrame, card, expiry, cvv, name);
                                }
                            }
                        });
                    } else if (status.equals("B")) {
                        seatButton.setBackground(Color.RED);
                        seatButton.setText("X");
                        seatButton.setEnabled(false);
                    } else if (status.equals("L")) {
                        seatButton.setBackground(Color.GRAY);
                        seatButton.setText("L");
                        seatButton.setEnabled(false);
                    }

                    seatButtons[i][j] = seatButton;
                    seatingPanel.add(seatButton);
                }
            }

            JScrollPane scrollPane = new JScrollPane(seatingPanel);
            seatFrame.add(scrollPane, BorderLayout.CENTER);

            JPanel legendPanel = new JPanel();
            legendPanel.setLayout(new FlowLayout());

            JButton availableLabel = new JButton("O Available");
            availableLabel.setBackground(Color.GREEN);
            availableLabel.setEnabled(false);

            JButton bookedLabel = new JButton("X Booked");
            bookedLabel.setBackground(Color.RED);
            bookedLabel.setEnabled(false);

            JButton lockedLabel = new JButton("L Locked");
            lockedLabel.setBackground(Color.GRAY);
            lockedLabel.setEnabled(false);

            legendPanel.add(availableLabel);
            legendPanel.add(bookedLabel);
            legendPanel.add(lockedLabel);

            JPanel bottomPanel = new JPanel();
            bottomPanel.setLayout(new BorderLayout());
            bottomPanel.add(legendPanel, BorderLayout.CENTER);

            JPanel buttonPanel = new JPanel();
            JButton backButton = new JButton("Back");
            backButton.addActionListener(e -> {
                seatFrame.dispose();
                reserveSeats();
            });
            buttonPanel.add(backButton);
            bottomPanel.add(buttonPanel, BorderLayout.SOUTH);

            seatFrame.add(bottomPanel, BorderLayout.SOUTH);

            seatFrame.setLocationRelativeTo(null);
            seatFrame.setVisible(true);

        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "Error communicating with server.",
                    TITLE, JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Error displaying seats.",
                    TITLE, JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    private void reserveSeatOnServer(String row, int seatNum, int theaterNum, String time,
                                     double price, JFrame seatFrame,
                                     String card, String expiry, String cvv, String name) {
        try {
            // Send payment info along with reservation
            pw.println("RESERVE_SEAT|" + currentUser + "|" + row + "|" + seatNum + "|" +
                    theaterNum + "|" + time + "|" + price + "|" +
                    card + "|" + expiry + "|" + cvv + "|" + name);
            pw.flush();

            String response = br.readLine();
            String[] parts = response.split("\\|");

            if (parts[0].equals("SUCCESS")) {
                JOptionPane.showMessageDialog(null, parts[1], TITLE,
                        JOptionPane.INFORMATION_MESSAGE);
                seatFrame.dispose();
            } else {
                JOptionPane.showMessageDialog(null, parts[1], TITLE,
                        JOptionPane.ERROR_MESSAGE);
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(null, "Error communicating with server.",
                    TITLE, JOptionPane.ERROR_MESSAGE);
        }
    }

    private String getRowLabel(int rowIndex) {
        if (rowIndex < 26) {
            return String.valueOf((char) ('A' + rowIndex));
        } else {
            return getRowLabel(rowIndex / 26 - 1) + String.valueOf((char) ('A' + (rowIndex % 26)));
        }
    }

    private void showSeatSelectionWithLookup(String movieName, String date, String time, double price) {
        try {
            pw.println("FIND_EVENT|" + movieName + "|" + date + "|" + time);
            pw.flush();

            String response = br.readLine();
            String[] parts = response.split("\\|");

            if (parts[0].equals("ERROR")) {
                JOptionPane.showMessageDialog(null, "Could not find movie event.",
                        TITLE, JOptionPane.ERROR_MESSAGE);
                return;
            }

            int theaterNum = Integer.parseInt(parts[1]);
            showSeatSelection(theaterNum, time, price);

        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "Error communicating with server.",
                    TITLE, JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    private String extractMovieName(String eventInfo) {
        int startIndex = eventInfo.indexOf("Movie Name: '") + 13;
        int endIndex = eventInfo.indexOf("'", startIndex);
        return eventInfo.substring(startIndex, endIndex);
    }

    private String extractDate(String eventInfo) {
        int startIndex = eventInfo.indexOf("Date: '") + 7;
        int endIndex = eventInfo.indexOf("'", startIndex);
        return eventInfo.substring(startIndex, endIndex);
    }

    private String extractStartTime(String eventInfo) {
        int startIndex = eventInfo.indexOf("Start Time: '") + 13;
        int endIndex = eventInfo.indexOf("'", startIndex);
        return eventInfo.substring(startIndex, endIndex);
    }

    private double extractPrice(String eventInfo) {
        int startIndex = eventInfo.indexOf("Current Ticket Price: $") + 23;
        int endIndex = eventInfo.indexOf("}", startIndex);
        return Double.parseDouble(eventInfo.substring(startIndex, endIndex).trim());
    }

    private void viewMyReservations() {
        System.out.println("\nMy Reservations");

        try {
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

            if (parts[0].equals("RESERVATIONS")) {
                JFrame reservationsFrame = new JFrame("My Reservations");
                reservationsFrame.setSize(600, 400);
                reservationsFrame.setLayout(new BorderLayout());

                JLabel headerLabel = new JLabel("Your Reservations", SwingConstants.CENTER);
                headerLabel.setFont(new Font("Arial", Font.BOLD, 18));
                reservationsFrame.add(headerLabel, BorderLayout.NORTH);

                JPanel reservationsPanel = new JPanel();
                reservationsPanel.setLayout(new BoxLayout(reservationsPanel, BoxLayout.Y_AXIS));

                for (int i = 1; i < parts.length; i++) {
                    String[] reservationData = parts[i].split(",");
                    String row = reservationData[0];
                    int seatNum = Integer.parseInt(reservationData[1]);
                    int theaterNum = Integer.parseInt(reservationData[2]);
                    String time = reservationData[3];
                    double price = Double.parseDouble(reservationData[4]);

                    JPanel reservationPanel = new JPanel();
                    reservationPanel.setLayout(new BorderLayout());
                    reservationPanel.setBorder(BorderFactory.createCompoundBorder(
                            BorderFactory.createLineBorder(Color.GRAY, 1),
                            BorderFactory.createEmptyBorder(10, 10, 10, 10)
                    ));

                    JLabel reservationLabel = new JLabel(String.format("%d. Seat %s%d - %s - Theater %d - $%.2f",
                            i, row, seatNum, time, theaterNum, price));
                    reservationLabel.setFont(new Font("Arial", Font.PLAIN, 14));

                    reservationPanel.add(reservationLabel, BorderLayout.CENTER);
                    reservationsPanel.add(reservationPanel);
                    reservationsPanel.add(Box.createRigidArea(new java.awt.Dimension(0, 10)));
                }

                JScrollPane scrollPane = new JScrollPane(reservationsPanel);
                scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
                reservationsFrame.add(scrollPane, BorderLayout.CENTER);

                JPanel buttonPanel = new JPanel();
                JButton closeButton = new JButton("Close");
                closeButton.addActionListener(e -> reservationsFrame.dispose());
                buttonPanel.add(closeButton);
                reservationsFrame.add(buttonPanel, BorderLayout.SOUTH);

                reservationsFrame.setLocationRelativeTo(null);
                reservationsFrame.setVisible(true);
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "Error communicating with server.",
                    TITLE, JOptionPane.ERROR_MESSAGE);
        }
    }

    private void cancelReservation() {
        try {
            pw.println("VIEW_RESERVATIONS|" + currentUser);
            pw.flush();

            String response = br.readLine();
            String[] parts = response.split("\\|");

            if (parts[0].equals("EMPTY")) {
                JOptionPane.showMessageDialog(null, parts[1], TITLE, JOptionPane.INFORMATION_MESSAGE);
                return;
            }

            if (parts[0].equals("RESERVATIONS")) {
                JFrame cancelFrame = new JFrame("Cancel Reservation");
                cancelFrame.setSize(600, 400);
                cancelFrame.setLayout(new BorderLayout());

                JLabel headerLabel = new JLabel("Select Reservation to Cancel", SwingConstants.CENTER);
                headerLabel.setFont(new Font("Arial", Font.BOLD, 18));
                cancelFrame.add(headerLabel, BorderLayout.NORTH);

                JPanel reservationsPanel = new JPanel();
                reservationsPanel.setLayout(new BoxLayout(reservationsPanel, BoxLayout.Y_AXIS));

                ButtonGroup group = new ButtonGroup();
                JRadioButton[] radioButtons = new JRadioButton[parts.length - 1];

                for (int i = 1; i < parts.length; i++) {
                    String[] reservationData = parts[i].split(",");
                    String row = reservationData[0];
                    int seatNum = Integer.parseInt(reservationData[1]);
                    int theaterNum = Integer.parseInt(reservationData[2]);
                    String time = reservationData[3];
                    double price = Double.parseDouble(reservationData[4]);

                    JPanel reservationPanel = new JPanel();
                    reservationPanel.setLayout(new BorderLayout());
                    reservationPanel.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));

                    JRadioButton radioButton = new JRadioButton(String.format("Seat %s%d - %s - Theater %d - $%.2f",
                            row, seatNum, time, theaterNum, price));
                    radioButton.setFont(new Font("Arial", Font.PLAIN, 14));
                    radioButtons[i - 1] = radioButton;
                    group.add(radioButton);

                    reservationPanel.add(radioButton, BorderLayout.CENTER);
                    reservationsPanel.add(reservationPanel);
                }

                JScrollPane scrollPane = new JScrollPane(reservationsPanel);
                scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
                cancelFrame.add(scrollPane, BorderLayout.CENTER);

                JPanel buttonPanel = new JPanel();
                JButton cancelResButton = new JButton("Cancel Reservation");
                JButton closeButton = new JButton("Close");

                cancelResButton.addActionListener(e -> {
                    int selectedIndex = -1;
                    for (int i = 0; i < radioButtons.length; i++) {
                        if (radioButtons[i].isSelected()) {
                            selectedIndex = i;
                            break;
                        }
                    }

                    if (selectedIndex == -1) {
                        JOptionPane.showMessageDialog(null, "Please select a reservation to cancel.",
                                TITLE, JOptionPane.WARNING_MESSAGE);
                        return;
                    }

                    int confirm = JOptionPane.showConfirmDialog(null,
                            "Are you sure you want to cancel this reservation?",
                            TITLE, JOptionPane.YES_NO_OPTION);

                    if (confirm == JOptionPane.YES_OPTION) {
                        try {
                            pw.println("CANCEL_RESERVATION|" + currentUser + "|" + selectedIndex);
                            pw.flush();

                            String cancelResponse = br.readLine();
                            String[] cancelParts = cancelResponse.split("\\|");

                            if (cancelParts[0].equals("SUCCESS")) {
                                JOptionPane.showMessageDialog(null, cancelParts[1],
                                        TITLE, JOptionPane.INFORMATION_MESSAGE);
                                cancelFrame.dispose();
                            } else {
                                JOptionPane.showMessageDialog(null, cancelParts[0],
                                        TITLE, JOptionPane.ERROR_MESSAGE);
                            }
                        } catch (IOException ex) {
                            JOptionPane.showMessageDialog(null, "Error communicating with server.",
                                    TITLE, JOptionPane.ERROR_MESSAGE);
                        }
                    }
                });

                closeButton.addActionListener(e -> cancelFrame.dispose());

                buttonPanel.add(cancelResButton);
                buttonPanel.add(closeButton);
                cancelFrame.add(buttonPanel, BorderLayout.SOUTH);

                cancelFrame.setLocationRelativeTo(null);
                cancelFrame.setVisible(true);
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "Error communicating with server.",
                    TITLE, JOptionPane.ERROR_MESSAGE);
        }
    }
}