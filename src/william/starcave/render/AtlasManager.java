package william.starcave.render;

import william.starcave.Starcave;
import william.starcave.naming.Identifier;
import william.starcave.naming.Registry;
import william.starcave.utility.FileUtilities;
import william.starsight.graphics.texture.Texture;
import william.starsight.graphics.texture.TextureAtlas;

import java.io.IOException;

public class AtlasManager extends Registry<TextureAtlas> {
    private final TextureManager textureManager;

    public AtlasManager(TextureManager textureManager) {
        super(64);
        this.textureManager = textureManager;
    }

    public void loadAllAtlases() throws IOException {
        TextureAtlas TERRAIN_ATLAS = new TextureAtlas("terrain", 32);

        TERRAIN_ATLAS.placeTexture("dirt", FileUtilities.fetchImage("/textures/dirt.png"));
        TERRAIN_ATLAS.placeTexture("grass_side", FileUtilities.fetchImage("/textures/grass_side.png"));
        TERRAIN_ATLAS.placeTexture("grass_top", FileUtilities.fetchImage("/textures/grass_top.png"));
        TERRAIN_ATLAS.placeTexture("stone", FileUtilities.fetchImage("/textures/stone.png"));
        TERRAIN_ATLAS.placeTexture("missing_texture", FileUtilities.createMissingTexture());

        Texture TERRAIN_ATLAS_TEXTURE = TERRAIN_ATLAS.flushTexture();
        TERRAIN_ATLAS_TEXTURE.upload();

        textureManager.register(Identifier.of(Starcave.NAMESPACE, "textures/atlas/terrain"), TERRAIN_ATLAS_TEXTURE);

        register(Identifier.of("starcave", "atlas/terrain"), TERRAIN_ATLAS);
    }
}
