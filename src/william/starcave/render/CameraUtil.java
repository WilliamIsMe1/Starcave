package william.starcave.render;

import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector3fc;

public class CameraUtil {
    private CameraUtil() {
    }

    private static final Vector3f TEMP_VECTOR1 = new Vector3f(); // is thread safety worth it or is this just dumb?
    private static final Vector3fc WORLD_UP = new Vector3f(0, 1, 0);

    public static Matrix4f getView(Vector3f position, Vector3f direction, Matrix4f dest) {
        return dest.identity().lookAt(position, TEMP_VECTOR1.set(position).add(direction), WORLD_UP, dest);
    }

    public static Matrix4f getView(Vector3f position, Vector3f direction) {
        return getView(position, direction, new Matrix4f());
    }
}
