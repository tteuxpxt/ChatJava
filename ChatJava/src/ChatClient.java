import java.io.*;
import java.net.*;
import java.util.Scanner;

public class ChatClient {
    private static final String SERVER_HOST = "localhost";
    private static final int SERVER_PORT = 12345;
    
    private Socket socket;
    private PrintWriter out;
    private BufferedReader in;
    private Scanner scanner;
    
    public ChatClient() {
        scanner = new Scanner(System.in);
    }
    
    public void start() {
        try {
            socket = new Socket(SERVER_HOST, SERVER_PORT);
            out = new PrintWriter(socket.getOutputStream(), true);
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            
            System.out.println("=== Chat Cliente ===");
            System.out.println("Conectado ao servidor!");
            
            Thread receiveThread = new Thread(new ReceiveHandler());
            receiveThread.start();
            
            sendMessages();
            
        } catch (UnknownHostException e) {
            System.err.println("Servidor não encontrado: " + e.getMessage());
        } catch (IOException e) {
            System.err.println("Erro de conexão: " + e.getMessage());
        } finally {
            disconnect();
        }
    }
    
    private void sendMessages() {
        try {
            String message;
            while (scanner.hasNextLine()) {
                message = scanner.nextLine();
                
                if (message.equalsIgnoreCase("/sair")) {
                    out.println(message);
                    System.out.println("Desconectando...");
                    break;
                }
                
                out.println(message);
            }
        } catch (Exception e) {
            System.err.println("Erro ao enviar mensagem: " + e.getMessage());
        }
    }
    
    private void disconnect() {
        try {
            if (scanner != null) scanner.close();
            if (in != null) in.close();
            if (out != null) out.close();
            if (socket != null) socket.close();
            System.out.println("Desconectado do servidor.");
        } catch (IOException e) {
            System.err.println("Erro ao desconectar: " + e.getMessage());
        }
    }
    
    class ReceiveHandler implements Runnable {
        @Override
        public void run() {
            try {
                String message;
                while ((message = in.readLine()) != null) {
                    System.out.println(message);
                }
            } catch (IOException e) {
                if (!socket.isClosed()) {
                    System.err.println("Conexão perdida com o servidor.");
                }
            }
        }
    }
    
    public static void main(String[] args) {
        ChatClient client = new ChatClient();
        client.start();
    }
}