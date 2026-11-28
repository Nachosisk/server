import java.io.*;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

public class Client2 {
    private static final int    PORT = 8080;
    private static final String HOST = "localhost";
    private static final String ROLE_RECEIVER = "RECEIVER";

    public static void main(String[] args) {
        try (Socket socket = new Socket(HOST, PORT);
             BufferedReader in = new BufferedReader(
                     new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
             PrintWriter out = new PrintWriter(
                     new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true)) {

            out.println(ROLE_RECEIVER);
            System.out.println("Ожидаю сообщение...");

            String message = in.readLine();
            System.out.println("Получено от сервера: " + message);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}