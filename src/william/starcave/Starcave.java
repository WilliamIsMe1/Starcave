package william.starcave;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import william.starcave.debug.DebugProcess;
import william.starcave.game.StarcaveTiles;
import william.starcave.render.*;
import william.starcave.tile.TileRegistry;
import william.starcave.utility.*;
import william.starcave.world.World;
import william.starsight.Window;

import java.io.IOException;

public class Starcave implements Runnable {
    public static final String VERSION = "1.0.0-alpha";
    public static final String NAMESPACE = "starcave";
    public static final Logger LOGGER = LoggerFactory.getLogger("starcave");

    private final World world;
    private final Renderer worldRenderer;
    public final TextureManager TEXTURE_MANAGER;
    public final AtlasManager ATLAS_MANAGER;
    public final ShaderManager SHADER_MANAGER;
    public final TileRegistry TILE_REGISTRY;

    public final InputManager INPUT_MANAGER;
    public final Window WINDOW;
    public final DebugProcess DEBUG;

    private static boolean instanceExists = false;

    public Starcave() {
        if (instanceExists) {
            throw new IllegalStateException("HECK NAH GET OUTTA HERE");
        }
        instanceExists = true;
        INPUT_MANAGER = new InputManager();
        WINDOW = new Window(800, 600, "Starcave", INPUT_MANAGER);
        DEBUG = new DebugProcess();
        TEXTURE_MANAGER = new TextureManager();
        ATLAS_MANAGER = new AtlasManager(TEXTURE_MANAGER);
        SHADER_MANAGER = new ShaderManager();
        TILE_REGISTRY = new TileRegistry();
        world = new World(this);
        worldRenderer = new WorldRenderer(this, world);
    }

    @Override
    public void run() {
        LOGGER.info("Starting Starcave version {}", VERSION);
        try {
            init();
            loop();
        } finally {
            cleanup();
        }
    }

    private void init() {
        try {
            DEBUG.start();
        } catch (IOException e) {
            LOGGER.warn("Debug window process failed to start");
        }
        StarcaveTiles.registerTiles(this);

        WINDOW.init();

        try {
            loadResources();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        world.generateSuperflat();
        worldRenderer.init();
    }

    private void loadResources() throws IOException {
        TEXTURE_MANAGER.loadAllTextures();
        SHADER_MANAGER.loadAllShaders();
        ATLAS_MANAGER.loadAllAtlases();
    }

    private void loop() {
        WINDOW.loop(() -> {
            update();
            render();
        });
    }

    private void update() {
        world.update();
        DEBUG.push();
    }

    private void render() {
        worldRenderer.render();
    }

    private void cleanup() {
        LOGGER.info("Cleaning up resources");
        TEXTURE_MANAGER.cleanup();
        SHADER_MANAGER.cleanup();
        try {
            DEBUG.stop();
        } catch (Exception ignored) {}
        WINDOW.cleanup();
        instanceExists = false;
    }
}
