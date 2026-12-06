package sophisticated.building.gui;

import net.minecraft.network.chat.TranslatableComponent;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import sophisticated.building.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import sophisticated.building.item.WeightedRandomizerBagItem;
import sophisticated.building.network.message.OmegaBagWeightPacket;
import sophisticated.building.platform.Services;

import javax.annotation.ParametersAreNonnullByDefault;
import java.util.ArrayList;
import java.util.List;

/**
 * The slot weights of the diamond and omega randomizer bag in their screens: badges with the weight, a tooltip with the
 * chance, scrolling to change a weight and the reset button.
 */
@ParametersAreNonnullByDefault
final class BagWeights {
	// Reused across frames to avoid allocating a new native buffer for every badge on every render
	// (see sophisticated.building.render.RenderHandler for the same pattern elsewhere in this codebase).
	private static final BufferBuilder WEIGHT_BADGE_BUFFER = new BufferBuilder(1536);
	// Weight steps of the scroll wheel
	private static final int[] WEIGHT_STEPS = {1, 2, 3, 4, 5, 7, 10, 15, 20, 30, 40, 50, 65, 80, 90};

	private BagWeights() {
	}

	static Button resetButton(int leftPos, int topPos, int imageWidth, AbstractContainerMenu menu, int size) {
		return new Button(leftPos + imageWidth + 4, topPos + 4, 40, 16, new TranslatableComponent("effortlessbuildingexpanded.gui.omega_bag.reset"), button -> reset(menu, size));
	}

	private static void reset(AbstractContainerMenu menu, int size) {
		if (Minecraft.getInstance().player == null) {
			return;
		}
		ItemStack heldBag = Minecraft.getInstance().player.getItemInHand(InteractionHand.MAIN_HAND);
		if (heldBag.getItem() instanceof WeightedRandomizerBagItem) { WeightedRandomizerBagItem bag = (WeightedRandomizerBagItem) heldBag.getItem();
			// Reset all weights to 1
			for (int i = 0; i < size; i++) {
				Slot slot = menu.getSlot(i);
				if (slot != null && !slot.getItem().isEmpty()) {
					int currentWeight = bag.getSlotWeight(heldBag, i);
					if (currentWeight != 1) {
						Services.NETWORK.sendToServer(new OmegaBagWeightPacket(i, 1));
						bag.setSlotWeight(heldBag, i, 1);
					}
				}
			}
		}
	}

	/** Scrolling over a template slot changes its weight; true if the mouse was over one. */
	static boolean scroll(AbstractContainerMenu menu, int size, int leftPos, int topPos, double mouseX, double mouseY, double scrollY) {
		if (Minecraft.getInstance().player == null) {
			return false;
		}
		for (int i = 0; i < size; i++) {
			Slot slot = menu.getSlot(i);
			if (slot == null) {
				continue;
			}
			int slotX = leftPos + slot.x;
			int slotY = topPos + slot.y;

			if (mouseX >= slotX && mouseX < slotX + 16 && mouseY >= slotY && mouseY < slotY + 16) {
				ItemStack heldBag = Minecraft.getInstance().player.getItemInHand(InteractionHand.MAIN_HAND);
				if (heldBag.getItem() instanceof WeightedRandomizerBagItem) { WeightedRandomizerBagItem bag = (WeightedRandomizerBagItem) heldBag.getItem();
					int currentWeight = bag.getSlotWeight(heldBag, i);
					int newWeight = currentWeight;

					int currentIndex = 0;
					for (int j = 0; j < WEIGHT_STEPS.length; j++) {
						if (WEIGHT_STEPS[j] == currentWeight) { currentIndex = j; break; }
						if (WEIGHT_STEPS[j] > currentWeight) { currentIndex = Math.max(0, j - 1); break; }
					}

					if (scrollY > 0 && currentIndex < WEIGHT_STEPS.length - 1) { // Scroll up = increase
						newWeight = WEIGHT_STEPS[currentIndex + 1];
					} else if (scrollY < 0 && currentIndex > 0) { // Scroll down = decrease
						newWeight = WEIGHT_STEPS[currentIndex - 1];
					}

					if (newWeight != currentWeight) {
						// Send packet to server
						Services.NETWORK.sendToServer(new OmegaBagWeightPacket(i, newWeight));
						// Update locally for instant feedback
						bag.setSlotWeight(heldBag, i, newWeight);
					}
				}
				return true;
			}
		}
		return false;
	}

	static void renderBadges(AbstractContainerMenu menu, int size, int leftPos, int topPos, GuiGraphics guiGraphics, int mouseX, int mouseY) {
		if (Minecraft.getInstance().player == null) {
			return;
		}
		ItemStack heldBag = Minecraft.getInstance().player.getItemInHand(InteractionHand.MAIN_HAND);
		if (!(heldBag.getItem() instanceof WeightedRandomizerBagItem)) return;
		WeightedRandomizerBagItem bag = (WeightedRandomizerBagItem) heldBag.getItem();
		
		Font font = Minecraft.getInstance().font;
		PoseStack ms = guiGraphics.pose();
		
		// Calculate total weight for percentage tooltip
		int totalWeight = 0;
		int[] weights = new int[size];
		for (int i = 0; i < size; i++) {
			Slot slot = menu.getSlot(i);
			if (slot == null) {
				continue;
			}
			if (!slot.getItem().isEmpty()) {
				weights[i] = bag.getSlotWeight(heldBag, i);
				totalWeight += weights[i];
			}
		}
		
		// Render weight badges
		for (int i = 0; i < size; i++) {
			Slot slot = menu.getSlot(i);
			if (slot == null || slot.getItem().isEmpty()) continue;
			
			int weight = weights[i];
			int slotX = leftPos + slot.x;
			int slotY = topPos + slot.y;
			
			// Render weight badge in top-right corner of slot
			ms.pushPose();
			ms.translate(0, 0, 400); // draw above slot contents
			
			String weightText = String.valueOf(weight);
			int textWidth = font.width(weightText);
			int badgeX = slotX + 16 - textWidth - 2;
			int badgeY = slotY + 1;
			int badgeHeight = font.lineHeight;
			
			// Color gradient from green (low weight) to dark red (high weight)
			int color;
			if (weight <= 1) color = 0xFF00FF00; // Bright green
			else if (weight <= 4) color = 0xFF55FF55; // Light green
			else if (weight <= 7) color = 0xFF88FF00; // Yellow-green
			else if (weight <= 15) color = 0xFFFFFF00; // Yellow
			else if (weight <= 30) color = 0xFFFFAA00; // Orange
			else if (weight <= 50) color = 0xFFFF5500; // Dark orange
			else if (weight <= 70) color = 0xFFFF2200; // Red-orange
			else color = 0xFFCC0000; // Dark red for 71+
			
			// Draw a subtle background behind the weight for readability
			RenderSystem.disableDepthTest();
			guiGraphics.fill(badgeX - 2, badgeY - 1, badgeX + textWidth + 2, badgeY + badgeHeight, 0xAA000000);
			RenderSystem.enableDepthTest();
			
			// Unlike 1.21.4, GuiGraphics on 1.21.1 does not batch fill()/blit() calls (they draw
			// immediately), so the badge background above is already on screen before the text
			// below is drawn — no explicit flush() is needed here to preserve draw order (matches
			// RenderHandler#drawRandomizerHUDItem/renderMissingItemBar, which reuse buffers the
			// same way without flushing).
			MultiBufferSource.BufferSource buffer = MultiBufferSource.immediate(WEIGHT_BADGE_BUFFER);
			font.drawInBatch(weightText, badgeX, badgeY, color, true, ms.last().pose(), buffer, false, 0, 15728880);
			buffer.endBatch();
			
			ms.popPose();
			
			// Check if mouse is hovering over this slot for tooltip
			if (mouseX >= slotX && mouseX < slotX + 16 && mouseY >= slotY && mouseY < slotY + 16 && totalWeight > 0) {
				float percentage = (weight * 100.0f) / totalWeight;
				List<Component> tooltip = new ArrayList<>();
				tooltip.add(new TranslatableComponent("effortlessbuildingexpanded.gui.omega_bag.weight", weight).withStyle(ChatFormatting.GOLD));
				tooltip.add(new TranslatableComponent("effortlessbuildingexpanded.gui.omega_bag.chance", String.format("%.1f", percentage)).withStyle(ChatFormatting.YELLOW));
				tooltip.add(new TranslatableComponent("effortlessbuildingexpanded.gui.omega_bag.scroll").withStyle(ChatFormatting.GRAY).withStyle(ChatFormatting.ITALIC));
				
				// Offset tooltip to not overlap with item name tooltip (render below and to the right)
				guiGraphics.renderComponentTooltip(font, tooltip, (int)mouseX + 12, (int)mouseY + 24);
			}
		}
	}
}

