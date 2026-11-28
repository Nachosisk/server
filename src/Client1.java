import java.io.*;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

public class Client1 {
    private static final int    PORT = 8080;
    private static final String HOST = "localhost";
    private static final String ROLE_SENDER = "SENDER";

    public static void main(String[] args) {
        try (Socket socket = new Socket(HOST, PORT);
             BufferedReader in = new BufferedReader(
                     new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
             PrintWriter out = new PrintWriter(
                     new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true)) {

            out.println(ROLE_SENDER);

            String message = "Привет";
            out.println(message);
            System.out.println("Отправлено серверу: " + message);

            String ack = in.readLine();
            System.out.println("Ответ сервера: " + ack);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}