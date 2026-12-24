package william.starcave.tile;

import william.starcave.naming.Registry;

/// Registers all tiles in the Starcave game and creates references to each
/// tiles' properties
public class TileRegistry extends Registry<TileProperties> {
    /// Constructs a TileRegistry with 65536 tile types
    public TileRegistry() {
        super(65536);
    }
}
