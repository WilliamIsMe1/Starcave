package william.starcave.tile;

import william.starcave.world.World;

public abstract class TileRenderBehavior {
    public static final TileRenderBehavior NONE = new TileRenderBehaviorNONE();

    protected String getTextureFromSide() {
        return "missing_texture";
    }
    public String getNorthTexture(World world, int x, int y, int z) {
        return getTextureFromSide();
    }
    public String getSouthTexture(World world, int x, int y, int z) {
        return getTextureFromSide();
    }
    public String getEastTexture(World world, int x, int y, int z) {
        return getTextureFromSide();
    }
    public String getWestTexture(World world, int x, int y, int z) {
        return getTextureFromSide();
    }
    public String getUpTexture(World world, int x, int y, int z) {
        return getTextureFromSide();
    }
    public String getDownTexture(World world, int x, int y, int z) {
        return getTextureFromSide();
    }

    private static class TileRenderBehaviorNONE extends TileRenderBehavior {
    }

    public static class TileRenderBehaviorALL_SIDES extends TileRenderBehavior {
        private final String texture;
        public TileRenderBehaviorALL_SIDES(String texture) {
            this.texture = texture;
        }

        @Override
        protected String getTextureFromSide() {
            return texture;
        }
    }
}
