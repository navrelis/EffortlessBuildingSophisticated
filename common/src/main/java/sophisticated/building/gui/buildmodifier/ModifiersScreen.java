package sophisticated.building.gui.buildmodifier;

import sophisticated.building.create.catnip.gui.widget.BoxWidget;
import net.minecraft.client.Minecraft;
import sophisticated.building.client.gui.GuiGraphics;
import net.minecraft.network.chat.TranslatableComponent;
import sophisticated.building.ClientEvents;
import sophisticated.building.SophisticatedBuildingClient;
import sophisticated.building.buildmodifier.Array;
import sophisticated.building.buildmodifier.BaseModifier;
import sophisticated.building.buildmodifier.Mirror;
import sophisticated.building.buildmodifier.RadialMirror;
import sophisticated.building.create.foundation.gui.AbstractSimiScreen;
import sophisticated.building.create.foundation.gui.AllIcons;
import sophisticated.building.create.foundation.utility.Components;
import sophisticated.building.platform.ClientServices;

import javax.annotation.Nonnull;
import java.util.Collections;
import java.util.List;

public class ModifiersScreen extends AbstractSimiScreen {
	protected ModifiersScreenList list;
	protected BoxWidget addArrayButton;
	protected BoxWidget addMirrorButton;
	protected BoxWidget addRadialMirrorButton;
	protected BoxWidget closeButton;

	public ModifiersScreen() {
		super(new TranslatableComponent("effortlessbuildingexpanded.screen.modifier_settings"));
	}

	@Override
	//Create buttons and labels and add them to buttonList/labelList
	protected void init() {
		super.init();

		int listWidth = Math.min(width - 80, 300);
		int yCenter = height / 2;
		int listL = this.width / 2 - listWidth / 2;
		int listR = this.width / 2 + listWidth / 2;

		list = new ModifiersScreenList(minecraft, listWidth, height - 80, 45, 68);
		list.setLeftPos(this.width / 2 - list.getWidth() / 2);

		addRenderableWidget(list);

		initScrollEntries();

		addArrayButton = new BoxWidget(listR - 90, 10, 20, 20)
			.withPadding(2, 2)
			.withCallback(() -> addModifier(new Array()));
		addArrayButton.showingElement(AllIcons.I_ADD.asStencil().withElementRenderer(BoxWidget.gradientFactory.apply(addArrayButton)));
		addArrayButton.getToolTip().add(Components.translatable("effortlessbuildingexpanded.gui.modifier.add_array"));
		
		addMirrorButton = new BoxWidget(listR - 60, 10, 20, 20)
			.withPadding(2, 2)
			.withCallback(() -> { Mirror mirror = new Mirror(); mirror.position = playerCorner(); addModifier(mirror); });
		addMirrorButton.showingElement(AllIcons.I_ADD.asStencil().withElementRenderer(BoxWidget.gradientFactory.apply(addMirrorButton)));
		addMirrorButton.getToolTip().add(Components.translatable("effortlessbuildingexpanded.gui.modifier.add_mirror"));
		
		addRadialMirrorButton = new BoxWidget(listR - 30, 10, 20, 20)
			.withPadding(2, 2)
			.withCallback(() -> { RadialMirror mirror = new RadialMirror(); mirror.position = playerCorner(); addModifier(mirror); });
		addRadialMirrorButton.showingElement(AllIcons.I_ADD.asStencil().withElementRenderer(BoxWidget.gradientFactory.apply(addRadialMirrorButton)));
		addRadialMirrorButton.getToolTip().add(Components.translatable("effortlessbuildingexpanded.gui.modifier.add_radial_mirror"));

		closeButton = new BoxWidget(listL - 30, yCenter - 10, 20, 20)
			.withPadding(2, 2)
			.withCallback(this::onClose);
		closeButton.showingElement(AllIcons.I_CONFIG_BACK.asStencil().withElementRenderer(BoxWidget.gradientFactory.apply(closeButton)));
		closeButton.getToolTip().add(Components.translatable("effortlessbuildingexpanded.gui.modifier.close"));

		addRenderableWidget(addArrayButton);
		addRenderableWidget(addMirrorButton);
		addRenderableWidget(addRadialMirrorButton);
		addRenderableWidget(closeButton);
	}

	private void initScrollEntries() {

		list.children().clear();
		List<BaseModifier> modifierSettingsList = SophisticatedBuildingClient.BUILD_MODIFIERS.getModifierSettingsList();
		for (BaseModifier modifier : modifierSettingsList) {
			BaseModifierEntry entry = createModifierPanel(modifier);
			if (entry != null) {
				list.children().add(entry);
			}
		}
	}

	private BaseModifierEntry createModifierPanel(BaseModifier modifier) {
		if (modifier instanceof Mirror) {
			return new MirrorEntry(this, modifier);
		} else if (modifier instanceof Array) {
			return new ArrayEntry(this, modifier);
		} else if (modifier instanceof RadialMirror) {
			return new RadialMirrorEntry(this, modifier);
		} else {
			return null;
		}
	}

	//A new mirror starts at the player
	private static net.minecraft.world.phys.Vec3 playerCorner() {
		net.minecraft.client.player.LocalPlayer player = net.minecraft.client.Minecraft.getInstance().player;
		return player == null ? new net.minecraft.world.phys.Vec3(0.5, 64.5, 0.5) : net.minecraft.world.phys.Vec3.atLowerCornerOf(player.blockPosition());
	}

	private void addModifier(BaseModifier modifier) {
		BaseModifierEntry entry = createModifierPanel(modifier);
		if (entry != null) {
			list.children().add(entry);
		}
		SophisticatedBuildingClient.BUILD_MODIFIERS.addModifierSettings(modifier);
	}
	
	public void removeModifier(BaseModifierEntry entry) {
		list.children().remove(entry);
		SophisticatedBuildingClient.BUILD_MODIFIERS.removeModifierSettings(entry.modifier);
	}
	
	public boolean canMoveUp(BaseModifierEntry modifierEntry) {
		int index = list.children().indexOf(modifierEntry);
		return index > 0;
	}
	
	public boolean canMoveDown(BaseModifierEntry modifierEntry) {
		int index = list.children().indexOf(modifierEntry);
		return index < list.children().size() - 1;
	}
	
	public void moveModifierUp(BaseModifierEntry modifierEntry) {
		int index = list.children().indexOf(modifierEntry);
		if (index == 0) return;
		
		Collections.swap(list.children(), index, index - 1);
		SophisticatedBuildingClient.BUILD_MODIFIERS.moveUp(modifierEntry.modifier);
	}
	
	public void moveModifierDown(BaseModifierEntry modifierEntry) {
		int index = list.children().indexOf(modifierEntry);
		if (index == list.children().size() - 1) return;
		
		Collections.swap(list.children(), index, index + 1);
		SophisticatedBuildingClient.BUILD_MODIFIERS.moveDown(modifierEntry.modifier);
	}
	
	@Override
	public void resize(@Nonnull Minecraft client, int width, int height) {
		double scroll = list.getScrollAmount();
		init(client, width, height);
		list.setScrollAmount(scroll);
	}
	
	@Override
	protected void renderWindow(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTicks) {
	
	}
	
	@Override
	public void onClose() {
		super.onClose();
		SophisticatedBuildingClient.BUILD_MODIFIERS.save();
	}
	
	@Override
	public boolean keyPressed(int keyCode, int p_96553_, int p_96554_) {
		if (ClientServices.CLIENT.matchesKey(ClientEvents.keyBindings[1], keyCode, p_96553_)) {
			onClose();
			return true;
		}

		return super.keyPressed(keyCode, p_96553_, p_96554_);
	}
}

