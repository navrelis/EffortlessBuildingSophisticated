package sophisticated.building.gui.buildmode;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import sophisticated.building.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ContainerObjectSelectionList;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.tooltip.DefaultTooltipPositioner;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;
import sophisticated.building.config.ChoiceConfigValue;
import sophisticated.building.config.ConfigEditing;
import sophisticated.building.config.ServerConfigEditor;
import sophisticated.building.create.catnip.gui.UIRenderHelper;
import sophisticated.building.create.catnip.theme.Color;
import sophisticated.building.network.message.SetServerConfigValuePacket;
import sophisticated.building.platform.Services;
import sophisticated.building.utilities.ServerSettingsState;

import javax.annotation.ParametersAreNonnullByDefault;
import java.util.ArrayList;
import java.util.List;

/**
 * The server's config for players the server allows to edit it (see {@link ServerSettingsState}): the options grouped by
 * section, switches as toggle buttons and numbers as text fields. Every change is one {@link SetServerConfigValuePacket}; the
 * server checks it like the {@code /ebr config} command and sends the new values to everyone, which this screen then shows.
 * Opened from the Player Settings screen.
 */
@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public class ServerSettingsGui extends Screen {

	private static final String LANG = "effortlessbuildingexpanded.server_settings.";
	private static final int ROW_HEIGHT = 24;
	private static final int TOP = 32;
	private static final int BOTTOM = 36;
	private static final int MAX_ROW_WIDTH = 360;
	/** Ticks the shown text of a field is left alone after a send, until the server's answer arrives. */
	private static final int PENDING_TICKS = 20;

	private final Screen parent;
	private SettingsList list;
	private final List<OptionRow> options = new ArrayList<>();

	public ServerSettingsGui(Screen parent) {
		super(Component.translatable("effortlessbuildingexpanded.screen.server_settings"));
		this.parent = parent;
	}

	@Override
	protected void init() {
		double scroll = list != null ? list.getScrollAmount() : 0;
		options.clear();
		list = new SettingsList(minecraft, width, height - TOP - BOTTOM, TOP, ROW_HEIGHT);
		String section = null;
		for (ServerConfigEditor.Entry entry : ServerConfigEditor.entries()) {
			String path = entry.path();
			if (ConfigEditing.isList(entry.value()) || ServerSettingsState.value(path) == null) continue;
			String entrySection = path.substring(0, path.indexOf('.'));
			if (!entrySection.equals(section)) {
				section = entrySection;
				list.addEntry(new HeaderRow(Component.translatable(LANG + "section." + section)));
			}
			OptionRow row = entry.value().getDefault() instanceof Boolean ? new BooleanRow(entry)
					: entry.value() instanceof ChoiceConfigValue ? new ChoiceRow(entry) : new NumberRow(entry);
			options.add(row);
			list.addEntry(row);
		}
		addRenderableWidget(list);
		list.setScrollAmount(scroll);

		addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, button -> onClose())
				.bounds(width / 2 - 75, height - BOTTOM + 8, 150, 20)
				.build());
	}

	@Override
	public void tick() {
		if (!ServerSettingsState.canEdit()) {
			onClose();
			return;
		}
		options.forEach(OptionRow::refresh);
	}

	@Override
	public void render(PoseStack poseStack, int mouseX, int mouseY, float partialTicks) {
		GuiGraphics guiGraphics = new GuiGraphics(poseStack);
		renderBackground(poseStack);
		super.render(poseStack, mouseX, mouseY, partialTicks);
		guiGraphics.drawCenteredString(font, title, width / 2, 12, 0xFFFFFF);
	}

	@Override
	public void onClose() {
		minecraft.setScreen(parent);
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	private static void send(String path, String value) {
		Services.NETWORK.sendToServer(new SetServerConfigValuePacket(path, value));
	}

	//region Rows

	private class SettingsList extends ContainerObjectSelectionList<Row> {

		SettingsList(Minecraft minecraft, int width, int height, int y, int itemHeight) {
			super(minecraft, width, height, y, y + height, itemHeight);
		}

		@Override
		public int addEntry(Row entry) {
			return super.addEntry(entry);
		}

		@Override
		public int getRowWidth() {
			return Math.min(width - 40, MAX_ROW_WIDTH);
		}

		@Override
		protected int getScrollbarPosition() {
			return getRowRight() + 6;
		}

		@Override
		public void render(PoseStack poseStack, int mouseX, int mouseY, float partialTicks) {
			GuiGraphics guiGraphics = new GuiGraphics(poseStack);
			Color shadow = new Color(0x60_000000);
			UIRenderHelper.angledGradient(guiGraphics, 90, x0 + width / 2, y0, width, 5, shadow, Color.TRANSPARENT_BLACK);
			UIRenderHelper.angledGradient(guiGraphics, -90, x0 + width / 2, y1, width, 5, shadow, Color.TRANSPARENT_BLACK);
			super.render(poseStack, mouseX, mouseY, partialTicks);
		}
	}

	private abstract static class Row extends ContainerObjectSelectionList.Entry<Row> {
	}

	private class HeaderRow extends Row {
		private final Component text;

		HeaderRow(Component text) {
			this.text = text;
		}

		@Override
		public void render(PoseStack poseStack, int index, int top, int left, int width, int height, int mouseX, int mouseY, boolean hovering, float partialTicks) {
			GuiGraphics guiGraphics = new GuiGraphics(poseStack);
			guiGraphics.drawCenteredString(font, text, left + width / 2, top + (height - font.lineHeight) / 2 + 1, 0xFFFFAA00);
		}

		@Override
		public List<? extends GuiEventListener> children() {
			return List.of();
		}

		@Override
		public List<? extends NarratableEntry> narratables() {
			return List.of();
		}
	}

	/** One option: its key on the left, its control on the right, range and default in the tooltip. */
	private abstract class OptionRow extends Row {
		final ServerConfigEditor.Entry entry;
		final String key;
		private final Tooltip tooltip;

		OptionRow(ServerConfigEditor.Entry entry) {
			this.entry = entry;
			this.key = entry.path().substring(entry.path().indexOf('.') + 1);
			String range = ConfigEditing.range(entry.value());
			this.tooltip = Tooltip.create(Component.translatable(LANG + "tooltip", entry.path(),
					ConfigEditing.format(entry.value().getDefault()), range.isEmpty() ? "-" : range));
		}

		abstract AbstractWidget widget();

		abstract void refresh();

		boolean editable() {
			return !entry.path().equals("Admin.configPermissionLevel") || ServerSettingsState.canEditPermissionLevel();
		}

		@Override
		public void render(PoseStack poseStack, int index, int top, int left, int width, int height, int mouseX, int mouseY, boolean hovering, float partialTicks) {
			GuiGraphics guiGraphics = new GuiGraphics(poseStack);
			AbstractWidget widget = widget();
			int controlWidth = Math.min(120, width / 2);
			widget.setWidth(controlWidth);
			widget.setX(left + width - controlWidth);
			widget.setY(top + (height - 20) / 2);
			widget.active = editable();
			widget.render(poseStack, mouseX, mouseY, partialTicks);

			Font font = ServerSettingsGui.this.font;
			String text = font.plainSubstrByWidth(key, width - controlWidth - 6);
			guiGraphics.drawString(font, text, left, top + (height - font.lineHeight) / 2 + 1, 0xFFFFFF, false);
			if (mouseX >= left && mouseX < left + width - controlWidth && mouseY >= top && mouseY < top + height) {
				setTooltipForNextRenderPass(tooltip, DefaultTooltipPositioner.INSTANCE, true);
			}
		}

		@Override
		public List<? extends GuiEventListener> children() {
			return List.of(widget());
		}

		@Override
		public List<? extends NarratableEntry> narratables() {
			return List.of(widget());
		}
	}

	private class BooleanRow extends OptionRow {
		private final Button button;

		BooleanRow(ServerConfigEditor.Entry entry) {
			super(entry);
			button = Button.builder(Component.empty(), b -> send(entry.path(), String.valueOf(!current()))).bounds(0, 0, 120, 20).build();
			refresh();
		}

		private boolean current() {
			return Boolean.parseBoolean(ServerSettingsState.value(entry.path()));
		}

		@Override
		AbstractWidget widget() {
			return button;
		}

		@Override
		void refresh() {
			button.setMessage(CommonComponents.optionStatus(current()));
		}
	}

	/** A text option with a fixed list of values (the balance preset): the button cycles through them. */
	private class ChoiceRow extends OptionRow {
		private final Button button;
		private final List<String> choices;

		ChoiceRow(ServerConfigEditor.Entry entry) {
			super(entry);
			choices = ((ChoiceConfigValue) entry.value()).getChoices();
			button = Button.builder(Component.empty(), b -> send(entry.path(), choices.get((choices.indexOf(current()) + 1) % choices.size()))).bounds(0, 0, 120, 20).build();
			refresh();
		}

		private String current() {
			return ServerSettingsState.value(entry.path());
		}

		@Override
		AbstractWidget widget() {
			return button;
		}

		@Override
		void refresh() {
			button.setMessage(Component.translatable(LANG + "preset." + current()));
		}
	}

	private class NumberRow extends OptionRow {
		private final Field field;
		private int pending;

		NumberRow(ServerConfigEditor.Entry entry) {
			super(entry);
			field = new Field(font);
			field.setMaxLength(24);
			field.setFilter(text -> text.chars().allMatch(c -> (c >= '0' && c <= '9') || c == '-' || c == '.'));
			refresh();
		}

		@Override
		AbstractWidget widget() {
			return field;
		}

		@Override
		void refresh() {
			if (pending > 0) pending--;
			String current = ServerSettingsState.value(entry.path());
			if (pending == 0 && !field.isFocused() && current != null && !current.equals(field.getValue())) {
				field.setValue(current);
				field.moveCursorToStart();
			}
		}

		void commit() {
			String current = ServerSettingsState.value(entry.path());
			if (!field.getValue().isEmpty() && !field.getValue().equals(current)) {
				send(entry.path(), field.getValue());
				pending = PENDING_TICKS;
			}
		}

		/** A text field that sends its value on Enter and when it loses the focus. */
		private class Field extends EditBox {
			Field(Font font) {
				super(font, 0, 0, 120, 20, Component.empty());
			}

			@Override
			public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
				if (isFocused() && (keyCode == GLFW.GLFW_KEY_ENTER || keyCode == GLFW.GLFW_KEY_KP_ENTER)) {
					commit();
					return true;
				}
				return super.keyPressed(keyCode, scanCode, modifiers);
			}

			@Override
			public void setFocused(boolean focused) {
				boolean wasFocused = isFocused();
				super.setFocused(focused);
				if (wasFocused && !focused) commit();
			}
		}
	}

	//endregion
}
