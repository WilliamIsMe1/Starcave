package william.starcave.utility;

import static org.lwjgl.glfw.GLFW.*;

public final class InputManager {
    private final boolean[] keyState             = new boolean[350];
    private final boolean[] lastKeyState         = new boolean[350];
    private final boolean[] mouseButtonState     = new boolean[8];
    private final boolean[] lastMouseButtonState = new boolean[8];

    private double mouseX = 0, mouseY = 0;
    private double lastMouseX = 0, lastMouseY = 0;

    private boolean isInitialized = false;

    public InputManager() {
    }

    public void init(long windowHandle) {
        if (isInitialized) throw new IllegalStateException("Not initialized");

        glfwSetInputMode(windowHandle, GLFW_CURSOR, GLFW_CURSOR_DISABLED);
        glfwSetKeyCallback(windowHandle, this::keyCallback);
        glfwSetMouseButtonCallback(windowHandle, this::mouseButtonCallback);
        glfwSetCursorPosCallback(windowHandle, this::cursorPosCallback);
        isInitialized = true;
    }

    private void keyCallback(long window, int key, int scancode, int action, int mods) {
        keyState[key] = action == GLFW_PRESS || action == GLFW_REPEAT;
    }

    private void mouseButtonCallback(long windowHandle, int button, int action, int mods) {
        mouseButtonState[button] = action == GLFW_PRESS;
    }

    private void cursorPosCallback(long windowHandle, double xPos, double yPos) {
        mouseX = xPos;
        mouseY = yPos;
    }

    public void update() {
        if (!isInitialized) throw new IllegalStateException("Not initialized");
        System.arraycopy(keyState, 0, lastKeyState, 0, keyState.length);
        System.arraycopy(mouseButtonState, 0, lastMouseButtonState, 0, mouseButtonState.length);
        lastMouseX = mouseX;
        lastMouseY = mouseY;
    }

    public boolean isKeyDown(int key) {
        return keyState[key];
    }

    public boolean wasKeyDown(int key) {
        return lastKeyState[key];
    }

    public boolean isMouseButtonDown(int button) {
        return mouseButtonState[button];
    }

    public boolean wasMouseButtonDown(int button) {
        return lastMouseButtonState[button];
    }

    public double getMouseX() {
        return mouseX;
    }

    public double getMouseY() {
        return mouseY;
    }

    public double getLastMouseX() {
        return lastMouseX;
    }

    public double getLastMouseY() {
        return lastMouseY;
    }

}
