import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.*;

public class ChatServer {
    private static final int PORT = 12345;
    private static Set<ClientHandler> clients = ConcurrentHashMap.newKeySet();
    
    public static void main(String[] args) {
        System.out.println("=== Servidor de Chat ===");
        System.out.println("Aguardando conexões na porta " + PORT + "...\n");
        
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            while (true) {
                Socket clientSocket = serverSocket.accept();
                ClientHandler clientHandler = new ClientHandler(clientSocket);
                clients.add(clientHandler);
                new Thread(clientHandler).start();
            }
        } catch (IOException e) {
            System.err.println("Erro no servidor: " + e.getMessage());
        }
    }
    
    public static void broadcast(String message, ClientHandler sender) {
        for (ClientHandler client : clients) {
            if (client != sender) {
                client.sendMessage(message);
            }
        }
    }
    
    public static void removeClient(ClientHandler client) {
        clients.remove(client);
    }
    
    static class ClientHandler implements Runnable {
        private Socket socket;
        private PrintWriter out;
        private BufferedReader in;
        private String clientName;
        
        public ClientHandler(Socket socket) {
            this.socket = socket;
        }
        
        @Override
        public void run() {
            try {
                in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                out = new PrintWriter(socket.getOutputStream(), true);
                
                out.println("Digite seu nome:");
                clientName = in.readLine();
                
                if (clientName == null || clientName.trim().isEmpty()) {
                    clientName = "Anônimo";
                }
                
                System.out.println(clientName + " conectou-se ao chat.");
                broadcast(clientName + " entrou no chat!", this);
                
                String message;
                while ((message = in.readLine()) != null) {
                    if (message.equalsIgnoreCase("/sair")) {
                        break;
                    }
                    
                    if (!message.trim().isEmpty()) {
                        String formattedMessage = clientName + ": " + message;
                        System.out.println(formattedMessage);
                        broadcast(formattedMessage, this);
                    }
                }
                
            } catch (IOException e) {
                System.err.println("Erro com cliente " + clientName + ": " + e.getMessage());
            } finally {
                disconnect();
            }
        }
        
        public void sendMessage(String message) {
            if (out != null) {
                out.println(message);
            }
        }
        
        private void disconnect() {
            try {
                if (clientName != null) {
                    System.out.println(clientName + " desconectou-se.");
                    broadcast(clientName + " saiu do chat.", this);
                }
                
                removeClient(this);
                
                if (in != null) in.close();
                if (out != null) out.close();
                if (socket != null) socket.close();
                
            } catch (IOException e) {
                System.err.println("Erro ao desconectar cliente: " + e.getMessage());
            }
        }
    }
}