package william.starcave.utility;

import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import javax.imageio.ImageIO;

public class FileUtilities {
    public static BufferedImage createMissingTexture() {
        BufferedImage img = new BufferedImage(8, 8, BufferedImage.TYPE_INT_ARGB);
        final int MAGENTA = 0xFFFF00FF;
        final int BLACK   = 0xFF000000;

        for (int y = 0; y < 8; y++) {
            for (int x = 0; x < 8; x++) {
                boolean isMagenta = ((x / 4) + (y / 4)) % 2 == 0;
                img.setRGB(x, y, isMagenta ? MAGENTA : BLACK);
            }
        }
        return img;
    }

    private static final BufferedImage MISSING_TEXTURE = createMissingTexture();

    public static BufferedImage fetchImage(String name) throws IOException {
        try (InputStream in = FileUtilities.class.getResourceAsStream(name)){
            return ImageIO.read(Objects.requireNonNull(in));
        } catch (NullPointerException e) {
            return MISSING_TEXTURE;
        }
    }

    public static String fetchTextFile(String name) throws IOException {
        byte[] data = fetchBinaryFile(name);
        return new String(data, StandardCharsets.UTF_8).intern();
    }

    public static String[] fetchTextFileLines(String name) throws IOException {
        try (BufferedReader br = new BufferedReader(new InputStreamReader(Objects.requireNonNull(FileUtilities.class.getResourceAsStream(name))))) {
            List<String> lines = br.readAllLines();
            String[] linesArray = new String[lines.size()];
            lines.toArray(linesArray);
            return linesArray;
        } catch (NullPointerException e) {
            throw new IOException("File stream returned null: ", e);
        }
    }

    public static byte[] fetchBinaryFile(String name) throws IOException {
        try (InputStream in = FileUtilities.class.getResourceAsStream(name)){
            return Objects.requireNonNull(in).readAllBytes();
        } catch (NullPointerException e) {
            throw new IOException("File stream returned null: ", e);
        }
    }
}
