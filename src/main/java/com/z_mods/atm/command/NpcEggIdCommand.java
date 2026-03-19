package com.z_mods.atm.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.command.CommandRegistryAccess;
import net.minecraft.item.ItemStack;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.NbtComponent;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.registry.Registries;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public final class NpcEggIdCommand {
    private NpcEggIdCommand() {}

    private static final String ENTITY_TAG = "EntityTag";
    private static final String NPC_CUSTOM_ID = "NpcCustomId";

    public static void register(CommandDispatcher<ServerCommandSource> dispatcher,
                                CommandRegistryAccess registryAccess,
                                CommandManager.RegistrationEnvironment environment) {
        dispatcher.register(
                CommandManager.literal("npcegg_id")
                        .requires(source -> source.hasPermissionLevel(2))
                        .then(CommandManager.literal("set")
                                .then(CommandManager.argument("id", StringArgumentType.word())
                                        .executes(ctx -> {
                                            var player = ctx.getSource().getPlayerOrThrow();
                                            ItemStack stack = player.getMainHandStack();
                                            if (!(stack.getItem() instanceof SpawnEggItem)) {
                                                ctx.getSource().sendMessage(Text.literal("[NPC Egg Id] РґРµСЂР¶Рё СЏР№С†Рѕ СЃРїР°РІРЅР° РІ СЂСѓРєРµ."));
                                                return 0;
                                            }
                                            String raw = StringArgumentType.getString(ctx, "id");
                                            String id = normalizeId(raw);
                                            NbtCompound nbt = getOrCreateNbt(stack);
                                            NbtCompound entityTag = getEntityTag(stack, nbt);
                                            entityTag.putString(NPC_CUSTOM_ID, id);
                                            ensureEntityId(stack, entityTag);
                                            writeEntityTag(stack, nbt, entityTag);
                                            ctx.getSource().sendMessage(Text.literal("[NPC Egg Id] set -> " + id));
                                            return 1;
                                        })))
                        .then(CommandManager.literal("get")
                                .executes(ctx -> {
                                    var player = ctx.getSource().getPlayerOrThrow();
                                    ItemStack stack = player.getMainHandStack();
                                    if (!(stack.getItem() instanceof SpawnEggItem)) {
                                        ctx.getSource().sendMessage(Text.literal("[NPC Egg Id] РґРµСЂР¶Рё СЏР№С†Рѕ СЃРїР°РІРЅР° РІ СЂСѓРєРµ."));
                                        return 0;
                                    }
                                    String id = getEggId(stack);
                                    ctx.getSource().sendMessage(Text.literal("[NPC Egg Id] " + (id.isBlank() ? "-" : id)));
                                    return 1;
                                }))
                        .then(CommandManager.literal("clear")
                                .executes(ctx -> {
                                    var player = ctx.getSource().getPlayerOrThrow();
                                    ItemStack stack = player.getMainHandStack();
                                    if (!(stack.getItem() instanceof SpawnEggItem)) {
                                        ctx.getSource().sendMessage(Text.literal("[NPC Egg Id] РґРµСЂР¶Рё СЏР№С†Рѕ СЃРїР°РІРЅР° РІ СЂСѓРєРµ."));
                                        return 0;
                                    }
                                    NbtCompound nbt = getNbt(stack);
                                    NbtCompound entityTag = getEntityTag(stack, nbt);
                                    if (entityTag == null || entityTag.isEmpty()) {
                                        ctx.getSource().sendMessage(Text.literal("[NPC Egg Id] СѓР¶Рµ РїСѓСЃС‚Рѕ."));
                                        return 1;
                                    }
                                    entityTag.remove(NPC_CUSTOM_ID);
                                    if (entityTag.isEmpty()) {
                                        // If only custom id was present, avoid leaving an invalid entity tag.
                                        entityTag = new NbtCompound();
                                    }
                                    writeEntityTag(stack, nbt == null ? new NbtCompound() : nbt, entityTag);
                                    ctx.getSource().sendMessage(Text.literal("[NPC Egg Id] cleared."));
                                    return 1;
                                }))
        );
    }

    private static String getEggId(ItemStack stack) {
        NbtCompound nbt = getNbt(stack);
        NbtCompound entityTag = getEntityTag(stack, nbt);
        if (entityTag == null || entityTag.isEmpty()) {
            return "";
        }
        if (!entityTag.contains(NPC_CUSTOM_ID, NbtElement.STRING_TYPE)) {
            return "";
        }
        return entityTag.getString(NPC_CUSTOM_ID);
    }

    private static String normalizeId(String raw) {
        return raw == null ? "" : raw.trim().toLowerCase(java.util.Locale.ROOT);
    }

    private static NbtCompound getOrCreateNbt(ItemStack stack) {
        NbtComponent component = stack.getOrDefault(DataComponentTypes.CUSTOM_DATA, NbtComponent.DEFAULT);
        NbtCompound nbt = component.copyNbt();
        if (nbt.isEmpty()) {
            nbt = new NbtCompound();
        }
        return nbt;
    }

    private static NbtCompound getNbt(ItemStack stack) {
        NbtComponent component = stack.get(DataComponentTypes.CUSTOM_DATA);
        return component != null ? component.copyNbt() : null;
    }

    private static void setNbt(ItemStack stack, NbtCompound nbt) {
        stack.set(DataComponentTypes.CUSTOM_DATA, NbtComponent.of(nbt));
    }

    private static NbtCompound getEntityTag(ItemStack stack, NbtCompound customData) {
        NbtComponent entityComponent = stack.get(DataComponentTypes.ENTITY_DATA);
        if (entityComponent != null) {
            return entityComponent.copyNbt();
        }
        if (customData == null || !customData.contains(ENTITY_TAG, NbtElement.COMPOUND_TYPE)) {
            return new NbtCompound();
        }
        return customData.getCompound(ENTITY_TAG);
    }

    private static void writeEntityTag(ItemStack stack, NbtCompound customData, NbtCompound entityTag) {
        if (entityTag == null || entityTag.isEmpty()) {
            stack.set(DataComponentTypes.ENTITY_DATA, null);
        } else {
            ensureEntityId(stack, entityTag);
            stack.set(DataComponentTypes.ENTITY_DATA, NbtComponent.of(entityTag));
        }
        if (customData == null) {
            customData = new NbtCompound();
        }
        if (entityTag == null || entityTag.isEmpty()) {
            customData.remove(ENTITY_TAG);
        } else {
            customData.put(ENTITY_TAG, entityTag);
        }
        setNbt(stack, customData);
    }

    private static void ensureEntityId(ItemStack stack, NbtCompound entityTag) {
        if (entityTag.contains("id", NbtElement.STRING_TYPE)) {
            return;
        }
        if (!(stack.getItem() instanceof SpawnEggItem spawnEgg)) {
            return;
        }
        var type = spawnEgg.getEntityType(stack);
        Identifier id = Registries.ENTITY_TYPE.getId(type);
        if (id != null) {
            entityTag.putString("id", id.toString());
        }
    }
}
