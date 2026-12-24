package william.starcave.tile;

public class TileProperties {
    private final float hardness;
    private final boolean render;
    private final TileBehavior behavior;
    private final TileRenderBehavior renderBehavior;

    private TileProperties(float hardness, boolean render, TileBehavior behavior, TileRenderBehavior renderBehavior) {
        this.hardness = hardness;
        this.render = render;
        this.behavior = behavior;
        this.renderBehavior = renderBehavior;
    }

    public float getHardness() {
        return hardness;
    }

    public boolean doesRender() {
        return render;
    }

    public TileBehavior getBehavior() {
        return behavior;
    }

    public TileRenderBehavior getRenderBehavior() {
        return renderBehavior;
    }

    public static class Builder {
        private float hardness = 0.0f;
        private boolean render = true;
        private TileBehavior behavior = TileBehavior.NONE;
        private TileRenderBehavior renderBehavior = TileRenderBehavior.NONE;

        public Builder hardness(float hardness) {
            this.hardness = hardness;
            return this;
        }

        public Builder dontRender() {
            this.render = false;
            return this;
        }

        public Builder behavior(TileBehavior behavior) {
            this.behavior = behavior;
            return this;
        }

        public Builder renderBehavior(TileRenderBehavior renderBehavior) {
            this.renderBehavior = renderBehavior;
            return this;
        }

        public TileProperties build() {
            return new TileProperties(hardness, render, behavior, renderBehavior);
        }
    }
}
