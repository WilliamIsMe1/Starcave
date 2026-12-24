package william.starsight.graphics.shader;

import org.intellij.lang.annotations.Language;
import org.joml.Matrix4f;
import org.joml.Vector4f;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static org.lwjgl.opengl.GL33.*;

public class Shader {
    private static final Logger LOGGER = LoggerFactory.getLogger("starsight.shader");


    private final int programID;
    private boolean cleanedUp = false;

    public Shader(String vsName, String fsName, @Language("glsl") String vsCode, @Language("glsl") String fsCode) throws ShaderException {
        LOGGER.debug("Shader: Uploading vertex shader {}", vsName);
        int vertShader = glCreateShader(GL_VERTEX_SHADER);
        glShaderSource(vertShader, vsCode);

        LOGGER.debug("Shader: Compiling vertex shader {}", vsName);
        glCompileShader(vertShader);
        if (glGetShaderi(vertShader, GL_COMPILE_STATUS) == GL_FALSE) {
            String errorLog = glGetShaderInfoLog(vertShader);
            glDeleteShader(vertShader);
            LOGGER.error("Failed shader compilation {}", vsName);
            throw new ShaderException("Vertex shader failed to compile: " + errorLog);
        }

        LOGGER.debug("Shader: Uploading fragment shader {}", fsName);
        int fragShader = glCreateShader(GL_FRAGMENT_SHADER);
        glShaderSource(fragShader, fsCode);

        LOGGER.debug("Shader: Compiling fragment shader {}", fsName);
        glCompileShader(fragShader);
        if (glGetShaderi(fragShader, GL_COMPILE_STATUS) == GL_FALSE) {
            String errorLog = glGetShaderInfoLog(fragShader);
            glDeleteShader(vertShader);
            glDeleteShader(fragShader);
            LOGGER.error("Failed shader compilation {}", fsName);
            throw new ShaderException("Fragment shader failed to compile: " + errorLog);
        }

        LOGGER.debug("Shader: Linking shader");
        programID = glCreateProgram();
        glAttachShader(programID, vertShader);
        glAttachShader(programID, fragShader);
        glLinkProgram(programID);
        glDeleteShader(vertShader);
        glDeleteShader(fragShader);

        if (glGetProgrami(programID, GL_LINK_STATUS) == GL_FALSE) {
            String errorLog = glGetProgramInfoLog(programID);
            glDeleteProgram(programID);
            LOGGER.error("Failed shader linking");
            throw new ShaderException("Shader program failed to link: " + errorLog);
        }

    }

    public void bind() {
        if (cleanedUp)
            throw new ShaderException("This shader is unusable!");
        glUseProgram(programID);
    }

    public void unbind() {
        glUseProgram(0);
    }

    public void cleanup() {
        LOGGER.debug("Cleaning up shader {}", programID);
        if (cleanedUp) {
            LOGGER.warn("Do not attempt double-cleanup on shader {}", programID);
            return; // Already done
        }
        cleanedUp = true;
        glDeleteProgram(programID);
    }

    public void setUniform(String name, int value) {
        int location = glGetUniformLocation(programID, name);
        glUniform1i(location, value);
    }

    public void setUniform(String name, float value) {
        int location = glGetUniformLocation(programID, name);
        glUniform1f(location, value);
    }

    public void setUniform(String name, Vector4f value) {
        int location = glGetUniformLocation(programID, name);
        glUniform4f(location, value.x, value.y, value.z, value.w);
    }

    private static final float[] transferBuffer = new float[16];
    public void setUniform(String name, Matrix4f value) {
        int location = glGetUniformLocation(programID, name);
        glUniformMatrix4fv(location, false, value.get(transferBuffer)); // This may work. I like this style
    }
}

