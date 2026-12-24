package william.starsight;

import org.lwjgl.opengl.GL;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import william.starcave.utility.InputManager;

import static org.lwjgl.glfw.GLFW.*;
import static org.lwjgl.opengl.GL33.*;

public class Window {
    private static final Logger LOGGER = LoggerFactory.getLogger("starsight.window");
    private static int windowCount = 0;
    private final InputManager inputManager;

    private int width, height;
    private final WindowSizeManager sizeManager;
    private String title;

    private long windowHandle = 0L;

    public Window(int width, int height, String title, InputManager inputManager) {
        this.width = width;
        this.height = height;
        this.title = title;
        this.inputManager = inputManager;
        this.sizeManager = new WindowSizeManager();
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public void setWidth(int width) {
        this.width = width;
        glfwSetWindowSize(windowHandle, width, height);
    }

    public void setHeight(int height) {
        this.height = height;
        glfwSetWindowSize(windowHandle, width, height);

    }

    public void setTitle(String title) {
        this.title = title;
        glfwSetWindowTitle(windowHandle, title);
    }

    public void init() {
        if (windowCount == 0) {
            LOGGER.debug("Initializing GLFW version {}", glfwGetVersionString());
            if (!glfwInit()) {
                LOGGER.error("GLFW failed to initialize");
                throw new IllegalStateException("GLFW failed to initialize");
            }
            windowCount++;
        }

        LOGGER.debug("Creating OpenGL 3.3 context");
        glfwWindowHint(GLFW_CONTEXT_VERSION_MAJOR, 3);
        glfwWindowHint(GLFW_CONTEXT_VERSION_MINOR, 3);

        glfwWindowHint(GLFW_OPENGL_PROFILE, GLFW_OPENGL_CORE_PROFILE);
        glfwWindowHint(GLFW_OPENGL_FORWARD_COMPAT, GLFW_TRUE);

        LOGGER.debug("Creating window with dimensions {} by {} with title {}", width, height, title);
        windowHandle = glfwCreateWindow(width, height, title, 0, 0);

        glfwSetCursorPos(windowHandle, width / 2.0, height / 2.0);

        inputManager.init(windowHandle);
        sizeManager.init(windowHandle);

        glfwMakeContextCurrent(windowHandle);
        glfwSwapInterval(0);
        GL.createCapabilities();
        glEnable(GL_DEPTH_TEST);
        glEnable(GL_CULL_FACE);

    }

    private double oldTime = 0.0;
    public void loop(Runnable inside) {
        while (!glfwWindowShouldClose(windowHandle)) {
            glfwPollEvents();
            glClear(GL_COLOR_BUFFER_BIT | GL_DEPTH_BUFFER_BIT);
            inside.run();
            glfwSwapBuffers(windowHandle);
            inputManager.update();
            double currentTime = glfwGetTime();
            double deltaTime = currentTime - oldTime;
            oldTime = currentTime;

            double targetFrameTime = 1.0 / 60.0; // seconds
            if (deltaTime < targetFrameTime) {
                double sleepTime = targetFrameTime - deltaTime; // seconds
                try {
                    Thread.sleep((long) (sleepTime * 1000.0)); // convert to ms here
                } catch (InterruptedException _) {
                }
            }
        }
    }

    public void cleanup() {
        LOGGER.debug("Closing window");
        glfwDestroyWindow(windowHandle);
        windowCount--;
        if (windowCount == 0) {
            LOGGER.debug("Terminating GLFW");
            glfwTerminate();
        }
    }

    private class WindowSizeManager {
        private void init(long windowHandle) {
            glfwSetWindowSizeCallback(windowHandle, this::windowSizeCallback);
        }

        private void windowSizeCallback(long windowHandle, int newWidth, int newHeight) {
            width = newWidth;
            height = newHeight;
            glViewport(0, 0, width, height);
        }
    }
}
