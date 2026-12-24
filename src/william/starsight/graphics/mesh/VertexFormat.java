package william.starsight.graphics.mesh;

import org.jetbrains.annotations.NotNull;
import william.starsight.graphics.utility.OpenGLUtilities;

import static org.lwjgl.opengl.GL33.*;

public class VertexFormat {
    private final Attribute[] attributes;
    public VertexFormat(@NotNull Attribute... attributes) {
        assert attributes.length > 0;
        this.attributes = attributes;
    }

    public void setupVAO(int vao) {
        glBindVertexArray(vao);

        int stride = 0;
        int index = 0;
        for (Attribute a : attributes) {
            stride = a.setUpAttributeAndAdvanceStride(index, stride);
            index++;
        }

        glBindVertexArray(0);
    }

    public int getCountComponents() {
        int result = 0;
        for (Attribute a : attributes) {
            result += a.count;
        }
        return result;
    }

    public int getCountBytes() {
        int result = 0;
        for (Attribute a : attributes) {
            result += a.type.size * a.count;
        }
        return result;
    }

    public static class Attribute {
        private final Type type;
        private final int count;

        public Attribute(Type type, int count) {
            this.type = type;
            this.count = count;
        }

        int setUpAttributeAndAdvanceStride(int idx, int currentStride) {
            glEnableVertexAttribArray(idx);
            if (type == Type.INT) {
                glVertexAttribIPointer(idx, count, type.glEnum, type.size * count, currentStride);
            } else {
                glVertexAttribPointer(idx, count, type.glEnum, false, type.size * count, currentStride);
            }
            return currentStride + type.size * count;
        }

        public enum Type {
            FLOAT(GL_FLOAT, 4),
            INT(GL_INT, 4);
            final int glEnum;
            final int size;

            Type(int glEnum, int size) {
                this.glEnum = glEnum;
                this.size = size;
            }
        }
    }
}
