package william.starsight.graphics.mesh;

import org.lwjgl.system.MemoryUtil;
import william.starsight.graphics.utility.OpenGLUtilities;

import java.nio.ByteBuffer;
import java.nio.FloatBuffer;

import static org.lwjgl.opengl.GL33.*;

public class VAOMesh implements Mesh {
    private final VertexFormat vertexFormat;
    private final ByteBuffer vertexData;
    private final boolean ownsVertexData;
    private final int vertexCount;
    private int VAO = 0;
    private int VBO = 0;

    public VAOMesh(VertexFormat vertexFormat, float[] vertexData, int vertexCount) {
        this.vertexFormat = vertexFormat;
        this.vertexData = MemoryUtil.memCalloc(vertexData.length * 4);
        FloatBuffer dataView = this.vertexData.asFloatBuffer();
        int idx = 0;
        for (float f : vertexData) {
            dataView.put(idx++, f);
        }
        this.vertexCount = vertexCount;
        this.ownsVertexData = true;
    }

    public VAOMesh(VertexFormat vertexFormat, ByteBuffer vertexData, int vertexCount) {
        this.vertexFormat = vertexFormat;
        if (!vertexData.isDirect()) {
            throw new IllegalArgumentException("Indirect buffers not allowed!");
        }
        this.vertexData = vertexData;
        this.vertexCount = vertexCount;
        vertexData.limit(vertexCount * vertexFormat.getCountBytes());
        this.ownsVertexData = false;
    }

    public void upload() {
        VAO = glGenVertexArrays();
        VBO = glGenBuffers();

        int oldLimit = vertexData.limit();
        vertexData.limit(vertexCount * vertexFormat.getCountComponents());
        glBindVertexArray(VAO);
        glBindBuffer(GL_ARRAY_BUFFER, VBO);
        glBufferData(GL_ARRAY_BUFFER, vertexData, GL_STATIC_DRAW);
        vertexData.limit(oldLimit);

        vertexFormat.setupVAO(VAO);
        
        glBindBuffer(GL_ARRAY_BUFFER, 0);
        vertexData.clear();
    }

    public int getSize() {
        glBindBuffer(GL_ARRAY_BUFFER, VBO);
        int result = glGetBufferParameteri(GL_ARRAY_BUFFER, GL_BUFFER_SIZE);
        glBindBuffer(GL_ARRAY_BUFFER, 0);
        return result;
    }

    public void render() {
        glBindVertexArray(VAO);
        glDrawArrays(GL_TRIANGLES, 0, vertexCount);
    }

    public void cleanup() {
        glDeleteBuffers(VBO);
        glDeleteVertexArrays(VAO);
        if (ownsVertexData) {
            MemoryUtil.memFree(vertexData);
        }
    }
}
