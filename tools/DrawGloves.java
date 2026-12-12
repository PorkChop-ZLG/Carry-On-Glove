import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.imageio.ImageIO;

// Run from the project root with Java 21: java tools/DrawGloves.java
public class DrawGloves {
    private static final Path TEXTURES = Path.of("src/main/resources/assets/carryon_glove/textures");
    private static final String[] ICON = {
            "....##..........",
            "..##H###........",
            "..#HBHLH#.......",
            "..#LBcBL#.##....",
            "###cbcbB##H##...",
            "#H#LHLc#H#LBH#..",
            "#LHLLc#HLBLBL#..",
            ".#cccL#LbcBcL###",
            "..#bbB#cbLbcB#H#",
            "..#####cLHLcLLc#",
            ".#HLLH#cbBBbLc#.",
            ".#cwLw#bBbbBc#..",
            "..#bbB#cbBBbB#..",
            "...####HLLHLc#..",
            "......#Lwcwcb#..",
            ".......######..."
    };

    private static final String RIM = "HLcLHLcLHLcLHLcL";
    private static final String STITCHES = "bwbcbwbcbwbcbwbc";
    private static final String[] LONG_CUFF = {
            STITCHES,
            RIM,
            "BbbbBbbbBbbbBbbb",
            "bcccbccbbBBbbccb",
            "cLccLcbbbBbcbcLc",
            "ccLcccbbcbbcbccb",
            "cbccbcccbbBbbcbb",
            "bbcbbbcbBbbbBbbb"
    };

    private static int color(char pixel) {
        return switch (pixel) {
            case '.' -> 0;
            case '#' -> 0xFF301916;
            case 'B' -> 0xFF522A20;
            case 'b' -> 0xFF763922;
            case 'c' -> 0xFF9A4E29;
            case 'L' -> 0xFFC0713A;
            case 'H' -> 0xFFE59B52;
            case 'w' -> 0xFFFFD897;
            default -> throw new IllegalArgumentException("Unknown pixel " + pixel);
        };
    }

    private static void row(BufferedImage image, int x, int y, String pixels) {
        for (int i = 0; i < pixels.length(); i++) {
            image.setRGB(x + i, y, color(pixels.charAt(i)));
        }
    }

    // Cube UVs: top and bottom, then back of hand, edge, palm pad and opposite edge.
    // Mirroring the left glove keeps both pads facing inwards.
    private static void drawWearable(BufferedImage image, int u, int width) {
        for (int y = 0; y < 4; y++) {
            row(image, u + 4, y, "bbbb".substring(0, width) + "bBcB".substring(0, width));
            row(image, u + 4, y + 8, "cbcbcbcb".substring(0, 2 * width));
        }
        String[] hand = {"bbbb", "LcLc", "cLLc", "bcbc"};
        String[] edge = {"bcbb", "cLcb", "ccbb", "bcbB"};
        String[] palm = {"bbbb", "bBBc", "BBBB", "bBBb"};
        for (int y = 0; y < 4; y++) {
            String side = edge[y].substring(0, width);
            row(image, u, 4 + y, hand[y] + side + palm[y] + side);
        }
        row(image, u, 12, RIM.substring(0, 8 + width * 2));
        row(image, u, 13, STITCHES.substring(0, 8 + width * 2));
    }

    private static void save(BufferedImage image, Path path) throws IOException {
        Files.createDirectories(path.getParent());
        ImageIO.write(image, "png", path.toFile());
    }

    public static void main(String[] args) throws IOException {
        BufferedImage icon = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        if (ICON.length != 16) throw new IllegalArgumentException("Expected 16 rows");
        for (int y = 0; y < 16; y++) {
            if (ICON[y].length() != 16) throw new IllegalArgumentException("Bad row " + y);
            row(icon, 0, y, ICON[y]);
        }
        save(icon, TEXTURES.resolve("item/carryon_glove.png"));

        BufferedImage wearable = new BufferedImage(32, 16, BufferedImage.TYPE_INT_ARGB);
        drawWearable(wearable, 0, 4);
        drawWearable(wearable, 16, 3);
        save(wearable, TEXTURES.resolve("entity/carryon_glove.png"));

        // Fit the wide glove and leather cuff onto one vanilla-sized 4 x 12 x 4 arm.
        BufferedImage hand = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        hand.setRGB(0, 0, 16, 8, wearable.getRGB(0, 0, 16, 8, null, 0, 16), 0, 16);
        for (int y = 0; y < LONG_CUFF.length; y++) {
            row(hand, 0, 8 + y, LONG_CUFF[y]);
        }
        save(hand, TEXTURES.resolve("item/gloved_hand.png"));

        BufferedImage preview = new BufferedImage(320, 320, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < 320; y++) {
            for (int x = 0; x < 320; x++) {
                preview.setRGB(x, y, icon.getRGB(x / 20, y / 20));
            }
        }
        save(preview, Path.of("build/previews/carryon_glove.png"));
    }
}
