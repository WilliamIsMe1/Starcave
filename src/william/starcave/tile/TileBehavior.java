package william.starcave.tile;

import william.starcave.world.World;

public abstract class TileBehavior {
    public static final TileBehavior NONE = new TileBehaviorNONE();

    public void onTilePlace(World world, int x, int y, int z) {
    }

    public void onTileBreak(World world, int x, int y, int z) {
    }

    private static class TileBehaviorNONE extends TileBehavior {
    }
}
