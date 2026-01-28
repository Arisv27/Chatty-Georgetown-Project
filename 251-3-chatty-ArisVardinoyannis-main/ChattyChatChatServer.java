import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.*;

public class ChattyChatChatServer {
    // Thread-safe set to keep track of all connected clients
    private static Set<ClientHandler> clients = ConcurrentHashMap.newKeySet();

    public static void main(String[] args) {
        // Check if a port number is provided
        if (args.length != 1) {
            System.out.println("Usage: java ChattyChatChatServer <port>");
            return;
        }

        int port = Integer.parseInt(args[0]);

        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println("Server started on port " + port);

            // Keep accepting new clients forever
            while (true) {
                Socket clientSocket = serverSocket.accept();
                ClientHandler handler = new ClientHandler(clientSocket);
                clients.add(handler);
                new Thread(handler).start(); // Handle client in a new thread
            }
        } catch (IOException e) {
            System.out.println("Server error: " + e.getMessage());
        }
    }

    // Sends a message to all clients except the sender
    static void broadcast(String message, ClientHandler sender) {
        for (ClientHandler client : clients) {
            if (client != sender) {
                client.send(message);
            }
        }
    }

    // Removes a client from the list (e.g. when disconnected)
    static void remove(ClientHandler client) {
        clients.remove(client);
    }

    // Finds all clients with a specific nickname (for /dm)
    static List<ClientHandler> getClientsWithNickname(String nick) {
        List<ClientHandler> targets = new ArrayList<>();
        for (ClientHandler c : clients) {
            if (nick.equals(c.getNickname())) {
                targets.add(c);
            }
        }
        return targets;
    }
}

class ClientHandler implements Runnable {
    private Socket socket;
    private BufferedReader in;
    private PrintWriter out;
    private String nickname;

    public ClientHandler(Socket socket) {
        this.socket = socket;
        try {
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            out = new PrintWriter(socket.getOutputStream(), true);
        } catch (IOException e) {
            System.out.println("ClientHandler error: " + e.getMessage());
        }
    }

    public String getNickname() {
        return nickname;
    }

    public void send(String message) {
        out.println(message);
    }

    @Override
    public void run() {
        try {
            String line;
            while ((line = in.readLine()) != null) {
                // Set nickname: /nick <name>
                if (line.startsWith("/nick ")) {
                    nickname = line.split(" ", 2)[1];
                    send("Nickname set to: " + nickname);
                }
                // Direct message: /dm <nick> <message>
                else if (line.startsWith("/dm ")) {
                    String[] parts = line.split(" ", 3);
                    if (parts.length >= 3) {
                        String targetNick = parts[1];
                        String msg = parts[2];
                        List<ClientHandler> targets = ChattyChatChatServer.getClientsWithNickname(targetNick);
                        for (ClientHandler target : targets) {
                            target.send("(DM from " + nickname + "): " + msg);
                        }
                    }
                }
                // Quit the chat
                else if (line.startsWith("/quit")) {
                    break;
                }
                // Regular message — broadcast it to others
                else {
                    ChattyChatChatServer.broadcast((nickname != null ? nickname : "Anonymous") + ": " + line, this);
                }
            }
        } catch (IOException e) {
            System.out.println("Client error: " + e.getMessage());
        } finally {
            try {
                socket.close();
            } catch (IOException e) {}
            ChattyChatChatServer.remove(this);
            System.out.println("Client disconnected.");
        }
    }
}
