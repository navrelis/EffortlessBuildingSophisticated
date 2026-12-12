package sophisticated.building.utilities;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.IntegerArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.permissions.CommandPermissionLevels;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import sophisticated.building.SophisticatedBuilding;
import sophisticated.building.attachment.AttachmentHandler;
import sophisticated.building.attachment.PowerLevel;
import sophisticated.building.network.message.PowerLevelPacket;
import sophisticated.building.platform.Services;

public class PowerLevelCommand {

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("powerlevel")
                .requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS))
                .then(Commands.literal("query").executes(ctx -> {

                    //Get your own power level
                    logPowerLevel(ctx.getSource(), ctx.getSource().getPlayerOrException());
                    return 0;

                }).then(Commands.argument("target", EntityArgument.player()).executes(ctx -> {

                    //Get power level of some player
                    Player player = EntityArgument.getPlayer(ctx, "target");
                    logPowerLevel(ctx.getSource(), player);
                    return 0;

                })))
                .then(Commands.literal("set")
                .then(Commands.argument("target", EntityArgument.player())
                .then(Commands.argument("value", IntegerArgument.integer(0, PowerLevel.MAX_POWER_LEVEL)).executes(ctx -> {

                    //Set power level
                    setPowerLevel(ctx.getSource(), EntityArgument.getPlayer(ctx, "target"), ctx.getArgument("value", Integer.class));
                    return 0;

                })))));
    }

    private static void logPowerLevel(CommandSourceStack source, Player player) {
        int powerLevel = AttachmentHandler.getPowerLevel(player);
        source.sendSuccess(() -> Component.translatable("effortlessbuildingexpanded.commands.powerlevel", player.getDisplayName(), powerLevel), false);
    }

    private static void setPowerLevel(CommandSourceStack source, Player player, int powerLevel) throws CommandSyntaxException {
        PowerLevel powerCap = AttachmentHandler.getOrCreatePowerLevel(player);
        powerCap.setPowerLevel(powerLevel);
        AttachmentHandler.setPowerLevel(player, powerCap);
        if (player instanceof ServerPlayer serverPlayer) {
            Services.NETWORK.sendToPlayer(serverPlayer, new PowerLevelPacket(powerLevel));
        }

        source.sendSuccess(() -> Component.translatable("effortlessbuildingexpanded.commands.powerlevel.success", player.getDisplayName(), powerLevel), true);
    }
}
