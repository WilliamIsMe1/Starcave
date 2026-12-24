package william.starcave.world.chunk;

import william.starcave.game.StarcaveTiles;

/**
 * The Chunk class for Starcave
 */
public class Chunk {
    private final short[] tiles;
    private final byte[] metadata;
    private final byte[] flags;

    public Chunk() {
        tiles = new short[32*32*32];
        metadata = new byte[32*32*32];
        flags = new byte[32*32*32];
    }

    public Chunk(short[] tiles, byte[] metadata, byte[] flags) {
        this.tiles = tiles;
        this.metadata = metadata;
        this.flags = flags;
    }

    public static Chunk generateSuperflat(int c_x, int c_y, int c_z) {
        short[] tiles = new short[32*32*32];
        byte[] metadata = new byte[32*32*32];
        byte[] flags = new byte[32*32*32];

        int index = 0;
        int minX = c_x << 5;
        int maxX = minX + 32;
        int minY = c_y << 5;
        int maxY = minY + 32;
        int minZ = c_z << 5;
        int maxZ = minZ + 32;
        for (int x = minX; x < maxX; x++) {
            for (int y = minY; y < maxY; y++) {
                for (int z = minZ; z < maxZ; z++) {
                    if (y < -4) tiles[index] = (short) StarcaveTiles.STONE.getId();
                    else if (y < -1) tiles[index] = (short) StarcaveTiles.DIRT.getId();
                    else if (y < 0) tiles[index] = (short) StarcaveTiles.GRASS.getId();
                    else tiles[index] = (short) StarcaveTiles.AIR.getId();
                    index++;
                }
            }
        }

        return new Chunk(tiles, metadata, flags);
    }

    public short getTile(int index) {
        return this.tiles[index];
    }

    public byte getMetadata(int index) {
        return this.metadata[index];
    }

    public byte getFlags(int index) {
        return this.flags[index];
    }

    public void setTile(int index, short tileId) {
        this.tiles[index] = tileId;
    }

    public void setMetadata(int index, byte metadata) {
        this.metadata[index] = metadata;
    }

    public void setFlags(int index, byte flags) {
        this.flags[index] = flags;
    }

    public static int index(int x, int y, int z) {
        return (x & 0x1f) << 10 | (y & 0x1f) << 5 | (z & 0x1f);
    }
}
