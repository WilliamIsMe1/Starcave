package william.starcave.debug;

import java.io.IOException;
import java.io.ObjectOutputStream;
import java.io.PrintWriter;
import java.util.HashMap;

public class DebugProcess {
    private Process process;
    private ObjectOutputStream writer;
    private final HashMap<String, String> debugObject = new HashMap<>();

    public void start() throws IOException {
        ProcessBuilder pb = new ProcessBuilder(
                "java",
                "-cp", System.getProperty("java.class.path"),
                "william.starcave.debug.DebugWindow"
        );
        pb.redirectErrorStream(true);
        process = pb.start();

        writer = new ObjectOutputStream(process.getOutputStream());
    }

    public void setProperty(String name, String value) {
        debugObject.put(name, value);
    }

    public void push() {
        if (writer != null) {
            try {
                writer.reset();
                writer.writeObject(debugObject);
                writer.flush(); // Claude reminded me here. I need to have a list of things to remember before bringing dumb questions to AI.
            } catch (Exception ignored) {
            }
        }
    }

    public void stop() throws IOException {
        if (process != null) {
            writer.close();
            process.destroy();
        }
    }
}