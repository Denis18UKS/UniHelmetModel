package com.dvsh_mods.uni_workwear_models.armor.item;

import com.dvsh_mods.uni_workwear_models.armor.render.TanosHairArmorRenderer;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.NbtComponent;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ArmorMaterial;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.animatable.client.GeoRenderProvider;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.renderer.GeoArmorRenderer;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.function.Consumer;

public final class TanosHairItem extends ArmorItem implements GeoItem {
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    public static final String ACTIVE_KEY = "ThanosImmunityActive";
    public static final String ACTIVATION_TIME_KEY = "ThanosActivationTime";
    public static final String COOLDOWN_START_KEY = "ThanosCooldownStart";
    public static final String FIRST_TIME_USED_KEY = "ThanosFirstTimeUsed";

    private static final long DURATION_TICKS = 60;
    private static final long COOLDOWN_TICKS = 600;

    private static final int THANOS_COLOR = 0x8e7cc3;

    public TanosHairItem(RegistryEntry<ArmorMaterial> armorMaterial, Type type, Settings settings) {
        super(armorMaterial, type, settings);
    }

    public NbtCompound getOrCreateNbt(ItemStack stack) {
        NbtComponent component = stack.getOrDefault(DataComponentTypes.CUSTOM_DATA, NbtComponent.DEFAULT);
        NbtCompound nbt = component.copyNbt();
        if (nbt.isEmpty()) {
            nbt = new NbtCompound();
        }
        return nbt;
    }

    public void setNbt(ItemStack stack, NbtCompound nbt) {
        stack.set(DataComponentTypes.CUSTOM_DATA, NbtComponent.of(nbt));
    }

    private static MutableText getThanosText(String message) {
        return Text.literal("<Танос> ").withColor(THANOS_COLOR)
                .append(Text.literal(message).withColor(0xFFFFFF));
    }

    public static void activateAbilityFromServer(ServerPlayerEntity player) {
        if (player == null)
            return;

        ItemStack helmet = player.getEquippedStack(EquipmentSlot.HEAD);
        if (!(helmet.getItem() instanceof TanosHairItem item))
            return;

        NbtCompound nbt = item.getOrCreateNbt(helmet);
        long currentTime = player.getWorld().getTime();

        if (nbt.getBoolean(ACTIVE_KEY)) {
            player.sendMessage(Text.literal("§cСпособность уже активна!"), true);
            return;
        }

        if (nbt.contains(COOLDOWN_START_KEY)) {
            long cooldownStart = nbt.getLong(COOLDOWN_START_KEY);
            long ticksPassed = currentTime - cooldownStart;

            if (ticksPassed < COOLDOWN_TICKS) {
                double secondsLeft = (COOLDOWN_TICKS - ticksPassed) / 20.0;
                player.sendMessage(Text.literal(
                        "§cСпособность перезаряжается! Осталось: §e" + String.format("%.1f", secondsLeft) + " §cсек"),
                        true);
                return;
            }
        }

        nbt.putBoolean(ACTIVE_KEY, true);
        nbt.putLong(ACTIVATION_TIME_KEY, currentTime);

        if (!nbt.getBoolean(FIRST_TIME_USED_KEY)) {
            nbt.putBoolean(FIRST_TIME_USED_KEY, true);

            for (ServerPlayerEntity p : player.server.getPlayerManager().getPlayerList()) {
                p.sendMessage(getThanosText("Пока мир замер на паузе — вы в движении."), false);
                p.sendMessage(getThanosText("Но не чаще, чем раз в полминуты. Не жадничайте."), false);
            }
        }

        item.setNbt(helmet, nbt);

        player.getWorld().playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.BLOCK_BEACON_ACTIVATE, SoundCategory.PLAYERS, 1.0F, 1.2F);

        player.sendMessage(Text.literal("§a✨ ИММУНИТЕТ АКТИВИРОВАН! Двигайтесь! ✨"), true);

        player.addCommandTag("thanos_immune");
    }

    @Override
    public void inventoryTick(ItemStack stack, World world, Entity entity, int slot, boolean selected) {
        super.inventoryTick(stack, world, entity, slot, selected);

        if (!(entity instanceof PlayerEntity player) || slot != EquipmentSlot.HEAD.getEntitySlotId())
            return;

        NbtCompound nbt = getOrCreateNbt(stack);
        long currentTime = world.getTime();

        if (nbt.getBoolean(ACTIVE_KEY)) {
            long activationTime = nbt.getLong(ACTIVATION_TIME_KEY);
            long activeTicks = currentTime - activationTime;

            if (world instanceof ServerWorld serverWorld) {
                serverWorld.spawnParticles(ParticleTypes.HAPPY_VILLAGER,
                        player.getX(), player.getY() + 1.0, player.getZ(),
                        18, 0.55, 0.9, 0.55, 0.02);
            }

            if (activeTicks >= DURATION_TICKS) {
                nbt.remove(ACTIVE_KEY);
                nbt.putLong(COOLDOWN_START_KEY, currentTime);
                setNbt(stack, nbt);

                player.removeCommandTag("thanos_immune");
                world.playSound(null, player.getX(), player.getY(), player.getZ(),
                        SoundEvents.BLOCK_BEACON_DEACTIVATE, SoundCategory.PLAYERS, 1.0F, 0.8F);

                if (!world.isClient) {
                    player.sendMessage(Text.literal("§cИммунитет закончился! Замрите!"), true);
                }
            } else {
                double secondsLeft = (DURATION_TICKS - activeTicks) / 20.0;
                if (!world.isClient) {
                    player.sendMessage(Text.literal("§aИммунитет: §f" + String.format("%.1f", secondsLeft) + " сек"),
                            true);
                }
            }
            return;
        }

        if (!world.isClient && nbt.contains(COOLDOWN_START_KEY)) {
            long cooldownStart = nbt.getLong(COOLDOWN_START_KEY);
            long ticksPassed = currentTime - cooldownStart;

            if (ticksPassed < COOLDOWN_TICKS) {
                long ticksLeft = COOLDOWN_TICKS - ticksPassed;
                double secondsLeft = ticksLeft / 20.0;
                int percentage = (int) ((ticksPassed * 100) / COOLDOWN_TICKS);

                StringBuilder bar = new StringBuilder("§7[");
                int filledBars = percentage / 10;
                for (int i = 0; i < 10; i++) {
                    if (i < filledBars)
                        bar.append("§a█");
                    else
                        bar.append("§7░");
                }
                bar.append("§7]");

                player.sendMessage(
                        Text.literal("§2Иммунитет: " + bar.toString() + " §e" + String.format("%.1f сек", secondsLeft)),
                        true);
            }
        }
    }

    @Override
    public void createGeoRenderer(Consumer<GeoRenderProvider> consumer) {
        consumer.accept(new GeoRenderProvider() {
            private GeoArmorRenderer<?> renderer;

            @Override
            public <T extends LivingEntity> BipedEntityModel<?> getGeoArmorRenderer(@Nullable T livingEntity,
                    ItemStack itemStack, @Nullable EquipmentSlot equipmentSlot,
                    @Nullable BipedEntityModel<T> original) {
                if (this.renderer == null)
                    this.renderer = new TanosHairArmorRenderer();
                return this.renderer;
            }
        });
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "controller", 0, state -> PlayState.CONTINUE));
    }

    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }
}
