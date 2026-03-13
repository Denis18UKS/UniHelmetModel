package com.dvsh_mods.uni_workwear_models.armor.item;

import com.dvsh_mods.uni_workwear_models.armor.render.CatNoirHairArmorRenderer;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.NbtComponent;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ArmorMaterial;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.animatable.client.GeoRenderProvider;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.renderer.GeoArmorRenderer;
import software.bernie.geckolib.util.GeckoLibUtil;
import java.util.function.Consumer;

public final class CatNoirHairItem extends ArmorItem implements GeoItem {
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    private static final String LAST_ABILITY_TICK_KEY = "CatNoirLastAbilityTick";
    private static final long COOLDOWN_TICKS = 200; // 10 секунд

    public CatNoirHairItem(RegistryEntry<ArmorMaterial> armorMaterial, Type type, Settings settings) {
        super(armorMaterial, type, settings);
    }

    private NbtCompound getOrCreateNbt(ItemStack stack) {
        NbtComponent component = stack.getOrDefault(DataComponentTypes.CUSTOM_DATA, NbtComponent.DEFAULT);
        NbtCompound nbt = component.copyNbt();
        if (nbt.isEmpty()) {
            nbt = new NbtCompound();
        }
        return nbt;
    }

    private void setNbt(ItemStack stack, NbtCompound nbt) {
        stack.set(DataComponentTypes.CUSTOM_DATA, NbtComponent.of(nbt));
    }

    public static void activateAbilityFromServer(ServerPlayerEntity player) {
        if (player == null) {
            return;
        }
        ItemStack helmet = player.getEquippedStack(EquipmentSlot.HEAD);
        if (!(helmet.getItem() instanceof CatNoirHairItem item)) {
            return;
        }

        long now = player.getWorld().getTime();
        NbtCompound nbt = item.getOrCreateNbt(helmet);
        if (nbt.contains(LAST_ABILITY_TICK_KEY)) {
            long last = nbt.getLong(LAST_ABILITY_TICK_KEY);
            long passed = now - last;
            if (passed < COOLDOWN_TICKS) {
                double secondsLeft = (COOLDOWN_TICKS - passed) / 20.0;
                player.sendMessage(Text.literal("\u00A7c\u041A\u0430\u0442\u0430\u043A\u043B\u0438\u0437\u043C \u043F\u0435\u0440\u0435\u0437\u0430\u0440\u044F\u0436\u0430\u0435\u0442\u0441\u044F: " + String.format("%.1f", secondsLeft) + "\u0441"), true);
                return;
            }
        }

        nbt.putLong(LAST_ABILITY_TICK_KEY, now);
        item.setNbt(helmet, nbt);

        if (!(player.getWorld() instanceof ServerWorld world)) {
            return;
        }

        Vec3d center = player.getPos();
        double radius = 5.0;

        world.playSound(null, center.x, center.y, center.z,
                SoundEvents.ENTITY_WITHER_SHOOT, SoundCategory.PLAYERS, 1.0f, 0.7f);

        world.spawnParticles(ParticleTypes.EXPLOSION,
                center.x, center.y + 1.0, center.z, 6, 0.3, 0.3, 0.3, 0.02);

        for (int i = 0; i < 24; i++) {
            double angle = (Math.PI * 2.0) * (i / 24.0);
            double x = center.x + Math.cos(angle) * radius;
            double z = center.z + Math.sin(angle) * radius;
            world.spawnParticles(new DustParticleEffect(new Vector3f(0.1f, 0.9f, 0.1f), 1.8f),
                    x, center.y + 0.5, z, 2, 0.1, 0.2, 0.1, 0.02);
            world.spawnParticles(new DustParticleEffect(new Vector3f(0.0f, 0.0f, 0.0f), 1.4f),
                    x, center.y + 0.8, z, 1, 0.1, 0.2, 0.1, 0.01);
        }

        Box box = new Box(center.add(-radius, -2.0, -radius), center.add(radius, 3.0, radius));
        for (LivingEntity target : world.getEntitiesByClass(LivingEntity.class, box, e -> e != player && e.isAlive())) {
            if (target instanceof net.minecraft.entity.player.PlayerEntity playerTarget
                    && (playerTarget.isCreative() || playerTarget.isSpectator())) {
                continue;
            }
            target.damage(player.getDamageSources().playerAttack(player), 12.0f);
            Vec3d dir = target.getPos().subtract(center).normalize();
            target.addVelocity(dir.x * 0.8, 0.4, dir.z * 0.8);
            target.velocityModified = true;
            target.addStatusEffect(new StatusEffectInstance(StatusEffects.WEAKNESS, 100, 1));
        }

        player.sendMessage(Text.literal("\u00A7a\u041A\u0430\u0442\u0430\u043A\u043B\u0438\u0437\u043C \u0430\u043A\u0442\u0438\u0432\u0438\u0440\u043E\u0432\u0430\u043D!"), true);
    }

    @Override
    public void createGeoRenderer(Consumer<GeoRenderProvider> consumer) {
        consumer.accept(new GeoRenderProvider() {
            private GeoArmorRenderer<?> renderer;
            @Override
            public <T extends LivingEntity> BipedEntityModel<?> getGeoArmorRenderer(@Nullable T livingEntity, ItemStack itemStack, @Nullable EquipmentSlot equipmentSlot, @Nullable BipedEntityModel<T> original) {
                if (this.renderer == null)
                    this.renderer = new CatNoirHairArmorRenderer();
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
