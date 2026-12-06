package sophisticated.building.gui;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import sophisticated.building.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import sophisticated.building.SophisticatedBuilding;
import sophisticated.building.item.OmegaRandomizerBagItem;
import sophisticated.building.utilities.InventoryHelper;

import javax.annotation.ParametersAreNonnullByDefault;
import java.util.HashSet;
import java.util.Set;

@ParametersAreNonnullByDefault
public class OmegaRandomizerBagScreen extends AbstractContainerScreen<OmegaRandomizerBagContainer> {
	private Inventory inventory;

	private static final ResourceLocation guiTextures = SophisticatedBuilding.asResource("textures/gui/container/omegarandomizerbag.png");
	
	// Red overlay color (semi-transparent red)
	private static final int MISSING_ITEM_COLOR = 0x80FF0000;
	
	private Button resetWeightsButton;


	public OmegaRandomizerBagScreen(OmegaRandomizerBagContainer randomizerBagContainer, Inventory playerInventory, Component title) {
		super(randomizerBagContainer, playerInventory, title);
		this.inventory = playerInventory;
		imageHeight = 221; // Taller to fit 6 rows + player inventory
		imageWidth = 176;
	}

	@Override
	protected void init() {
		super.init();
		
		resetWeightsButton = BagWeights.resetButton(leftPos, topPos, imageWidth, menu, OmegaRandomizerBagItem.INV_SIZE);
		this.addRenderableWidget(resetWeightsButton);
	}

	@Override
	public void render(PoseStack poseStack, int mouseX, int mouseY, float partialTicks) {
		GuiGraphics guiGraphics = new GuiGraphics(poseStack);
		// The dimmed world behind the screen (drawn by super.render from 1.20.2 on)
		this.renderBackground(poseStack);
		super.render(poseStack, mouseX, mouseY, partialTicks);
		this.renderTooltip(poseStack, mouseX, mouseY);
		BagTitle.renderTooltip(guiGraphics, this.font, this.title, leftPos, topPos, imageWidth, mouseX, mouseY);
		
		// Render weight badges and tooltips
		BagWeights.renderBadges(menu, OmegaRandomizerBagItem.INV_SIZE, leftPos, topPos, guiGraphics, mouseX, mouseY);
	}

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
		return BagWeights.scroll(menu, OmegaRandomizerBagItem.INV_SIZE, leftPos, topPos, mouseX, mouseY, delta)
				|| super.mouseScrolled(mouseX, mouseY, delta);
	}

	@Override
	protected void renderLabels(PoseStack poseStack, int mouseX, int mouseY) {
		GuiGraphics guiGraphics = new GuiGraphics(poseStack);
		BagTitle.draw(guiGraphics, this.font, this.title, imageWidth, 0xF2F5FA);
		guiGraphics.drawString(this.font, this.playerInventoryTitle, 8, imageHeight - 94, 0xAEB6C2, false);
	}

	@Override
	protected void renderBg(PoseStack poseStack, float partialTicks, int mouseX, int mouseY) {
		GuiGraphics guiGraphics = new GuiGraphics(poseStack);
		int marginHorizontal = (width - imageWidth) / 2;
		int marginVertical = (height - imageHeight) / 2;
		guiGraphics.blit(guiTextures, marginHorizontal, marginVertical, 0, 0, imageWidth, imageHeight);
		
		// Render red overlay on slots where player doesn't have the item in inventory
		renderMissingItemOverlays(guiGraphics);
	}
	
	protected void renderMissingItemOverlays(GuiGraphics guiGraphics) {
		Set<Item> missingItems = getMissingItems();
		if (missingItems.isEmpty()) return;
		
		for (int i = 0; i < OmegaRandomizerBagItem.INV_SIZE; i++) {
			Slot slot = this.menu.getSlot(i);
			if (slot == null) {
				continue;
			}
			ItemStack stack = slot.getItem();
			
			if (!stack.isEmpty() && missingItems.contains(stack.getItem())) {
				int x = leftPos + slot.x;
				int y = topPos + slot.y;
				guiGraphics.fill(x, y, x + 16, y + 16, MISSING_ITEM_COLOR);
			}
		}
	}
	
	protected Set<Item> getMissingItems() {
		Set<Item> missing = new HashSet<>();
		if (inventory.player == null) return missing;
		if (inventory.player.isCreative()) return missing;
		
		for (int i = 0; i < OmegaRandomizerBagItem.INV_SIZE; i++) {
			Slot slot = this.menu.getSlot(i);
			if (slot == null) {
				continue;
			}
			ItemStack stack = slot.getItem();
			
			if (!stack.isEmpty()) {
				int available = InventoryHelper.findTotalItemsInInventory(inventory.player, stack.getItem());
				if (available <= 0) {
					missing.add(stack.getItem());
				}
			}
		}
		return missing;
	}
}
