package sophisticated.building;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import sophisticated.building.utilities.Color;
import sophisticated.building.gui.ScreenElement;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

/**
 * Icon definitions for the mod's GUI.
 */
public class AllIcons implements ScreenElement {
    
    public static final Identifier ICON_ATLAS = SophisticatedBuilding.asResource("textures/gui/icons.png");
    /** The 7.0.0 sheet (same layout): the wheel's "classic" icon style draws its mode icons from it. */
    public static final Identifier CLASSIC_ICON_ATLAS = SophisticatedBuilding.asResource("textures/gui/icons_classic.png");
    public static final int ICON_ATLAS_SIZE = 256;

    /** The texture gui/<file>.png of the art variant chosen in the client config (wheel.buttonIcons). */
    public static Identifier variant(String file) {
        return SophisticatedBuilding.asResource("textures/gui/variants/" + ClientConfig.wheel.buttonIcons.get() + "/" + file + ".png");
    }

    private static int x = 0, y = -1;
    private int iconX;
    private int iconY;
    
    public static final AllIcons
    I_SETTINGS = newRow(),
    I_UNDO = next(),
    I_REDO = next(),
    I_REPLACE = next(),
    I_REPLACE_AIR = next(),
    I_REPLACE_BLOCKS_AND_AIR = next(),
    I_REPLACE_BLOCKS = next(),
    I_REPLACE_OFFHAND_FILTERED = next(),
    I_PROTECT_TILE_ENTITIES = next();

    
    public static final AllIcons
    I_DISABLE = newRow(),
    I_SINGLE = next(),
    I_LINE = next(),
    I_WALL = next(),
    I_FLOOR = next(),
    I_CUBE = next(),
    I_DIAGONAL_LINE = next(),
    I_DIAGONAL_WALL = next(),
    I_SLOPED_FLOOR = next(),
    I_CIRCLE = next(),
    I_CYLINDER = next(),
    I_SPHERE = next(),
    I_PYRAMID = next(),
    I_CONE = next(),
    I_DOME = next();
    
    public static final AllIcons
    I_NORMAL_SPEED = newRow(),
    I_FAST_SPEED = next(),
    I_FILLED = next(),
    I_HOLLOW = next(),
    I_CUBE_FILLED = next(),
    I_CUBE_HOLLOW = next(),
    I_CUBE_SKELETON = next(),
    I_SHORT_EDGE = next(),
    I_LONG_EDGE = next(),
    I_CIRCLE_START_CORNER = next(),
    I_CIRCLE_START_CENTER = next(),
    I_THICKNESS_1 = next(),
    I_THICKNESS_3 = next(),
    I_THICKNESS_5 = next();
    
    public static final AllIcons
    I_PLAYER = newRow(),
    I_BLOCK_CENTER = next(),
    I_BLOCK_CORNER = next(),
    I_HIDE_LINES = next(),
    I_SHOW_LINES = next(),
    I_HIDE_AREAS = next(),
    I_SHOW_AREAS = next(),
    I_X_OFF = next(),
    I_X_ON = next(),
    I_Y_OFF = next(),
    I_Y_ON = next(),
    I_Z_OFF = next(),
    I_Z_ON = next(),
    I_ALTERNATE_OFF = next(),
    I_ALTERNATE_ON = next();
    
    public static final AllIcons
    I_MINI_PREVIEW = newRow(),
    I_TERRAIN_NOISE_OFF = next(),
    I_TERRAIN_NOISE_ON = next(),
    I_TERRAIN_MOUND = next(),
    I_TERRAIN_SLOPE = next(),
    I_TERRAIN_FLAT = next(),
    I_TERRAIN_MOUNTAIN = next(),
    I_TERRAIN_WALL = next(),
    I_PLAYER_SETTINGS = next();

    public static final AllIcons
    I_ARCH = newRow(),
    I_TORUS = next(),
    I_SPIRAL_STAIRCASE = next(),
    I_STAIRS = next(),
    I_CAPS_OPEN = next(),
    I_CAPS_CLOSED = next();
    
    
    public AllIcons(int x, int y) {
        iconX = x * 16;
        iconY = y * 16;
    }
    
    private static AllIcons next() {
        return new AllIcons(++x, y);
    }
    
    private static AllIcons newRow() {
        return new AllIcons(x = 0, ++y);
    }

    public void render(GuiGraphicsExtractor guiGraphics, int x, int y) {
        guiGraphics.blit(RenderPipelines.GUI_TEXTURED, variant("icons"), x, y, iconX, iconY, 16, 16, 256, 256);
    }

    public void renderClassic(GuiGraphicsExtractor guiGraphics, int x, int y) {
        guiGraphics.blit(RenderPipelines.GUI_TEXTURED, CLASSIC_ICON_ATLAS, x, y, iconX, iconY, 16, 16, 256, 256);
    }

    public void render(PoseStack ms, MultiBufferSource buffer, int color) {
        VertexConsumer builder = buffer.getBuffer(RenderTypes.textSeeThrough(variant("icons")));
        Matrix4f matrix = ms.last().pose();
        Color rgb = new Color(color);
        int light = LightCoordsUtil.FULL_BRIGHT;
        
        Vec3 vec1 = new Vec3(0, 0, 0);
        Vec3 vec2 = new Vec3(0, 1, 0);
        Vec3 vec3 = new Vec3(1, 1, 0);
        Vec3 vec4 = new Vec3(1, 0, 0);
        
        float u1 = iconX * 1f / ICON_ATLAS_SIZE;
        float u2 = (iconX + 16) * 1f / ICON_ATLAS_SIZE;
        float v1 = iconY * 1f / ICON_ATLAS_SIZE;
        float v2 = (iconY + 16) * 1f / ICON_ATLAS_SIZE;
        
        vertex(builder, matrix, vec1, rgb, u1, v1, light);
        vertex(builder, matrix, vec2, rgb, u1, v2, light);
        vertex(builder, matrix, vec3, rgb, u2, v2, light);
        vertex(builder, matrix, vec4, rgb, u2, v1, light);
    }
    
    private void vertex(VertexConsumer builder, Matrix4f matrix, Vec3 vec, Color rgb, float u, float v, int light) {
        builder.addVertex(matrix, (float) vec.x, (float) vec.y, (float) vec.z)
            .setColor(rgb.getRedAsInt(), rgb.getGreenAsInt(), rgb.getBlueAsInt(), 255)
            .setUv(u, v)
            .setLight(light);
    }
}

