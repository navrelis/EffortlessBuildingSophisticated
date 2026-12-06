package sophisticated.building.gui.buildmode;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import sophisticated.building.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import sophisticated.building.ClientConfig;
import sophisticated.building.ClientEvents;
import sophisticated.building.SophisticatedBuilding;
import sophisticated.building.SophisticatedBuildingClient;
import sophisticated.building.attachment.AttachmentHandler;
import sophisticated.building.buildmode.BuildModeEnum;
import sophisticated.building.buildmode.ModeOptions;
import sophisticated.building.buildmode.ModeOptions.ActionEnum;
import sophisticated.building.buildmode.ModeOptions.OptionEnum;
import sophisticated.building.create.foundation.item.ItemDescription;
import sophisticated.building.create.foundation.item.TooltipHelper;
import sophisticated.building.create.foundation.utility.Components;
import sophisticated.building.create.foundation.utility.Lang;
import org.lwjgl.opengl.GL11;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

import static sophisticated.building.buildmode.ModeOptions.getBuildSpeed;
import static sophisticated.building.buildmode.ModeOptions.getCircleStart;
import static sophisticated.building.buildmode.ModeOptions.getCubeFill;
import static sophisticated.building.buildmode.ModeOptions.getFill;
import static sophisticated.building.buildmode.ModeOptions.getLineThickness;
import static sophisticated.building.buildmode.ModeOptions.getRaisedEdge;

/**
 * Initially from Chisels and Bits by AlgorithmX2
 * https://github.com/AlgorithmX2/Chisels-and-Bits/blob/1.12/src/main/java/mod/chiselsandbits/client/gui/ChiselsAndBitsMenu.java
 */

public class RadialMenu extends Screen {

	public static final RadialMenu instance = new RadialMenu();

	private final int whiteTextColor = 0xffffffff;
	private final int watermarkTextColor = 0x88888888;
	private final int optionTextColor = 0xeeeeeeff;

	/** Radians left free between two mode categories. */
	private static final double CATEGORY_GAP = 0.05;
	private static final double SEGMENT_INSET = 0.008;
	/** Mode glyphs, one 16 x 16 cell per mode ordinal: row 0 main layer, row 1 shade layer (white, tinted when drawn). */
	private static final ResourceLocation WHEEL_ICONS = SophisticatedBuilding.asResource("textures/gui/wheel_icons.png");
	private static final List<RadialButtonLayout.Sector> SECTORS = sectors();

	// Unit outlines of the button shapes (x, y pairs around the origin)
	private static final float[] CIRCLE = circle(20, 1, 0);
	private static final float[] HEXAGON = circle(6, 1.12, Math.PI / 6);
	private static final float[] ROUNDED = roundedSquare(0.5);
	private static final float[] SOFT = roundedSquare(0.2);

	// The preset's ring size (WheelStyle.Ring), smaller on small screens (RadialButtonLayout.ringScale)
	private double ringInnerEdge;
	private double ringOuterEdge;
	// How far each mode / side button is into its hover highlight (0-1), for a smooth fade
	private final float[] modeHover = new float[BuildModeEnum.values().length];
	private final float[] buttonHover = new float[ActionEnum.values().length];
	private final float fadeSpeed = 0.3f;
	private final int actionDescriptionWidth = 200;
	// Space above an option row's first button for its label, and kept free at the bottom right for the power level text
	private static final double OPTION_LABEL_HEADROOM = 14;
	private static final double OPTION_BOTTOM_RESERVE = 14;

	/** The centre of a mode's icon as last drawn (screen GUI coordinates), for tests. */
	public static final class ModeSpot {
		private final BuildModeEnum mode;
		private final double x;
		private final double y;

		ModeSpot(BuildModeEnum mode, double x, double y) {
			this.mode = mode;
			this.x = x;
			this.y = y;
		}

		public BuildModeEnum mode() {
			return mode;
		}

		public double x() {
			return x;
		}

		public double y() {
			return y;
		}
	}

	/** A side button as last drawn (screen GUI coordinates), for tests. */
	public static final class SideButton {
		public final ActionEnum action;
		public final double left;
		public final double top;
		public final double right;
		public final double bottom;

		public SideButton(ActionEnum action, double left, double top, double right, double bottom) {
			this.action = action;
			this.left = left;
			this.top = top;
			this.right = right;
			this.bottom = bottom;
		}

		public ActionEnum action() {
			return action;
		}

		public double left() {
			return left;
		}

		public double top() {
			return top;
		}

		public double right() {
			return right;
		}

		public double bottom() {
			return bottom;
		}
	}

	private RadialButtonLayout.Result optionLayout;
	private List<SideButton> sideButtons = Collections.emptyList();
	private List<ModeSpot> modeSpots = Collections.emptyList();

	public BuildModeEnum switchTo = null;
	public ActionEnum doAction = null;
	public boolean performedActionUsingMouse;

	private float visibility;

	// Accumulated mouse offset from the screen center, used for radial selection.
	// On some platforms/configurations opening a Screen warps the OS cursor to the
	// window center, making mouseHandler.xpos()/ypos() unreliable for absolute
	// position. We track deltas via mouseMoved() and use those as the offset from
	// the screen center. On the very first frame we seed from the scaled standard
	// mouseX/mouseY passed by Minecraft (which are correct pre-warp).
	private double accumulatedMouseX;
	private double accumulatedMouseY;
	private double lastRawMouseX;
	private double lastRawMouseY;
	private boolean mouseInitialized;

	public RadialMenu() {
		super(Components.translatable("effortlessbuildingexpanded.screen.radial_menu"));
	}

	/** The side buttons (actions and build mode options) as last drawn. */
	public List<SideButton> sideButtons() {
		return sideButtons;
	}

	/** Where the mode icons were last drawn. */
	public List<ModeSpot> modeSpots() {
		return modeSpots;
	}

	/** Side buttons stay this far from the centre (4 px clear of the ring). */
	private double minSideButtonInner() {
		return ringOuterEdge + 14;
	}

	private static List<RadialButtonLayout.Sector> sectors() {
		BuildModeEnum[] modes = BuildModeEnum.values();
		int[] groups = new int[modes.length];
		for (int i = 0; i < modes.length; i++) groups[i] = modes[i].category.ordinal();
		return RadialButtonLayout.sectors(groups, CATEGORY_GAP);
	}

	private static float[] circle(int points, double radius, double rotation) {
		float[] unit = new float[points * 2];
		for (int i = 0; i < points; i++) {
			double angle = rotation + 2 * Math.PI * i / points;
			unit[i * 2] = (float) (Math.cos(angle) * radius);
			unit[i * 2 + 1] = (float) (Math.sin(angle) * radius);
		}
		return unit;
	}

	/** A square of half size 1 with rounded corners of this radius. */
	private static float[] roundedSquare(double corner) {
		float[] unit = new float[4 * 4 * 2];
		for (int c = 0; c < 4; c++) {
			double centerX = (c == 0 || c == 3 ? 1 : -1) * (1 - corner);
			double centerY = (c < 2 ? 1 : -1) * (1 - corner);
			for (int i = 0; i < 4; i++) {
				double angle = (c + i / 3.0) * Math.PI / 2;
				unit[(c * 4 + i) * 2] = (float) (centerX + Math.cos(angle) * corner);
				unit[(c * 4 + i) * 2 + 1] = (float) (centerY + Math.sin(angle) * corner);
			}
		}
		return unit;
	}

	private static int[] columns(int count) {
		int[] columns = new int[count];
		for (int i = 0; i < count; i++) columns[i] = i;
		return columns;
	}

	private static List<int[]> optionColumns(OptionEnum[] options) {
		List<int[]> rows = new ArrayList<>();
		for (OptionEnum option : options) rows.add(columns(option.actions.length));
		return rows;
	}

	public boolean isVisible() {
		return Minecraft.getInstance().screen instanceof RadialMenu;
	}

	@Override
	protected void init() {
		super.init();
		performedActionUsingMouse = false;
		visibility = 0f;
		accumulatedMouseX = 0;
		accumulatedMouseY = 0;
		mouseInitialized = false;
	}

	@Override
	public void tick() {
		super.tick();

		// No action bar text (e.g. the mode name after a mode change) behind the wheel; the wheel shows the mode itself
		minecraft.gui.setOverlayMessage(Components.empty(), false);

		if (!ClientEvents.isKeybindDown(0)) {
			onClose();
		}
	}

	@Override
	public void render(PoseStack poseStack, final int mouseX, final int mouseY, final float partialTicks) {
		GuiGraphics guiGraphics = new GuiGraphics(poseStack);
		BuildModeEnum currentBuildMode = SophisticatedBuildingClient.BUILD_MODES.getBuildMode();
		WheelStyle style = ClientConfig.wheel.style();

		PoseStack ms = guiGraphics.pose();
		ms.pushPose();

		visibility += fadeSpeed * partialTicks;
		if (visibility > 1f) visibility = 1f;

		drawBackground(guiGraphics, style.background(), mouseX, mouseY, partialTicks);

		final double middleX = width / 2.0;
		final double middleY = height / 2.0;
		WheelStyle.Ring ringStyle = style.ring();
		double ringScale = RadialButtonLayout.ringScale(width, height, ringStyle.outer());
		ringInnerEdge = ringStyle.inner() * ringScale;
		ringOuterEdge = ringStyle.outer() * ringScale;

		// On some platforms/configurations opening a Screen warps the OS cursor to
		// the window center, making mouseHandler.xpos()/ypos() unreliable for
		// absolute position. We instead accumulate deltas via mouseMoved() and use
		// those as the offset from the screen center. On the very first frame we
		// seed from the scaled standard mouseX/mouseY passed by Minecraft.
		if (!mouseInitialized) {
			accumulatedMouseX = mouseX - middleX;
			accumulatedMouseY = mouseY - middleY;
			lastRawMouseX = minecraft.mouseHandler.xpos();
			lastRawMouseY = minecraft.mouseHandler.ypos();
			mouseInitialized = true;
		}

		int mouseXX = (int) (middleX + accumulatedMouseX);
		int mouseYY = (int) (middleY + accumulatedMouseY);

		final double mouseXCenter = accumulatedMouseX;
		final double mouseYCenter = accumulatedMouseY;
		double mouseRadians = Math.atan2(mouseYCenter, mouseXCenter);
		if (mouseRadians < -Math.PI / 2.0) {
			mouseRadians = mouseRadians + Math.PI * 2;
		}

		final ArrayList<MenuRegion> modes = new ArrayList<MenuRegion>();
		final ArrayList<MenuButton> buttons = new ArrayList<MenuButton>();

		//Add build modes
		for (final BuildModeEnum mode : BuildModeEnum.values()) {
			modes.add(new MenuRegion(mode, SECTORS.get(mode.ordinal())));
		}

		//Add actions
		boolean canReplace = AttachmentHandler.canReplaceBlocks(minecraft.player);

		// Left side, rows from the top, columns counted from the ring outwards: player settings above modifier
		// settings; protect/mini preview/modifier settings/undo/redo; the replace modes
		List<List<ActionEnum>> leftRows = new ArrayList<>();
		leftRows.add(Collections.singletonList(ActionEnum.OPEN_PLAYER_SETTINGS));
		List<ActionEnum> actionRow = new ArrayList<>(Arrays.asList(ActionEnum.REDO, ActionEnum.UNDO, ActionEnum.OPEN_MODIFIER_SETTINGS, ActionEnum.TOGGLE_MINI_PREVIEW));
		if (canReplace) actionRow.add(ActionEnum.TOGGLE_PROTECT_TILE_ENTITIES);
		leftRows.add(actionRow);
		if (canReplace) {
			leftRows.add(Arrays.asList(ActionEnum.REPLACE_FILTERED_BY_OFFHAND, ActionEnum.REPLACE_ONLY_BLOCKS, ActionEnum.REPLACE_BLOCKS_AND_AIR, ActionEnum.REPLACE_ONLY_AIR));
		}
		List<int[]> leftColumns = new ArrayList<>();
		leftColumns.add(new int[]{2});
		for (int r = 1; r < leftRows.size(); r++) leftColumns.add(columns(leftRows.get(r).size()));
		double buttonDistance = ringOuterEdge + 26;
		RadialButtonLayout.Result left = RadialButtonLayout.layout(false, leftColumns, width, height, buttonDistance, minSideButtonInner(),
				-36, RadialButtonLayout.PITCH, 0, 0);
		int leftIndex = 0;
		for (List<ActionEnum> row : leftRows) {
			for (ActionEnum action : row) {
				RadialButtonLayout.Cell cell = left.cells().get(leftIndex++);
				buttons.add(new MenuButton(action, cell.x(), cell.y(), Direction.UP));
			}
		}

		//Add buildmode dependent options (right side, one labelled row per option; they move in and wrap on narrow screens)
		OptionEnum[] options = currentBuildMode.options;
		optionLayout = RadialButtonLayout.layout(true, optionColumns(options), width, height, buttonDistance, minSideButtonInner(),
				-13, 39, OPTION_LABEL_HEADROOM, OPTION_BOTTOM_RESERVE);
		int optionIndex = 0;
		for (OptionEnum option : options) {
			for (ActionEnum action : option.actions) {
				RadialButtonLayout.Cell cell = optionLayout.cells().get(optionIndex++);
				buttons.add(new MenuButton(action, cell.x(), cell.y(), Direction.DOWN));
			}
		}
		sideButtons = buttons.stream()
				.map(b -> new SideButton(b.action, middleX + b.x1, middleY + b.y1, middleX + b.x2, middleY + b.y2))
				.collect(Collectors.toList());

		//What the mouse is over
		switchTo = null;
		doAction = null;
		final double mouseDistance = Math.hypot(mouseXCenter, mouseYCenter);
		final float fade = Math.min(1f, partialTicks * 0.6f);
		for (final MenuRegion region : modes) {
			region.highlighted = mouseDistance >= ringInnerEdge && mouseDistance <= ringOuterEdge
					&& mouseRadians >= region.sector.begin() - CATEGORY_GAP / 2 && mouseRadians < region.sector.end() + CATEGORY_GAP / 2;
			if (region.highlighted) switchTo = region.mode;
			int i = region.mode.ordinal();
			modeHover[i] += ((region.highlighted ? 1f : 0f) - modeHover[i]) * fade;

			// The icon sits in the middle of the ring's width; with the pop highlight it moves out while hovered
			double radius = (ringInnerEdge + ringOuterEdge) / 2 + (style.highlight() == WheelStyle.Highlight.POP ? 3 * modeHover[i] : 0);
			region.iconX = (int) Math.round(middleX + Math.cos(region.sector.middle()) * radius - 8);
			region.iconY = (int) Math.round(middleY + Math.sin(region.sector.middle()) * radius - 8);
		}
		for (final MenuButton btn : buttons) {
			btn.highlighted = btn.x1 <= mouseXCenter && btn.x2 >= mouseXCenter && btn.y1 <= mouseYCenter && btn.y2 >= mouseYCenter;
			if (btn.highlighted) doAction = btn.action;
			int i = btn.action.ordinal();
			buttonHover[i] += ((btn.highlighted ? 1f : 0f) - buttonHover[i]) * fade;
		}
		modeSpots = modes.stream().map(r -> new ModeSpot(r.mode, r.iconX + 8, r.iconY + 8)).collect(Collectors.toList());

		RenderSystem.enableBlend();
		RenderSystem.blendFuncSeparate(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, 1, 0);
		RenderSystem.disableCull();
		GuiGraphics.beginPositionColor();
		final Tesselator tesselator = Tesselator.getInstance();
		final BufferBuilder buffer = tesselator.getBuilder();
		buffer.begin(GL11.GL_QUADS, DefaultVertexFormat.POSITION_COLOR);

		drawModeShapes(buffer, style, currentBuildMode, middleX, middleY, modes);
		drawSideButtonShapes(buffer, style, middleX, middleY, buttons);

		buffer.end();
		BufferUploader.end(buffer);
		GuiGraphics.endPositionColor();
		RenderSystem.enableCull();
		RenderSystem.disableBlend();

		ms.translate(0, 0, 200);

		drawIcons(guiGraphics, style, middleX, middleY, modes, buttons);

		drawTexts(guiGraphics, style, currentBuildMode, middleX, middleY, modes, buttons, options, mouseXX, mouseYY);

		ms.popPose();
	}

	private void drawBackground(GuiGraphics guiGraphics, WheelStyle.Background background, int mouseX, int mouseY, float partialTicks) {
		switch (background) {
			case NONE: {
			}
				break;
			case DIM: guiGraphics.fillGradient(0, 0, width, height, (int) (visibility * 98) << 24, (int) (visibility * 128) << 24); break;
			case GLASS: {
				// No background blur on this Minecraft version: a stronger tint instead
				guiGraphics.fill(0, 0, width, height, argb(0x1C2434, visibility * 0.5f));
			}
				break;
			case SOLID: guiGraphics.fill(0, 0, width, height, argb(0x0C0E12, visibility * 0.94f)); break;
			case VANILLA: renderBackground(guiGraphics.pose()); break;
		}
	}

	private static int argb(int rgb, float alpha) {
		return (int) (Math.max(0f, Math.min(1f, alpha)) * 255) << 24 | rgb & 0xFFFFFF;
	}

	private static void quad(BufferBuilder buffer, double x1, double y1, double x2, double y2, double x3, double y3, double x4, double y4, int argb) {
		buffer.vertex((float) x1, (float) y1, 0).color(argb >> 16 & 0xFF, argb >> 8 & 0xFF, argb & 0xFF, argb >>> 24).endVertex();
		buffer.vertex((float) x2, (float) y2, 0).color(argb >> 16 & 0xFF, argb >> 8 & 0xFF, argb & 0xFF, argb >>> 24).endVertex();
		buffer.vertex((float) x3, (float) y3, 0).color(argb >> 16 & 0xFF, argb >> 8 & 0xFF, argb & 0xFF, argb >>> 24).endVertex();
		buffer.vertex((float) x4, (float) y4, 0).color(argb >> 16 & 0xFF, argb >> 8 & 0xFF, argb & 0xFF, argb >>> 24).endVertex();
	}

	/** Part of a ring around (x, y): between two angles and two radii. */
	private static void ring(BufferBuilder buffer, double x, double y, double begin, double end, double inner, double outer, int argb) {
		if (argb >>> 24 == 0) return;
		final int steps = 6;
		double cos1 = Math.cos(begin), sin1 = Math.sin(begin);
		for (int i = 1; i <= steps; i++) {
			double angle = begin + (end - begin) * i / steps;
			double cos2 = Math.cos(angle), sin2 = Math.sin(angle);
			quad(buffer, x + cos1 * inner, y + sin1 * inner, x + cos2 * inner, y + sin2 * inner,
					x + cos2 * outer, y + sin2 * outer, x + cos1 * outer, y + sin1 * outer, argb);
			cos1 = cos2;
			sin1 = sin2;
		}
	}

	/** A filled shape: the unit outline scaled to {@code size} around (x, y). */
	private static void fill(BufferBuilder buffer, float[] unit, double x, double y, double size, int argb) {
		outline(buffer, unit, x, y, 0, size, argb);
	}

	/** The band between the unit outline scaled to {@code inner} and to {@code outer}. */
	private static void outline(BufferBuilder buffer, float[] unit, double x, double y, double inner, double outer, int argb) {
		if (argb >>> 24 == 0) return;
		int last = unit.length - 2;
		for (int i = 0; i < unit.length; i += 2) {
			quad(buffer, x + unit[last] * inner, y + unit[last + 1] * inner, x + unit[i] * inner, y + unit[i + 1] * inner,
					x + unit[i] * outer, y + unit[i + 1] * outer, x + unit[last] * outer, y + unit[last + 1] * outer, argb);
			last = i;
		}
	}

	private void drawModeShapes(BufferBuilder buffer, WheelStyle style, BuildModeEnum currentBuildMode, double middleX, double middleY, ArrayList<MenuRegion> modes) {
		WheelStyle.Palette palette = style.palette();
		WheelStyle.Ring ringStyle = style.ring();
		boolean minimal = style.shape() == WheelStyle.Shape.MINIMAL;
		boolean segments = style.shape() == WheelStyle.Shape.SEGMENTS;

		// A hub behind the mode name in the middle
		if (style.labels() == WheelStyle.Labels.CENTER && !minimal && ringStyle.hub()) {
			fill(buffer, CIRCLE, middleX, middleY, ringInnerEdge - 5, palette.base());
		}

		for (final MenuRegion region : modes) {
			double begin = region.sector.begin();
			double end = region.sector.end();
			float hover = modeHover[region.mode.ordinal()];
			boolean selected = region.mode == currentBuildMode;
			int category = region.mode.category.color.toRGB();

			int accent = ringStyle.categoryAccent() ? mix(category, 0xFFFFFF, 0.2f) : palette.accent();
			// With category accents the active mode is filled in its category colour
			int selectedColor = ringStyle.categoryAccent() ? category : palette.selected();
			int base = palette.base() & 0xFF000000 | mix(palette.base() & 0xFFFFFF, category, ringStyle.categoryTint());

			// The category: a thin arc just inside the ring
			if (ringStyle.categoryArc()) {
				ring(buffer, middleX, middleY, begin, end, ringInnerEdge - (minimal ? 2 : 3), ringInnerEdge - 1, argb(category, 0.9f));
			}
			if (ringStyle.track() && !segments && !minimal) {
				ring(buffer, middleX, middleY, begin, end, ringInnerEdge + 2, ringOuterEdge - 2, argb(palette.base(), 0.3f));
			}

			if (segments) {
				double inner = ringInnerEdge;
				double outer = ringOuterEdge;
				// A hairline between neighbouring segments
				begin += SEGMENT_INSET;
				end -= SEGMENT_INSET;
				ring(buffer, middleX, middleY, begin, end, inner, outer, base);
				if (selected) ring(buffer, middleX, middleY, begin, end, inner, outer, argb(selectedColor, ringStyle.categoryAccent() ? 0.85f : 0.55f));
				if (hover > 0.01f) {
					switch (style.highlight()) {
						case FILL: ring(buffer, middleX, middleY, begin, end, inner, outer, argb(accent, 0.75f * hover)); break;
						case GLOW: {
							ring(buffer, middleX, middleY, begin, end, inner, outer, argb(accent, 0.4f * hover));
							ring(buffer, middleX, middleY, begin, end, outer, outer + 1.5, argb(accent, 0.5f * hover));
							ring(buffer, middleX, middleY, begin, end, outer + 1.5, outer + 3, argb(accent, 0.25f * hover));
							ring(buffer, middleX, middleY, begin, end, outer + 3, outer + 4.5, argb(accent, 0.1f * hover));
						}
							break;
						case RING: {
							double edge = 1.5 / ((inner + outer) / 2);
							ring(buffer, middleX, middleY, begin, end, outer - 1.5, outer, argb(accent, hover));
							ring(buffer, middleX, middleY, begin, end, inner, inner + 1.5, argb(accent, hover));
							ring(buffer, middleX, middleY, begin, begin + edge, inner + 1.5, outer - 1.5, argb(accent, hover));
							ring(buffer, middleX, middleY, end - edge, end, inner + 1.5, outer - 1.5, argb(accent, hover));
						}
							break;
						case POP: ring(buffer, middleX, middleY, begin, end, inner, outer + 5 * hover, argb(accent, 0.55f * hover)); break;
						case UNDERLINE: ring(buffer, middleX, middleY, begin, end, outer - 2.5, outer, argb(accent, hover)); break;
					}
				}
			} else {
				// As large as fits between the neighbours, at most a side button's size
				double size = Math.min(RadialButtonLayout.HALF, (end - begin) * (ringInnerEdge + ringOuterEdge) / 4 - 0.5);
				drawButtonShape(buffer, style, region.iconX + 8, region.iconY + 8, size, base, accent, selectedColor, selected, hover);
			}

			if (style.icons() == WheelStyle.Icons.FILLED) {
				fill(buffer, CIRCLE, region.iconX + 8, region.iconY + 8, 8.5, argb(category, 1f));
			}
		}
	}

	/** A single button (a mode in any shape but segments, or a side button): fill, active mark and hover highlight. */
	private void drawButtonShape(BufferBuilder buffer, WheelStyle style, double x, double y, double size, int base, int accent, int selectedColor, boolean selected, float hover) {
		WheelStyle.Palette palette = style.palette();
		boolean minimal = style.shape() == WheelStyle.Shape.MINIMAL;
		float[] unit;
		switch (style.shape()) {
			case SEGMENTS: unit = SOFT; break;
			case ROUNDED: unit = ROUNDED; break;
			case HEXAGONS: unit = HEXAGON; break;
			default: unit = CIRCLE; break;
		}

		if (!minimal) fill(buffer, unit, x, y, size, base);
		if (selected) {
			if (minimal) outline(buffer, unit, x, y, size - 1, size, argb(selectedColor, 1f));
			else fill(buffer, unit, x, y, size, argb(selectedColor, 0.55f));
		}
		if (hover <= 0.01f) return;
		switch (style.highlight()) {
			case FILL: fill(buffer, unit, x, y, size, argb(accent, 0.75f * hover)); break;
			case GLOW: {
				fill(buffer, unit, x, y, size, argb(accent, 0.4f * hover));
				outline(buffer, unit, x, y, size, size + 1.5, argb(accent, 0.5f * hover));
				outline(buffer, unit, x, y, size + 1.5, size + 3, argb(accent, 0.25f * hover));
				outline(buffer, unit, x, y, size + 3, size + 4.5, argb(accent, 0.1f * hover));
			}
				break;
			case RING: outline(buffer, unit, x, y, size - 1.5, size, argb(accent, hover)); break;
			case POP: fill(buffer, unit, x, y, size * (1 + 0.25 * hover), argb(accent, 0.55f * hover)); break;
			case UNDERLINE: quad(buffer, x - 6, y + size + 1, x + 6, y + size + 1, x + 6, y + size + 3, x - 6, y + size + 3, argb(accent, hover)); break;
		}
	}

	private void drawSideButtonShapes(BufferBuilder buffer, WheelStyle style, double middleX, double middleY, ArrayList<MenuButton> buttons) {
		for (final MenuButton btn : buttons) {

			boolean isSelected =
					btn.action == getBuildSpeed() ||
							btn.action == getFill() ||
							btn.action == getCubeFill() ||
							btn.action == getRaisedEdge() ||
							btn.action == getLineThickness() ||
							btn.action == getCircleStart() ||
							btn.action == ModeOptions.getTerrainNoise() ||
							btn.action == ModeOptions.getTerrainType() ||
							btn.action == SophisticatedBuildingClient.BUILD_SETTINGS.getReplaceModeActionEnum() ||
					btn.action == ActionEnum.TOGGLE_PROTECT_TILE_ENTITIES && SophisticatedBuildingClient.BUILD_SETTINGS.shouldProtectTileEntities() ||
					btn.action == ActionEnum.TOGGLE_MINI_PREVIEW && SophisticatedBuildingClient.BLOCK_PREVIEWS.isMiniBlockPreviewEnabled();

			drawButtonShape(buffer, style, middleX + (btn.x1 + btn.x2) / 2, middleY + (btn.y1 + btn.y2) / 2, RadialButtonLayout.HALF,
					style.palette().side(), style.palette().accent(), style.palette().selected(), isSelected, buttonHover[btn.action.ordinal()]);
		}
	}

	private void drawIcons(GuiGraphics guiGraphics, WheelStyle style, double middleX, double middleY,
						   ArrayList<MenuRegion> modes, ArrayList<MenuButton> buttons) {
		PoseStack ms = guiGraphics.pose();
		ms.pushPose();

		//Draw buildmode icons
		for (final MenuRegion menuRegion : modes) {
			drawModeIcon(guiGraphics, style, menuRegion.mode, menuRegion.iconX, menuRegion.iconY);
		}

		//Draw action icons
		for (final MenuButton button : buttons) {

			final double x = (button.x1 + button.x2) / 2;
			final double y = (button.y1 + button.y2) / 2;

			button.action.icon.render(guiGraphics, (int) Math.round(middleX + x - 8), (int) Math.round(middleY + y - 8));
		}

		ms.popPose();
	}

	/** A mode's icon in the wheel's icon style, 16 x 16 at (x, y). */
	private void drawModeIcon(GuiGraphics guiGraphics, WheelStyle style, BuildModeEnum mode, int x, int y) {
		if (style.icons() == WheelStyle.Icons.CLASSIC) {
			mode.icon.renderClassic(guiGraphics, x, y);
			return;
		}
		String shaded = ClientConfig.wheel.modeIcons.get();
		if (style.icons() == WheelStyle.Icons.FLAT && !shaded.equals("glyphs")) {
			guiGraphics.blit(SophisticatedBuilding.asResource("textures/gui/mode_icons/" + shaded + ".png"), x, y, 0, mode.ordinal() * 16, 0, 16, 16, 512, 16);
			return;
		}
		WheelStyle.Palette palette = style.palette();
		int u = mode.ordinal() * 16;
		int main = argb(palette.icon(), 1f);
		int shade;
		switch (style.icons()) {
			case OUTLINED: {
				int outline = argb(palette.outline(), 0.9f);
				for (int layer = 0; layer < 2; layer++) {
					drawGlyphLayer(guiGraphics, x - 1, y, u, layer * 16, outline);
					drawGlyphLayer(guiGraphics, x + 1, y, u, layer * 16, outline);
					drawGlyphLayer(guiGraphics, x, y - 1, u, layer * 16, outline);
					drawGlyphLayer(guiGraphics, x, y + 1, u, layer * 16, outline);
				}
				shade = argb(mix(palette.icon(), palette.outline(), 0.3f), 1f);
			}
				break;
			case FILLED: {
				main = 0xFFFFFFFF;
				shade = argb(0x000000, 0.4f);
			}
				break;
			case MONOCHROME: shade = argb(palette.icon(), 0.6f); break;
			default: shade = argb(mix(mode.category.color.toRGB(), 0xFFFFFF, 0.3f), 1f); break;
		}
		drawGlyphLayer(guiGraphics, x, y, u, 16, shade);
		drawGlyphLayer(guiGraphics, x, y, u, 0, main);
		RenderSystem.color4f(1f, 1f, 1f, 1f);
	}

	private static void drawGlyphLayer(GuiGraphics guiGraphics, int x, int y, int u, int v, int argb) {
		RenderSystem.color4f((argb >> 16 & 0xFF) / 255f, (argb >> 8 & 0xFF) / 255f, (argb & 0xFF) / 255f, (argb >>> 24) / 255f);
		guiGraphics.blit(WHEEL_ICONS, x, y, 0, u, v, 16, 16, 512, 32);
	}

	private static int mix(int rgb1, int rgb2, float ratio) {
		int r = (int) ((rgb1 >> 16 & 0xFF) * (1 - ratio) + (rgb2 >> 16 & 0xFF) * ratio);
		int g = (int) ((rgb1 >> 8 & 0xFF) * (1 - ratio) + (rgb2 >> 8 & 0xFF) * ratio);
		int b = (int) ((rgb1 & 0xFF) * (1 - ratio) + (rgb2 & 0xFF) * ratio);
		return r << 16 | g << 8 | b;
	}

	private void drawTexts(GuiGraphics guiGraphics, WheelStyle style, BuildModeEnum currentBuildMode, double middleX, double middleY, ArrayList<MenuRegion> modes, ArrayList<MenuButton> buttons, OptionEnum[] options, int mouseX, int mouseY) {
		//Draw option strings
		for (int i = 0; i < currentBuildMode.options.length; i++) {
			OptionEnum option = options[i];
			String label = I18n.get(option.name);
			// Above the row's first button; moved left if it would run past the screen edge
			int labelX = (int) Math.min(middleX + optionLayout.inner() - 9, width - 2 - font.width(label));
			guiGraphics.drawString(font, label, labelX, (int) (middleY + optionLayout.rowFirstY()[i] - 24), optionTextColor);
		}

		//Draw power level info
		String powerLevelValue = minecraft.player.isCreative() ? I18n.get("effortlessbuildingexpanded.gui.power_level.creative") : String.valueOf(AttachmentHandler.getPowerLevel(minecraft.player));
		String powerLevelText = I18n.get("key.effortlessbuildingexpanded.power_level") + ": " + powerLevelValue;
		guiGraphics.drawString(font, powerLevelText, width - font.width(powerLevelText) - 4, height - 12, minecraft.player.isCreative() ? watermarkTextColor : ChatFormatting.DARK_PURPLE.getColor());

		//if hover over power level info (and not over a button or mode, whose tooltip wins), show tooltip
		if (doAction == null && switchTo == null && mouseX >= width - font.width(powerLevelText) - 14 && mouseX <= width && mouseY >= height - 14 && mouseY <= height) {
			ArrayList<Component> tooltip = new ArrayList<>();
			tooltip.add(Components.literal(powerLevelText).withStyle(ChatFormatting.DARK_PURPLE));
			int placementReach = AttachmentHandler.getPlacementReach(minecraft.player, false);
			tooltip.add(Components.translatable("key.effortlessbuildingexpanded.placement_reach").withStyle(ChatFormatting.GRAY).append(": " + (placementReach == 0 ? I18n.get("effortlessbuildingexpanded.gui.power_level.vanilla_reach") : I18n.get("effortlessbuildingexpanded.gui.blocks", placementReach))));
			tooltip.add(Components.translatable("key.effortlessbuildingexpanded.max_blocks_per_axis").withStyle(ChatFormatting.GRAY).append(": " + AttachmentHandler.getMaxBlocksPerAxis(minecraft.player, false)));
			tooltip.add(Components.translatable("key.effortlessbuildingexpanded.max_blocks_placed_at_once").withStyle(ChatFormatting.GRAY).append(": " + AttachmentHandler.getMaxBlocksPlacedAtOnce(minecraft.player, false)));
			tooltip.add(Components.translatable("key.effortlessbuildingexpanded.max_mirror_radius").withStyle(ChatFormatting.GRAY).append(": " + I18n.get("effortlessbuildingexpanded.gui.blocks", AttachmentHandler.getMaxMirrorRadius(minecraft.player, false))));

			if (AttachmentHandler.canIncreasePowerLevel(minecraft.player) && !minecraft.player.isCreative()) {
				tooltip.add(Components.literal(""));
				tooltip.add(Components.translatable("key.effortlessbuildingexpanded.next_power_level").withStyle(ChatFormatting.DARK_AQUA).append(": " + AttachmentHandler.getNextPowerLevel(minecraft.player)));
				tooltip.add(Components.translatable("key.effortlessbuildingexpanded.placement_reach").withStyle(ChatFormatting.GRAY).append(": " + I18n.get("effortlessbuildingexpanded.gui.blocks", AttachmentHandler.getPlacementReach(minecraft.player, true))));
				tooltip.add(Components.translatable("key.effortlessbuildingexpanded.max_blocks_per_axis").withStyle(ChatFormatting.GRAY).append(": " + AttachmentHandler.getMaxBlocksPerAxis(minecraft.player, true)));
				tooltip.add(Components.translatable("key.effortlessbuildingexpanded.max_blocks_placed_at_once").withStyle(ChatFormatting.GRAY).append(": " + AttachmentHandler.getMaxBlocksPlacedAtOnce(minecraft.player, true)));
				tooltip.add(Components.translatable("key.effortlessbuildingexpanded.max_mirror_radius").withStyle(ChatFormatting.GRAY).append(": " + I18n.get("effortlessbuildingexpanded.gui.blocks", AttachmentHandler.getMaxMirrorRadius(minecraft.player, true))));
				tooltip.add(Components.literal(""));
				tooltip.addAll(TooltipHelper.cutTextComponent(Components.translatable("key.effortlessbuildingexpanded.next_power_level_how"), ChatFormatting.GRAY, ChatFormatting.WHITE));
			}

			guiGraphics.renderComponentTooltip(font, tooltip, mouseX, mouseY);
		}

		//Draw buildmode text
		MenuRegion hovered = null;
		for (final MenuRegion menuRegion : modes) {
			if (menuRegion.highlighted) hovered = menuRegion;
		}
		switch (style.labels()) {
			case CENTER: drawCenter(guiGraphics, style, hovered != null ? hovered.mode : currentBuildMode, hovered != null, (int) middleX, (int) middleY); break;
			case OUTSIDE: {
				if (hovered != null) {
					final double x = Math.cos(hovered.sector.middle());
					final double y = Math.sin(hovered.sector.middle());
					// Clear of the ring and of its glow / pop highlight
					final double textDistance = ringOuterEdge + 12;

					int fixed_x = (int) (x * textDistance);
					int fixed_y = (int) (y * textDistance) - font.lineHeight / 2;
					String text = I18n.get(hovered.mode.getNameKey());

					if (x <= -0.2) {
						fixed_x -= font.width(text);
					} else if (-0.2 <= x && x <= 0.2) {
						fixed_x -= font.width(text) / 2;
					}

					// Inside the screen, on a dark backing so it reads over the world and the HUD
					int textX = Math.max(4, Math.min(width - 4 - font.width(text), (int) middleX + fixed_x));
					int textY = Math.max(3, Math.min(height - 2 - font.lineHeight, (int) middleY + fixed_y));
					guiGraphics.fill(textX - 3, textY - 2, textX + font.width(text) + 3, textY + font.lineHeight + 1, 0xC00C0E12);
					guiGraphics.drawString(font, text, textX, textY, whiteTextColor);
				}
			}
				break;
			case TOOLTIP: {
				if (hovered != null) guiGraphics.renderTooltip(font, Components.translatable(hovered.mode.getNameKey()), mouseX, mouseY);
			}
				break;
			case NONE: {
			}
				break;
		}

		//Draw action text
		for (final MenuButton button : buttons) {
			if (button.highlighted) {

				ArrayList<Component> tooltip = new ArrayList<Component>();
				tooltip.add(Components.literal(button.name).withStyle(ChatFormatting.AQUA));

				//Add description when holding shift
				if (!button.description.isEmpty()) {
					tooltip.add(TooltipHelper.holdShift(ItemDescription.Palette.Blue, hasShiftDown()));
					if (hasShiftDown()) {
						tooltip.addAll(TooltipHelper.cutStringTextComponent(button.description, ChatFormatting.GRAY, ChatFormatting.WHITE));
					}
				}

				//Add keybind in brackets
				MutableComponent keybind = findKeybind(button);
				if (keybind != null)
					tooltip.add(Lang.translateDirect("tooltip.keybind", keybind.withStyle(ChatFormatting.GRAY)).withStyle(ChatFormatting.DARK_GRAY));
				guiGraphics.renderComponentTooltip(font, tooltip, mouseX, mouseY);
			}
		}
	}

	/** The middle of the wheel: the hovered mode (or the active one, dimmed) as a large icon with its name and category. */
	private void drawCenter(GuiGraphics guiGraphics, WheelStyle style, BuildModeEnum mode, boolean hovered, int middleX, int middleY) {
		WheelStyle.Palette palette = style.palette();
		// Too small a ring only has room for the name
		boolean roomy = ringInnerEdge >= 40;
		int nameY = middleY - font.lineHeight / 2;
		if (roomy) {
			PoseStack ms = guiGraphics.pose();
			ms.pushPose();
			ms.translate(middleX - 16, middleY - 30, 0);
			ms.scale(2, 2, 1);
			drawModeIcon(guiGraphics, style, mode, 0, 0);
			ms.popPose();
			nameY = middleY + 7;
		}
		int color = 0xFF000000 | (hovered ? palette.text() : palette.dimText());
		String name = I18n.get(mode.getNameKey());
		int maxWidth = (int) (ringInnerEdge * 2) - 16;
		if (font.width(name) <= maxWidth) {
			guiGraphics.drawCenteredString(font, name, middleX, nameY, color);
			if (roomy) {
				String category = I18n.get("effortlessbuildingexpanded.wheel.category." + mode.category.name().toLowerCase(Locale.ROOT));
				guiGraphics.drawCenteredString(font, category, middleX, nameY + 11, 0xFF000000 | mix(mode.category.color.toRGB(), 0xFFFFFF, 0.25f));
			}
		} else {
			for (FormattedCharSequence line : font.split(Components.literal(name), maxWidth)) {
				guiGraphics.drawString(font, line, middleX - font.width(line) / 2, nameY, color);
				nameY += font.lineHeight + 1;
			}
		}
	}

	private MutableComponent findKeybind(MenuButton button) {

		int keybindingIndex = -1;
		if (button.action == ActionEnum.OPEN_MODIFIER_SETTINGS) keybindingIndex = 1;
		if (button.action == ActionEnum.UNDO) keybindingIndex = 2;
		if (button.action == ActionEnum.REDO) keybindingIndex = 3;
		if (button.action == ActionEnum.OPEN_PLAYER_SETTINGS) keybindingIndex = ClientEvents.PLAYER_SETTINGS_KEY;

		if (keybindingIndex != -1) {
			KeyMapping keyMap = ClientEvents.keyBindings[keybindingIndex];
			if (keyMap.isUnbound()) return null;

			return Components.keybind(keyMap.getName());
		}
		return null;
	}

	@Override
	public void mouseMoved(double xpos, double ypos) {
		if (!mouseInitialized) return;
		double rawX = minecraft.mouseHandler.xpos();
		double rawY = minecraft.mouseHandler.ypos();
		double dx = (rawX - lastRawMouseX) * minecraft.getWindow().getGuiScaledWidth() / minecraft.getWindow().getScreenWidth();
		double dy = (rawY - lastRawMouseY) * minecraft.getWindow().getGuiScaledHeight() / minecraft.getWindow().getScreenHeight();
		lastRawMouseX = rawX;
		lastRawMouseY = rawY;
		accumulatedMouseX += dx;
		accumulatedMouseY += dy;
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	@Override
	public boolean mouseClicked(double mouseX, double mouseY, int mouseButton) {
		performAction(true);

		return super.mouseClicked(mouseX, mouseY, mouseButton);
	}

	@Override
	public void onClose() {
		super.onClose();
		//After onClose so it can open another screen
		if (!performedActionUsingMouse) performAction(false);
	}

	private void performAction(boolean fromMouseClick) {

		if (switchTo != null) {
			playRadialMenuSound();

			SophisticatedBuildingClient.BUILD_MODES.setBuildMode(switchTo);

			if (fromMouseClick) performedActionUsingMouse = true;
		}

		//Perform button action
		ModeOptions.ActionEnum action = doAction;
		if (action != null) {
			playRadialMenuSound();

			ModeOptions.performAction(minecraft.player, action);

			if (fromMouseClick) performedActionUsingMouse = true;
		}
	}

	public static void playRadialMenuSound() {
		final float volume = 0.1f;
		if (volume >= 0.0001f) {
			SimpleSoundInstance sound = new SimpleSoundInstance(SoundEvents.UI_BUTTON_CLICK, SoundSource.MASTER, volume,
					1.0f, Minecraft.getInstance().player.blockPosition());
			Minecraft.getInstance().getSoundManager().play(sound);
		}
	}

	private static class MenuButton {

		public final ActionEnum action;
		public double x1, x2;
		public double y1, y2;
		public boolean highlighted;
		public String name;
		public String description = "";
		public Direction textSide;

		public MenuButton(final ActionEnum action, final double x, final double y,
						  final Direction textSide) {
			this.name = I18n.get(action.getNameKey());

			if (I18n.exists(action.getDescriptionKey())) {
				this.description = I18n.get(action.getDescriptionKey());
			}

			this.action = action;
			x1 = x - 10;
			x2 = x + 10;
			y1 = y - 10;
			y2 = y + 10;
			this.textSide = textSide;
		}

	}

	static class MenuRegion {

		public final BuildModeEnum mode;
		public final RadialButtonLayout.Sector sector;
		// Top left of the icon
		public int iconX, iconY;
		public boolean highlighted;

		public MenuRegion(final BuildModeEnum mode, final RadialButtonLayout.Sector sector) {
			this.mode = mode;
			this.sector = sector;
		}

	}

}
