package william.starcave.render;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import william.starcave.Starcave;
import william.starcave.naming.Identifier;
import william.starcave.naming.Registry;
import william.starcave.utility.FileUtilities;
import william.starsight.graphics.shader.Shader;

import java.io.IOException;

public class ShaderManager extends Registry<Shader> {
    private static final Logger LOGGER = LoggerFactory.getLogger("starcave.resources");

    public ShaderManager() {
        super(256);
    }

    public void loadAllShaders() {
        Shader TERRAIN_SHADER;
        try {
            TERRAIN_SHADER = new Shader("terrain.vert", "terrain.frag", FileUtilities.fetchTextFile("/shaders/terrain.vert"), FileUtilities.fetchTextFile("/shaders/terrain.frag"));
        } catch (IOException e) {
            LOGGER.warn("Exception when fetching shader: {}", e.getMessage());
            LOGGER.warn("Defaulting to fallback shader");
            TERRAIN_SHADER = new Shader("terrain", "terrain", """
                    #version 330
                    
                    layout(location = 0) in vec3 pos;
                    layout(location = 1) in vec2 uv;
                    
                    uniform mat4 Model;
                    uniform mat4 ViewProjection;
                    
                    out vec2 out_uv;
                    
                    void main() {
                        out_uv = uv;
                        gl_Position = Model * ViewProjection * vec4(pos, 1.0);
                    }
                    """, """
                    #version 330
                    
                    in vec2 out_uv;
                    
                    uniform sampler2D block_texture;
                    
                    out vec4 frag_color;
                    
                    void main() {
                        frag_color = texture(block_texture, out_uv);
                    }
                    """);
        }
        register(Identifier.of(Starcave.NAMESPACE, "shaders/terrain"), TERRAIN_SHADER);
    }

    public void cleanup() {
        for (Shader s : getEntryList()) {
            if (s != null) {
                s.cleanup();
            }
        }
    }
}
