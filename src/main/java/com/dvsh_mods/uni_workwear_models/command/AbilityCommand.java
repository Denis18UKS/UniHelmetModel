package com.dvsh_mods.uni_workwear_models.command;

import com.dvsh_mods.uni_workwear_models.armor.item.CatNoirHairItem;
import com.dvsh_mods.uni_workwear_models.armor.item.SuperMarioHairItem;
import com.dvsh_mods.uni_workwear_models.armor.item.TanosHairItem;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.command.CommandRegistryAccess;
import net.minecraft.command.argument.EntityArgumentType;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

import java.util.Collection;

public final class AbilityCommand {
    private AbilityCommand() {
    }

    public static void register(CommandDispatcher<ServerCommandSource> dispatcher) {
        register(dispatcher, null, null);
    }

    public static void register(CommandDispatcher<ServerCommandSource> dispatcher,
                                CommandRegistryAccess registryAccess,
                                CommandManager.RegistrationEnvironment environment) {
        dispatcher.register(CommandManager.literal("ability")
                .requires(source -> source.hasPermissionLevel(2))
                .then(CommandManager.literal("use")
                        .executes(ctx -> use(ctx, java.util.List.of(ctx.getSource().getPlayerOrThrow())))
                        .then(CommandManager.argument("targets", EntityArgumentType.players())
                                .executes(ctx -> use(ctx, EntityArgumentType.getPlayers(ctx, "targets"))))));
    }

    private static int use(CommandContext<ServerCommandSource> ctx, Collection<ServerPlayerEntity> targets) {
        int applied = 0;
        for (ServerPlayerEntity player : targets) {
            var helmet = player.getEquippedStack(net.minecraft.entity.EquipmentSlot.HEAD);
            if (helmet.getItem() instanceof SuperMarioHairItem) {
                SuperMarioHairItem.performSuperJumpFromServer(player);
                applied++;
                continue;
            }
            if (helmet.getItem() instanceof CatNoirHairItem) {
                CatNoirHairItem.activateAbilityFromServer(player);
                applied++;
                continue;
            }
            if (helmet.getItem() instanceof TanosHairItem) {
                TanosHairItem.activateAbilityFromServer(player);
                applied++;
                continue;
            }
            player.sendMessage(Text.literal("\u00A7c\u0421\u043F\u043E\u0441\u043E\u0431\u043D\u043E\u0441\u0442\u044C \u043D\u0435\u0434\u043E\u0441\u0442\u0443\u043F\u043D\u0430: \u043D\u0435\u0442 \u043F\u043E\u0434\u0445\u043E\u0434\u044F\u0449\u0435\u0439 \u043F\u0440\u0438\u0447\u0451\u0441\u043A\u0438."), true);
        }
        if (targets.size() > 1) {
            final int appliedCount = applied;
            ctx.getSource().sendFeedback(() -> Text.literal("§a[Ability] Activated: " + appliedCount), false);
        }
        return applied;
    }
}
