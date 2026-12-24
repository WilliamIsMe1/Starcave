package william.starcave.game;

import william.starcave.Starcave;
import william.starcave.naming.Identifier;
import william.starcave.tile.TileProperties;
import william.starcave.tile.TileRenderBehavior;
import william.starcave.world.World;

import static william.starcave.Starcave.NAMESPACE;

public class StarcaveTiles {
    public static final Identifier AIR = Identifier.of(NAMESPACE, "tiles/air");
    public static final Identifier DIRT = Identifier.of(NAMESPACE, "tiles/dirt");
    public static final Identifier GRASS = Identifier.of(NAMESPACE, "tiles/grass");
    public static final Identifier STONE = Identifier.of(NAMESPACE, "tiles/stone");

    public static void registerTiles(Starcave starcave) {
        Starcave.LOGGER.info("Initializing tile properties");
        starcave.TILE_REGISTRY.register(AIR, new TileProperties.Builder()
                .dontRender()
                .build());
        starcave.TILE_REGISTRY.register(DIRT, new TileProperties.Builder()
                .hardness(0.2f)
                .renderBehavior(new TileRenderBehavior.TileRenderBehaviorALL_SIDES("dirt"))
                .build());
        starcave.TILE_REGISTRY.register(GRASS, new TileProperties.Builder()
                .hardness(0.2f)
                .renderBehavior(new TileRenderBehavior() {
                    @Override protected String getTextureFromSide() { return "grass_side"; }
                    @Override public String getUpTexture(World w, int x, int y, int z) { return "grass_top"; }
                    @Override public String getDownTexture(World w, int x, int y, int z) { return "dirt"; }
                })
                .build());
        starcave.TILE_REGISTRY.register(STONE, new TileProperties.Builder()
                .hardness(0.5f)
                .renderBehavior(new TileRenderBehavior.TileRenderBehaviorALL_SIDES("stone"))
                .build());
    }
}
