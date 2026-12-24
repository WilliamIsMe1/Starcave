package william.starcave.render;

import william.starcave.utility.FileUtilities;
import william.starsight.graphics.texture.Texture;
import william.starcave.naming.Identifier;
import william.starcave.naming.Registry;

import java.awt.image.BufferedImage;
import java.io.IOException;

public class TextureManager extends Registry<Texture> {
    public TextureManager() {
        super(64);
    }

    public void loadTexture(Identifier identifier, String path) throws IOException {
        BufferedImage img = FileUtilities.fetchImage(path);
        Texture t = new Texture(img);

        register(identifier, t);
    }

    public void loadAllTextures(){

    }

    public void cleanup() {
        for (Texture t : getEntryList()) {
            if (t != null) {
                t.cleanup();
            }
        }
    }
}
