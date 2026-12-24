package william.starcave.game;

import william.starcave.Starcave;
import william.starcave.naming.Identifier;
import william.starcave.tile.TileProperties;

import static william.starcave.Starcave.NAMESPACE;

public class StarcaveTiles {
    public static final Identifier AIR = Identifier.of(NAMESPACE, "tiles/air");
    public static final Identifier DIRT = Identifier.of(NAMESPACE, "tiles/dirt");
    public static final Identifier GRASS = Identifier.of(NAMESPACE, "tiles/grass");
    public static final Identifier STONE = Identifier.of(NAMESPACE, "tiles/stone");

    public static void registerTiles(Starcave starcave) {
        Starcave.LOGGER.info("Initializing tile properties");
        starcave.TILE_REGISTRY.register(AIR, new TileProperties.Builder().dontRender().build());
        starcave.TILE_REGISTRY.register(DIRT, new TileProperties.Builder().hardness(0.2f).build());
        starcave.TILE_REGISTRY.register(GRASS, new TileProperties.Builder().hardness(0.2f).build());
        starcave.TILE_REGISTRY.register(STONE, new TileProperties.Builder().hardness(0.5f).build());
    }
}
