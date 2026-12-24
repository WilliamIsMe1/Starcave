package william.starcave.debug;

import javax.swing.*;
import java.io.ObjectInputStream;
import java.util.HashMap;
import java.util.Map;

public class DebugWindow {
    @SuppressWarnings("unchecked")
    static void main(String[] args) {
        JTextArea area = new JTextArea();
        JFrame frame = new JFrame("Starcave Debug");
        frame.setSize(600, 400);
        frame.add(new JScrollPane(area));
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setVisible(true);
        area.setLineWrap(true);

        try (ObjectInputStream stream = new ObjectInputStream(System.in)) {
            Object o;
            while ((o = stream.readObject()) != null){
                if (o instanceof HashMap<?, ?> hashMap) {
                    HashMap<String, String> properties = (HashMap<String, String>) hashMap;
                    StringBuilder printout = new StringBuilder();
                    for (Map.Entry<String,String> entry : properties.entrySet()) {
                        printout.append(entry.getKey());
                        printout.append(" : ");
                        printout.append(entry.getValue());
                        printout.append("\n");
                    }
                    SwingUtilities.invokeLater(() -> {
                        area.replaceRange("", 0, area.getDocument().getLength());
                        area.setCaretPosition(0);
                        area.append(printout + "\n");
                        area.setCaretPosition(area.getDocument().getLength());
                    });
                }
            }
        } catch (Exception ignored) {}
    }
}