package william.starcave.world.entity.player;

import org.joml.Vector3f;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import william.starcave.Starcave;
import william.starcave.utility.InputManager;
import william.starcave.world.entity.Entity;

public class Player extends Entity {
    private static final Logger LOGGER = LoggerFactory.getLogger("starcave.player");

    private final Vector3f cameraPosition;
    private final Vector3f cameraDirection;
    private float pitchDeg, yawDeg;
    private final Starcave starcave;

    public Player(Starcave starcave) {
        this.starcave = starcave;
        this.cameraPosition = new Vector3f(0, 0, 0);
        this.pitchDeg = 0;
        this.yawDeg = 0;
        this.cameraDirection = new Vector3f(
                (float) (Math.cos(Math.toRadians(pitchDeg)) * Math.sin(Math.toRadians(yawDeg))),
                (float) Math.sin(Math.toRadians(pitchDeg)),
                (float) (Math.cos(Math.toRadians(pitchDeg)) * Math.cos(Math.toRadians(yawDeg)))
        );
    }

    public Vector3f getCameraPosition() {
        return cameraPosition;
    }

    public Vector3f getCameraDirection() {
        return cameraDirection;
    }

    private boolean mouseCaptured = false;

    private void updateCameraPosition() {
        double deltaX = starcave.INPUT_MANAGER.getMouseX() - starcave.INPUT_MANAGER.getLastMouseX();
        double deltaY = starcave.INPUT_MANAGER.getMouseY() - starcave.INPUT_MANAGER.getLastMouseY();
        starcave.DEBUG.setProperty("Player deltas", "%f %f".formatted(deltaX, deltaY));

        if (!mouseCaptured) {
            if (deltaX != 0.0 || deltaY != 0.0) {
                mouseCaptured = true;
            }
            getPosition().add(0, 1.8f, 0, cameraPosition);
            float pitch = (float) Math.toRadians(pitchDeg);
            float yaw = (float) Math.toRadians(yawDeg);
            cameraDirection.set(
                    (float) (Math.cos(pitch) * Math.sin(yaw)),
                    (float) Math.sin(pitch),
                    (float) (Math.cos(pitch) * Math.cos(yaw))
            ).normalize();
            return;
        }

        yawDeg = (yawDeg - (float) deltaX * 0.1f) % 360;
        pitchDeg = Math.clamp(pitchDeg - (float) deltaY * 0.1f, -89, 89);

        getPosition().add(0, 1.8f, 0, cameraPosition);

        float pitch = (float) Math.toRadians(pitchDeg);
        float yaw   = (float) Math.toRadians(yawDeg);
        starcave.DEBUG.setProperty("Player angle", "%f %f".formatted(pitchDeg, yawDeg));
        cameraDirection.set(
                (float) (Math.cos(pitch) * Math.sin(yaw)),
                (float) Math.sin(pitch),
                (float) (Math.cos(pitch) * Math.cos(yaw))
        ).normalize();
    }

    @Override
    public void update() {
        updateCameraPosition();
    }
}
