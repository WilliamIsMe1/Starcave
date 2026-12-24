package william.starsight.graphics.texture;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

/**
 * Stole this code from an earlier iteration :D
 */
public class TextureAtlas {
    private static final Logger LOGGER = LoggerFactory.getLogger("starsight.atlas");

    private final QuadTreeNode root = new QuadTreeNode();

    public final String name;

    public TextureAtlas(String name) {
        root.sideLength = 8 * 256;
        this.name = name;
    }

    public TextureAtlas(String name, int sideLength) {
        if (!((sideLength != 0) && ((sideLength & (sideLength - 1)) == 0))) {
            LOGGER.error("Side length must be a power of 2!");
            throw new IllegalArgumentException("Side length must be a power of 2!"); // Should never be thrown.
        }
        root.sideLength = sideLength;
        this.name = name;
    }

    public int getSideLength() {
        return root.sideLength;
    }

    public final HashMap<String, QuadTreeNode> textures = new HashMap<>();

    public void placeTexture(String name, BufferedImage contents) {
        if (contents.getWidth() != contents.getHeight()) {
            LOGGER.error("The BufferedImage is not square.");
            throw new IllegalArgumentException("The BufferedImage is not square.");
        }
        int sideLength = contents.getWidth();
        if (!((sideLength != 0) && ((sideLength & (sideLength - 1)) == 0))) {
            LOGGER.error("Side length of child must be a power of 2!");
            throw new IllegalArgumentException("Side length must be a power of 2!");
        }

        LOGGER.trace("TextureAtlas: Getting recursive leaf nodes");
        List<QuadTreeNode> leaves = getRecursiveLeaves(root).stream()
                .filter(n -> n.contents == null) // Make sure that the node is empty
                .filter(n -> n.sideLength >= sideLength) // We're looking for smallest node that still fits
                .sorted() // Sort by size
                .toList();

        LOGGER.trace("TextureAtlas: Picking the smallest leaf node");
        var node = leaves.getFirst(); // The smallest is the first element

        // Split up nodes and dive into first one
        while (node.sideLength > sideLength) {
            node.isOccupied = true;
            node.subNode1 = new QuadTreeNode(); // Split it up :D
            node.subNode2 = new QuadTreeNode();
            node.subNode3 = new QuadTreeNode();
            node.subNode4 = new QuadTreeNode();

            int halfLength = node.sideLength / 2;

            node.subNode1.sideLength = halfLength; // Set side lengths
            node.subNode2.sideLength = halfLength;
            node.subNode3.sideLength = halfLength;
            node.subNode4.sideLength = halfLength;

            node.subNode1.leftX = node.leftX;
            node.subNode1.topY = node.topY;
            node.subNode2.leftX = node.leftX + halfLength; // Set origin
            node.subNode2.topY = node.topY;
            node.subNode3.leftX = node.leftX + halfLength;
            node.subNode3.topY = node.topY + halfLength;
            node.subNode4.leftX = node.leftX;
            node.subNode4.topY = node.topY + halfLength;

            node = node.subNode1;
        }
        node.contents = contents;
        node.isOccupied = true;
        node.name = name;

        LOGGER.trace("Placed {}", name);
        textures.put(name, node);
    }

    private static List<QuadTreeNode> getRecursiveLeaves(QuadTreeNode node) {
        if (!node.isOccupied || node.contents != null) { // Is a leaf node, either empty or content filled
            return List.of(node);
        }

        ArrayList<QuadTreeNode> pile = new ArrayList<>();
        pile.addAll(getRecursiveLeaves(node.subNode1));
        pile.addAll(getRecursiveLeaves(node.subNode2));
        pile.addAll(getRecursiveLeaves(node.subNode3));
        pile.addAll(getRecursiveLeaves(node.subNode4));

        return pile;
    }

    public static final class QuadTreeNode implements Comparable<QuadTreeNode> {
        private QuadTreeNode subNode1 = null;
        private QuadTreeNode subNode2 = null;
        private QuadTreeNode subNode3 = null;
        private QuadTreeNode subNode4 = null;
        private boolean isOccupied = false; // If either any subnodes are non-null or contents is non-null
        private BufferedImage contents = null; // Will be null if any of the above are not null
        private String name = null;

        public int getLeftX() {
            return leftX;
        }

        public int getTopY() {
            return topY;
        }

        public int getSideLength() {
            return sideLength;
        }

        private int leftX = 0;
        private int topY = 0;
        private int sideLength = 0;

        @Override
        public int compareTo(QuadTreeNode o) { // Sorts out the sizes
            return Integer.compare(sideLength, o.sideLength);
        }
    }

    public Texture flushTexture() {
        LOGGER.debug("TextureAtlas: Flushing texture");

        BufferedImage img = new BufferedImage(root.sideLength, root.sideLength, BufferedImage.TYPE_INT_ARGB); // then I can put this in :D

        List<QuadTreeNode> placements = new ArrayList<>(textures.values());

        var g = img.createGraphics();

        for (QuadTreeNode q : placements) {
            int x = q.leftX;
            int y = q.topY;
            int w = q.sideLength;
            int h = q.sideLength;

            LOGGER.trace("Placing {}x{} image {} at (x,y)=({},{})", w , h, q.name, x, y);
            g.drawImage(q.contents, x, y, w, h, null);
        }

        g.dispose();

        return new Texture(img);
    }
}
