package william.starcave.world.entity;

import org.joml.Vector3f;

public abstract class Entity {
    protected final Vector3f position = new Vector3f(0);
    protected final Vector3f hitboxSize = new Vector3f(0);
    protected final Vector3f velocity = new Vector3f(0);

    public Vector3f getPosition() {
        return position;
    }

    public abstract void update();
}
