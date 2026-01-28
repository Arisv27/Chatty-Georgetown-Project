import java.io.*;
import java.net.*;

public class ChattyChatChatClient {
    public static void main(String[] args) {
        // Make sure the user provides host and port
        if (args.length != 2) {
            System.out.println("Usage: java ChattyChatChatClient <host> <port>");
            return;
        }

        String host = args[0];
        int port = Integer.parseInt(args[1]);

        try (
            // Set up socket connection and input/output streams
            Socket socket = new Socket(host, port);
            BufferedReader userIn = new BufferedReader(new InputStreamReader(System.in));
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true)
        ) {
            System.out.println("Connected to server at " + host + ":" + port);

            // Separate thread to listen for messages from the server
            new Thread(() -> {
                String line;
                try {
                    while ((line = in.readLine()) != null) {
                        System.out.println(line);
                    }
                } catch (IOException e) {
                    System.out.println("Disconnected from server.");
                }
            }).start();

            // Read user input and send it to the server
            String input;
            while ((input = userIn.readLine()) != null) {
                out.println(input);

                // Quit if user types /quit
                if (input.startsWith("/quit")) break;
            }

        } catch (IOException e) {
            System.out.println("Connection error: " + e.getMessage());
        }
    }
}
