import java.io.*;
import java.net.*;
import java.util.ArrayList;
import java.util.List;

public class MovieTheaterServer { //TODO: implement runnable, add threading so multiple users can access server at once
    public static void main(String[] args) {
        try {
            ServerSocket serverSocket = new ServerSocket(443);
            Socket clientSocket = serverSocket.accept();
            BufferedReader br = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
            PrintWriter output = new PrintWriter(clientSocket.getOutputStream());
            List<String> usernames = new ArrayList<String>();
            List<String> passwords = new ArrayList<String>();
            boolean uVerify = false;
            do {
                String line =  br.readLine();
                if (usernames.isEmpty()) {
                    usernames.add(line);

                } else {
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

                }

            } while (!uVerify);
            boolean uDo = false;
            do {
                String line =  br.readLine();
                if (passwords.isEmpty()) {
                    passwords.add(line);

                } else {
                    for (int i = 0; i < passwords.size(); i++) {
                        if (line.equals(passwords.get(i))) {
                            uDo = true;
                            output.println("N");
                            output.flush();
                            break;
                        }
                        if (i == passwords.size() - 1) {
                            passwords.add(line);
                        }
                    }

                }

            } while (!uDo);



        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
