package william.starsight.graphics.mesh;

import org.lwjgl.system.MemoryUtil;

import java.nio.FloatBuffer;
import java.nio.IntBuffer;

import static org.lwjgl.opengl.GL33.*;

public class EBOMesh implements Mesh {
    private final VertexFormat vertexFormat;
    private final FloatBuffer vertexData;
    private final IntBuffer indices;
    private final boolean ownsData;
    private final int indexCount;
    private int VAO = 0;
    private int VBO = 0;
    private int EBO = 0;

    public EBOMesh(VertexFormat vertexFormat, float[] vertexData, int[] indices) {
        this.vertexFormat = vertexFormat;
        this.vertexData = MemoryUtil.memCallocFloat(vertexData.length);
        int idx = 0;
        for (float f : vertexData) {
            this.vertexData.put(idx++, f);
        }
        this.indexCount = indices.length;
        this.indices = MemoryUtil.memCallocInt(indices.length);
        idx = 0;
        for (int i : indices) {
            this.indices.put(idx++, i);
        }
        this.ownsData = true;
    }

    public EBOMesh(VertexFormat vertexFormat, FloatBuffer vertexData, IntBuffer indices, int indexCount) {
        this.vertexFormat = vertexFormat;
        if (!vertexData.isDirect()) {
            throw new IllegalArgumentException("Indirect buffers not allowed!");
        }
        this.vertexData = vertexData;
        if (!indices.isDirect()) {
            throw new IllegalArgumentException("Indirect buffers not allowed!");
        }
        this.indices = indices;
        this.indexCount = indexCount;
        this.ownsData = false;
    }

    @Override
    public void upload() {
        VAO = glGenVertexArrays();
        VBO = glGenBuffers();
        EBO = glGenBuffers();

        glBindBuffer(GL_ARRAY_BUFFER, VBO);
        glBufferData(GL_ARRAY_BUFFER, vertexData, GL_STATIC_DRAW);

        glBindBuffer(GL_ELEMENT_ARRAY_BUFFER, EBO);
        glBufferData(GL_ELEMENT_ARRAY_BUFFER, indices, GL_STATIC_DRAW);

        vertexFormat.setupVAO(VAO);

        glBindBuffer(GL_ARRAY_BUFFER, 0);
        glBindBuffer(GL_ELEMENT_ARRAY_BUFFER, 0);
    }

    @Override
    public void render() {
        glBindVertexArray(VAO);
        glDrawElements(GL_TRIANGLES, indexCount, GL_UNSIGNED_INT, 0L);
        glBindVertexArray(0);
    }

    @Override
    public void cleanup() {
        glDeleteVertexArrays(VAO);
        glDeleteBuffers(VBO);
        glDeleteBuffers(EBO);
        if (ownsData) {
            MemoryUtil.memFree(vertexData);
            MemoryUtil.memFree(indices);
        }
    }
}
