package william.starcave.debug;

import java.io.IOException;
import java.io.PrintWriter;

public class DebugProcess {
    private Process process;
    private PrintWriter writer;

    public void start() throws IOException {
        ProcessBuilder pb = new ProcessBuilder(
                "java",
                "-cp", System.getProperty("java.class.path"),
                "william.starcave.debug.DebugWindow"
        );
        pb.redirectErrorStream(true);
        process = pb.start();

        writer = new PrintWriter(process.getOutputStream(), true);
    }

    public void log(String msg) {
        if (writer != null) {
            writer.println(msg);
        }
    }

    public void clear() {
        if (writer != null) {
            writer.println("__CLEAR__");
        }
    }

    public void stop() {
        if (process != null) {
            writer.close();
            process.destroy();
        }
    }
}