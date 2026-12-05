package sophisticated.building.fabric.platform;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import sophisticated.building.platform.services.IClientHelper;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class FabricClientHelper implements IClientHelper {

    @Override
    public KeyMapping.Category createKeyCategory(Identifier id) {
        return KeyMapping.Category.register(id);
    }

    @Override
    public KeyMapping createKeyMapping(String name, int keyCode, boolean controlModifier, KeyMapping.Category category) {
        return new KeyMapping(name, InputConstants.Type.KEYBOARD, keyCode, category);
    }

    @Override
    public boolean isControlModifierSatisfied() {
        return Minecraft.getInstance().hasControlDown();
    }

    @Override
    public InputConstants.Key getBoundKey(KeyMapping keyMapping) {
        return KeyMappingHelper.getBoundKeyOf(keyMapping);
    }

    @Override
    public boolean matchesKey(KeyMapping keyMapping, KeyEvent event) {
        return keyMapping.matches(event);
    }

    @Override
    public boolean isActiveAndMatches(KeyMapping keyMapping, KeyEvent event) {
        return keyMapping.matches(event);
    }

    @Override
    public Locale getLocale() {
        return Locale.getDefault();
    }

    @Override
    public List<BlockStateModelPart> collectModelParts(BlockStateModel model, BlockState state, RandomSource random) {
        List<BlockStateModelPart> parts = new ArrayList<>();
        model.collectParts(random, parts);
        return parts;
    }
}
