package sophisticated.building.gui.elements;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import sophisticated.building.create.foundation.gui.widget.Label;
import sophisticated.building.create.foundation.gui.widget.ScrollInput;
import sophisticated.building.create.foundation.utility.Components;
import sophisticated.building.create.foundation.utility.Lang;
import sophisticated.building.create.AllKeys;
import org.jetbrains.annotations.NotNull;
import org.joml.Matrix3x2fStack;
import org.lwjgl.glfw.GLFW;

/**
 * Extended ScrollInput with keyboard support for Minecraft 1.21.1+
 * where scroll wheel input may not work in some GUI contexts.
 * 
 * Supports:
 * - Scroll wheel (when working)
 * - Arrow keys (Up/Right = increase, Down/Left = decrease)
 * - +/- keys for increment/decrement
 * - PageUp/PageDown for larger steps
 * - Click to focus, then use keyboard
 */
public class LabeledScrollInput extends ScrollInput {
    protected Label label;
    protected final Component controlScrollsSlowerText = Lang.translateDirect("gui.scrollInput.controlScrollsSlower");
    protected final Component keyboardControlsText = Component.translatable("effortlessbuildingremastered.gui.scroll_input.keyboard").withStyle(ChatFormatting.ITALIC, ChatFormatting.DARK_GRAY);
    protected boolean controlScrollsSlower;
    protected boolean focused = false;
    
    public LabeledScrollInput(int xIn, int yIn, int widthIn, int heightIn) {
        super(xIn, yIn, widthIn, heightIn);
        min = Integer.MIN_VALUE;
        max = Integer.MAX_VALUE;
        
        label = new Label(0, 0, Components.immutableEmpty()).withShadow();
        writingTo(label);
    }
    
    public LabeledScrollInput showControlScrollsSlowerTooltip() {
        controlScrollsSlower = true;
        return this;
    }

    @Override
    public void doRender(@NotNull GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTicks) {
        super.doRender(guiGraphics, mouseX, mouseY, partialTicks);

        Font font = Minecraft.getInstance().font;
        int textWidth = label.text == null ? 0 : font.width(label.text);
        int room = width - 4;
        if (textWidth <= room) {
            label.setX(getX() + width / 2 - textWidth / 2);
            label.setY(getY() + height / 2 - font.lineHeight / 2);
            label.render(guiGraphics, mouseX, mouseY, partialTicks);
        } else {
            // A long number (e.g. a coordinate far from spawn) is drawn smaller instead of running out of the field
            float scale = room / (float) textWidth;
            Matrix3x2fStack pose = guiGraphics.pose();
            pose.pushMatrix();
            pose.translate(getX() + width / 2f, getY() + height / 2f);
            pose.scale(scale, scale);
            guiGraphics.drawString(font, label.text, -textWidth / 2, -font.lineHeight / 2, 0xFFFFFFFF, true);
            pose.popMatrix();
        }
        
        // Draw focus indicator when focused
        if (focused && visible) {
            int borderColor = 0xFFFFFF55; // Yellow tint for focus
            // The four fills of GuiGraphics#renderOutline, drawn now (1.21.10 only has the deferred
            // submitOutline, drawn on top of the whole screen and outside any scissor)
            int x = getX() - 1;
            int y = getY() - 1;
            int w = width + 2;
            int h = height + 2;
            guiGraphics.fill(x, y, x + w, y + 1, borderColor);
            guiGraphics.fill(x, y + h - 1, x + w, y + h, borderColor);
            guiGraphics.fill(x, y + 1, x + 1, y + h - 1, borderColor);
            guiGraphics.fill(x + w - 1, y + 1, x + w, y + h - 1, borderColor);
        }
    }
    
    @Override
    public void onClick(MouseButtonEvent event, boolean doubleClick) {
        super.onClick(event, doubleClick);
        // Toggle focus on click
        focused = true;
    }
    
    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (this.visible && this.isHovered) {
            focused = true;
            return super.mouseClicked(event, doubleClick);
        } else {
            // Clicked elsewhere, unfocus
            focused = false;
        }
        return false;
    }
    
    /**
     * Handle keyboard input for value adjustment.
     * Works when widget is hovered OR focused.
     */
    @Override
    public boolean keyPressed(KeyEvent event) {
        if (!this.visible) return false;
        if (!this.isHovered && !focused) return false;
        
        int priorState = state;
        boolean shifted = AllKeys.shiftDown();
        int stepSize = shifted ? shiftStep : 1;
        int largeStep = shiftStep * 5; // For PageUp/PageDown
        
        switch (event.key()) {
            case GLFW.GLFW_KEY_UP:
            case GLFW.GLFW_KEY_RIGHT:
            case GLFW.GLFW_KEY_KP_ADD:
            case GLFW.GLFW_KEY_EQUAL: // + key (shift+= on US keyboards)
                state += stepSize;
                break;
                
            case GLFW.GLFW_KEY_DOWN:
            case GLFW.GLFW_KEY_LEFT:
            case GLFW.GLFW_KEY_KP_SUBTRACT:
            case GLFW.GLFW_KEY_MINUS:
                state -= stepSize;
                break;
                
            case GLFW.GLFW_KEY_PAGE_UP:
                state += largeStep;
                break;
                
            case GLFW.GLFW_KEY_PAGE_DOWN:
                state -= largeStep;
                break;
                
            case GLFW.GLFW_KEY_HOME:
                state = min;
                break;
                
            case GLFW.GLFW_KEY_END:
                state = max - 1;
                break;
                
            default:
                return super.keyPressed(event);
        }
        
        clampState();
        
        if (priorState != state) {
            onChanged();
        }
        
        return true;
    }
    
    @Override
    protected void updateTooltip() {
        super.updateTooltip();
        // Always show keyboard controls hint
        toolTip.add(keyboardControlsText);
        if (title == null || !controlScrollsSlower)
            return;
        toolTip.add(controlScrollsSlowerText.plainCopy()
            .withStyle(ChatFormatting.ITALIC, ChatFormatting.DARK_GRAY));
    }
}
