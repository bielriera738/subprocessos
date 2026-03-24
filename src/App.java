import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;

public class App {
    public static void main(String[] args) {
        if (args.length == 0) {
            printUsage();
            return;
        }

        String action = args[0].toLowerCase();
        try {
            switch (action) {
                case "dir":
                case "list":
                    executeCommand(getDirectoryListCommand());
                    break;
                case "echo":
                    if (args.length < 2) {
                        System.err.println("Missing text to echo.");
                        printUsage();
                        return;
                    }
                    executeCommand(getEchoCommand(args));
                    break;
                case "childjava":
                    int n = args.length > 1 ? Integer.parseInt(args[1]) : 10;
                    spawnChildJavaFibonacci(n);
                    break;
                case "fib":
                    fibonacciMode(args);
                    break;
                default:
                    System.err.println("Unknown action: " + action);
                    printUsage();
                    break;
            }
        } catch (Exception e) {
            System.err.println("Error running subprocess: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void printUsage() {
        System.out.println("Subprocessos Java Demo\n");
        System.out.println("Uso:");
        System.out.println("  java App list               -> lista archivos/directorios");
        System.out.println("  java App echo <texto>       -> muestra <texto> usando un subproceso");
        System.out.println("  java App childjava <n>      -> calcula Fibonacci(n) en un subproceso Java");
    }

    private static List<String> getDirectoryListCommand() {
        if (System.getProperty("os.name").toLowerCase().contains("win")) {
            return Arrays.asList("cmd", "/c", "dir");
        } else {
            return Arrays.asList("ls", "-la");
        }
    }

    private static List<String> getEchoCommand(String[] args) {
        String message = String.join(" ", Arrays.copyOfRange(args, 1, args.length));
        if (System.getProperty("os.name").toLowerCase().contains("win")) {
            return Arrays.asList("cmd", "/c", "echo " + message);
        } else {
            return Arrays.asList("echo", message);
        }
    }

    private static void executeCommand(List<String> command) throws IOException, InterruptedException {
        System.out.println("Ejecutando: " + String.join(" ", command));

        ProcessBuilder builder = new ProcessBuilder(command);
        builder.redirectErrorStream(true);

        Process process = builder.start();
        try (InputStream inputStream = process.getInputStream();
             BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream))) {
            String line;
            while ((line = reader.readLine()) != null) {
                System.out.println(line);
            }
        }

        boolean finished = process.waitFor(30, TimeUnit.SECONDS);
        if (!finished) {
            process.destroyForcibly();
            throw new IllegalStateException("El subproceso no terminó en 30 segundos y fue forzado a cerrar");
        }

        System.out.println("Código de salida: " + process.exitValue());
    }

    private static void spawnChildJavaFibonacci(int n) throws IOException, InterruptedException {
        String javaBin = System.getProperty("java.home") + "/bin/java";
        if (System.getProperty("os.name").toLowerCase().contains("win")) {
            javaBin = javaBin.replace('/', '\\');
        }

        List<String> command = new ArrayList<>();
        command.add(javaBin);
        command.add("-cp");
        command.add(System.getProperty("java.class.path"));
        command.add(App.class.getName());
        command.add("fib");
        command.add(String.valueOf(n));

        System.out.println("Lanzando subproceso Java: " + String.join(" ", command));

        ProcessBuilder builder = new ProcessBuilder(command);
        builder.redirectErrorStream(true);

        Process process = builder.start();
        try (InputStream inputStream = process.getInputStream();
             BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream))) {
            String line;
            while ((line = reader.readLine()) != null) {
                System.out.println("[hijo] " + line);
            }
        }

        if (!process.waitFor(30, TimeUnit.SECONDS)) {
            process.destroyForcibly();
            throw new IllegalStateException("Subprocesso hijo no finalizó en tiempo");
        }

        System.out.println("Subprocesso hijo finalizado con código de salida: " + process.exitValue());
    }

    public static void fibonacciMode(String[] args) {
        if (args.length < 2) {
            System.err.println("El modo fib requiere un argumento n");
            System.exit(1);
        }
        int n = Integer.parseInt(args[1]);
        long result = fibonacci(n);
        System.out.println("Fibonacci(" + n + ") = " + result);
    }

    private static long fibonacci(int n) {
        if (n <= 1) return n;
        long a = 0, b = 1;
        for (int i = 2; i <= n; i++) {
            long next = a + b;
            a = b;
            b = next;
        }
        return b;
    }
}

