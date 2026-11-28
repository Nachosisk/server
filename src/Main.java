import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

public class Main {
    private static final int PORT = 8080;
    private static final String ROLE_SENDER   = "SENDER";
    private static final String ROLE_RECEIVER = "RECEIVER";
    private static final String ACK_OK        = "OK";

    private static final BlockingQueue<String> toReceiver = new LinkedBlockingQueue<>();

    public static void main(String[] args) throws IOException {
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            System.out.println("Сервер запущен на порту " + PORT);
            while (true) {
                Socket client = serverSocket.accept();
                new Thread(() -> handleClient(client)).start();
            }
        }
    }

    private static void handleClient(Socket client) {
        try (client) {
            System.out.println("Подключился: " + client.getRemoteSocketAddress());

            BufferedReader in = new BufferedReader(
                    new InputStreamReader(client.getInputStream(), StandardCharsets.UTF_8));
            PrintWriter out = new PrintWriter(
                    new OutputStreamWriter(client.getOutputStream(), StandardCharsets.UTF_8), true);

            String role = in.readLine();
            if (role == null) return;

            switch (role) {
                case ROLE_RECEIVER -> runReceiver(client, out);
                case ROLE_SENDER   -> runSender(client, in, out);
                default -> out.println("ERROR: неизвестная роль: " + role);
            }
        } catch (IOException | InterruptedException e) {
            System.err.println("Ошибка клиента: " + e.getMessage());
        }
    }

    private static void runReceiver(Socket client, PrintWriter out) throws InterruptedException {
        System.out.println("Получатель зарегистрирован: " + client.getRemoteSocketAddress());
        while (!client.isClosed()) {
            String msg = toReceiver.take();
            out.println(msg);
            System.out.println("Переслано получателю: " + msg);
        }
    }

    private static void runSender(Socket client, BufferedReader in, PrintWriter out)
            throws IOException, InterruptedException {
        System.out.println("Отправитель зарегистрирован: " + client.getRemoteSocketAddress());
        String line;
        while ((line = in.readLine()) != null) {
            toReceiver.put(line);
            out.println(ACK_OK);
            System.out.println("Принято от отправителя: " + line);
        }
    }
}