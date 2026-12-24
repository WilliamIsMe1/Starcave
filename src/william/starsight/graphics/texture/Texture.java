package william.starsight.graphics.texture;

import org.lwjgl.system.MemoryUtil;

import java.awt.image.BufferedImage;
import java.nio.ByteBuffer;

import static org.lwjgl.opengl.GL33.*;

public class Texture {
    protected int textureID;
    protected final int width;
    protected final int height;
    protected final BufferedImage buf;

    public Texture(BufferedImage buf) {
        this.buf = buf;
        this.width = buf.getWidth();
        this.height = buf.getHeight();
    }

    public int width() {
        return width;
    }

    public int height() {
        return height;
    }

    public void upload() {
        ByteBuffer data = null;
        try {
            data = MemoryUtil.memAlloc(width*height*4);
            int data_ptr = 0;
            for (int y = height - 1; y >= 0; y--) {
                for (int x = 0; x < width; x++) {
                    int value = buf.getRGB(x, y); // TYPE_ARGB
                    data.put((byte) ((value >> 16) & 0xff)); // R
                    data.put((byte) ((value >> 8) & 0xff)); // G
                    data.put((byte) ((value) & 0xff)); // B
                    data.put((byte) ((value >> 24) & 0xff)); // A
                }
            }
            data.flip();

            textureID = glGenTextures();

            glBindTexture(GL_TEXTURE_2D, textureID);

            glPixelStorei(GL_UNPACK_ALIGNMENT, 1);

            glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_S, GL_REPEAT);
            glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_T, GL_REPEAT);
            glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MIN_FILTER, GL_NEAREST_MIPMAP_NEAREST);
            glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MAG_FILTER, GL_NEAREST);

            glTexImage2D(GL_TEXTURE_2D, 0, GL_RGBA8, width, height, 0,
                    GL_RGBA, GL_UNSIGNED_BYTE, data);

            glGenerateMipmap(GL_TEXTURE_2D);

            glBindTexture(GL_TEXTURE_2D, 0);
        } finally {
            MemoryUtil.memFree(data);
        }
    }

    public int[] getTextureSizeFromGPU() {
        if (textureID == 0) return new int[]{0, 0};

        int[] width  = new int[1];
        int[] height = new int[1];

        int previous = glGetInteger(GL_TEXTURE_BINDING_2D);
        glBindTexture(GL_TEXTURE_2D, textureID);

        glGetTexLevelParameteriv(GL_TEXTURE_2D, 0, GL_TEXTURE_WIDTH,  width);
        glGetTexLevelParameteriv(GL_TEXTURE_2D, 0, GL_TEXTURE_HEIGHT, height);

        glBindTexture(GL_TEXTURE_2D, previous);

        return new int[]{width[0], height[0]};
    }

    public void bind() {
        glActiveTexture(GL_TEXTURE0);
        glBindTexture(GL_TEXTURE_2D, textureID);
    }

    public void unbind() {
        glActiveTexture(GL_TEXTURE0);
        glBindTexture(GL_TEXTURE_2D, 0);
    }

    public void cleanup() {
        glDeleteTextures(textureID);
    }

}
