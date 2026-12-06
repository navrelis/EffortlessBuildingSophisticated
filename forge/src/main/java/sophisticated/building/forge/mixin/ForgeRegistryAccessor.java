package sophisticated.building.forge.mixin;

import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.registries.ForgeRegistry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/** {@code ForgeRegistry.addAlias}, package-private in Forge 41-43 (public since Forge 44), for {@code ForgeLegacyIds}. */
@Mixin(value = ForgeRegistry.class, remap = false)
public interface ForgeRegistryAccessor {

    @Invoker("addAlias")
    void effortlessbuildingremastered$addAlias(ResourceLocation from, ResourceLocation to);
}
