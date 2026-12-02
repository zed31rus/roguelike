import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;

public class KeyReader {
    private static final boolean WINDOWS =
            System.getProperty("os.name").toLowerCase().contains("win");

    private boolean raw = false;
    private boolean closed = false;
    private InputStream rawInput;
    private BufferedReader lineInput;
    private String savedTerminalState;
    private Process keyProcess;

    public KeyReader() {
        try {
            if (WINDOWS) {
                raw = startWindows();
            } else {
                raw = startUnix();
            }
        } catch (Exception e) {
            raw = false;
        }

        if (raw) {
            Runtime.getRuntime().addShutdownHook(new Thread(this::close));
        } else {
            startLineMode();
        }
    }

    private void startLineMode() {
        lineInput = new BufferedReader(new InputStreamReader(System.in));
        System.out.println("Мгновенное управление недоступно: после клавиши нажимайте Enter.");
    }

    private boolean startUnix() throws Exception {
        Process get = new ProcessBuilder("sh", "-c", "stty -g < /dev/tty").start();
        String state = new BufferedReader(new InputStreamReader(get.getInputStream())).readLine();
        if (get.waitFor() != 0 || state == null) {
            return false;
        }
        Process set = new ProcessBuilder("sh", "-c", "stty -icanon -echo min 1 < /dev/tty").start();
        if (set.waitFor() != 0) {
            return false;
        }
        savedTerminalState = state.trim();
        rawInput = System.in;
        return true;
    }

    private boolean startWindows() throws Exception {
        String script = "while($true){$k=[Console]::ReadKey($true);"
                + "[Console]::Out.Write($k.KeyChar);[Console]::Out.Flush()}";
        ProcessBuilder builder = new ProcessBuilder("powershell", "-NoProfile", "-Command", script);
        builder.redirectInput(ProcessBuilder.Redirect.INHERIT);
        builder.redirectError(ProcessBuilder.Redirect.DISCARD);
        keyProcess = builder.start();
        rawInput = keyProcess.getInputStream();
        return true;
    }

    public char readKey() {
        try {
            if (raw) {
                int c = rawInput.read();
                if (c != -1) {
                    return (char) c;
                }
                if (!WINDOWS) {
                    return 'q';
                }
                raw = false;
                startLineMode();
            }

            String line = lineInput.readLine();
            if (line == null) {
                return 'q';
            }
            line = line.trim();
            return line.isEmpty() ? ' ' : line.charAt(0);
        } catch (IOException e) {
            return 'q';
        }
    }

    public void clearScreen() {
        if (!raw) {
            System.out.println("\n\n\n");
            return;
        }
        try {
            if (WINDOWS) {
                new ProcessBuilder("cmd", "/c", "cls").inheritIO().start().waitFor();
            } else {
                System.out.print("\033[H\033[2J");
                System.out.flush();
            }
        } catch (Exception e) {
            System.out.println("\n\n\n");
        }
    }

    public synchronized void close() {
        if (closed) {
            return;
        }
        closed = true;
        try {
            if (savedTerminalState != null) {
                new ProcessBuilder("sh", "-c", "stty " + savedTerminalState + " < /dev/tty")
                        .start().waitFor();
            }
            if (keyProcess != null) {
                keyProcess.destroy();
            }
        } catch (Exception e) {
        }
    }
}
