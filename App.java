import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpExchange;
import java.io.*;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.Executors;

/**
 * Clock Logger — Trabalho 2 de Sistemas Operacionais
 *
 * Thread background escreve a hora atual em app.log a cada 1 segundo.
 * Servidor HTTP na porta 8080:
 *   GET /now  → hora atual
 *   GET /log  → últimas linhas do log
 */
public class App {

    private static final String LOG_FILE = "app.log";
    private static final int PORT = 8080;
    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public static void main(String[] args) throws IOException {
        // Garante que o diretório de log existe
        Path logDir = Paths.get(LOG_FILE).getParent();
        if (logDir != null) {
            Files.createDirectories(logDir);
        }

        // Inicia thread que escreve a hora a cada 1 segundo
        startLogTimer();

        // Inicia servidor HTTP
        HttpServer server = HttpServer.create(new InetSocketAddress(PORT), 0);
        server.setExecutor(Executors.newSingleThreadExecutor());

        server.createContext("/now", App::handleNow);
        server.createContext("/log", App::handleLog);

        server.start();
        System.out.println("Servidor rodando em http://localhost:" + PORT);
    }

    // ── Thread de log ──────────────────────────────────────────────

    private static void startLogTimer() {
        Thread timer = new Thread(() -> {
            while (true) {
                try {
                    String timestamp = LocalDateTime.now().format(FORMATTER);

                    // Lê o conteúdo atual
                    Path path = Paths.get(LOG_FILE);
                    String oldContent = "";
                    if (Files.exists(path)) {
                        oldContent = Files.readString(path);
                    }

                    // Escreve o novo timestamp no topo, seguido do conteúdo antigo
                    Files.writeString(path, timestamp + "\n" + oldContent);

                } catch (IOException e) {
                    System.err.println("Erro ao escrever log: " + e.getMessage());
                }

                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }, "log-timer");
        timer.setDaemon(true);
        timer.start();
    }

    // ── GET /now ───────────────────────────────────────────────────

    private static void handleNow(HttpExchange exchange) throws IOException {
        String now = LocalDateTime.now().format(FORMATTER);
        sendResponse(exchange, 200, "Hora atual: " + now + "\n");
    }

    // ── GET /log ───────────────────────────────────────────────────

    private static void handleLog(HttpExchange exchange) throws IOException {
        Path logPath = Paths.get(LOG_FILE);
        String content;

        if (Files.exists(logPath)) {
            // Lê o arquivo e retorna as primeiras 20 linhas (mais recentes)
            java.util.List<String> lines = Files.readAllLines(logPath);
            int total = lines.size();
            int end = Math.min(total, 20);
            content = "-- " + end + " linha(s) mais recente(s) de " + total + " --\n";
            content += String.join("\n", lines.subList(0, end)) + "\n";
        } else {
            content = "Arquivo de log ainda não foi criado.\n";
        }

        sendResponse(exchange, 200, content);
    }

    // ── Utilitário de resposta ─────────────────────────────────────

    private static void sendResponse(HttpExchange exchange, int status, String body)
            throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }
}
