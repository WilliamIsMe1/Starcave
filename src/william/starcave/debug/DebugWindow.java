package william.starcave.debug;

import javax.swing.*;
import java.io.BufferedReader;
import java.io.InputStreamReader;

public class DebugWindow {
    static void main(String[] args) {
        JTextArea area = new JTextArea();
        JFrame frame = new JFrame("Starcave Debug");
        frame.setSize(600, 400);
        frame.add(new JScrollPane(area));
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setVisible(true);

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(System.in))) {
            String line;
            while ((line = reader.readLine()) != null) {
                final String msg = line;
                if (line.equals("__CLEAR__")) {
                    SwingUtilities.invokeLater(() -> {
                        area.replaceRange("", 0, area.getDocument().getLength());
                        area.setCaretPosition(0);
                    });
                    continue;
                }
                SwingUtilities.invokeLater(() -> {
                    area.append(msg + "\n");
                    area.setCaretPosition(area.getDocument().getLength());
                });
            }
        } catch (Exception ignored) {}
    }
}