package william.starsight.graphics.utility;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static org.lwjgl.opengl.GL33.*;

public class OpenGLUtilities {
    private static final Logger LOGGER = LoggerFactory.getLogger("starsight.opengl");

    public static void checkGLError(String place) {
        int error = glGetError();
        if (error == GL_NO_ERROR) {
            return;
        }
        LOGGER.warn("OpenGL Error {} at place: {}", error, place);
    }
}
