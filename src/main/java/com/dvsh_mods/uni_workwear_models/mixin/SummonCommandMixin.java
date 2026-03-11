package com.dvsh_mods.uni_workwear_models.mixin;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.command.CommandRegistryAccess;
import net.minecraft.command.argument.NbtCompoundArgumentType;
import net.minecraft.command.argument.RegistryEntryReferenceArgumentType;
import net.minecraft.command.argument.Vec3ArgumentType;
import net.minecraft.command.suggestion.SuggestionProviders;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.command.SummonCommand;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SummonCommand.class)
public class SummonCommandMixin {
    @Inject(method = "register", at = @At("TAIL"))
    private static void uni_addNpcIdBranch(CommandDispatcher<ServerCommandSource> dispatcher,
                                           CommandRegistryAccess registryAccess,
                                           CallbackInfo ci) {
        dispatcher.register(
                CommandManager.literal("summon")
                        .requires(source -> source.hasPermissionLevel(2))
                        .then(CommandManager.argument("entity",
                                        RegistryEntryReferenceArgumentType.registryEntry(registryAccess, RegistryKeys.ENTITY_TYPE))
                                .suggests(SuggestionProviders.SUMMONABLE_ENTITIES)
                                .then(CommandManager.argument("pos", Vec3ArgumentType.vec3())
                                        .then(CommandManager.argument("npcid", StringArgumentType.word())
                                                .executes(ctx -> summonWithNpcId(ctx, null))
                                                .then(CommandManager.argument("nbt", NbtCompoundArgumentType.nbtCompound())
                                                        .executes(ctx -> summonWithNpcId(ctx,
                                                                NbtCompoundArgumentType.getNbtCompound(ctx, "nbt"))))
                                        )
                                )
                        )
        );
    }

    private static int summonWithNpcId(CommandContext<ServerCommandSource> ctx, NbtCompound nbt) throws CommandSyntaxException {
        ServerCommandSource source = ctx.getSource();
        RegistryEntry.Reference<net.minecraft.entity.EntityType<?>> entity =
                RegistryEntryReferenceArgumentType.getRegistryEntry(ctx, "entity", RegistryKeys.ENTITY_TYPE);
        Vec3d pos = Vec3ArgumentType.getVec3(ctx, "pos");
        String id = StringArgumentType.getString(ctx, "npcid");

        NbtCompound compound = nbt == null ? new NbtCompound() : nbt.copy();
        if (id != null && !id.isBlank()) {
            compound.putString("NpcCustomId", id.trim().toLowerCase(java.util.Locale.ROOT));
        }

        SummonCommand.summon(source, entity, pos, compound, true);
        return 1;
    }
}
