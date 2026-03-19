package com.z_mods.atm.armor.item;

import com.z_mods.atm.armor.render.HairRenderManager;
import com.z_mods.atm.init.ModItems;
import com.z_mods.atm.init.ModSounds;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ArmorMaterial;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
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

public final class RickHairItem extends ArmorItem implements GeoItem {
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    // Hot-cold detector tuning
    public static double DETECTION_RANGE = 24.0;
    public static int PING_INTERVAL_TICKS = 10;
    public static float MIN_VOLUME = 0.25F;
    public static float MAX_VOLUME = 1.00F;
    public static float MIN_PITCH = 0.80F;
    public static float MAX_PITCH = 1.80F;

    public RickHairItem(RegistryEntry<ArmorMaterial> armorMaterial, Type type, Settings settings) {
        super(armorMaterial, type, settings);
    }

    @Override
    public void inventoryTick(ItemStack stack, net.minecraft.world.World world, Entity entity, int slot, boolean selected) {
        super.inventoryTick(stack, world, entity, slot, selected);

        if (!(entity instanceof net.minecraft.entity.player.PlayerEntity player)) {
            return;
        }
        if (world.isClient) {
            return;
        }
        if (!(player.getEquippedStack(EquipmentSlot.HEAD).getItem() instanceof RickHairItem)) {
            return;
        }
        if (player.getEquippedStack(EquipmentSlot.HEAD) != stack) {
            return;
        }
        if (player.age % PING_INTERVAL_TICKS != 0) {
            return;
        }

        ServerWorld serverWorld = (ServerWorld) world;
        Box scanBox = player.getBoundingBox().expand(DETECTION_RANGE);

        ItemEntity nearest = serverWorld.getEntitiesByClass(
                ItemEntity.class,
                scanBox,
                item -> item.isAlive() && item.getStack().isOf(ModItems.REACTIVE)
        ).stream().min((a, b) -> Double.compare(a.squaredDistanceTo(player), b.squaredDistanceTo(player))).orElse(null);

        double nearestDistance = Double.MAX_VALUE;
        if (nearest != null) {
            nearestDistance = Math.sqrt(nearest.squaredDistanceTo(player));
        }

        double chestDistance = findNearestReactiveChestDistance(player, serverWorld);
        if (chestDistance > 0.0D && chestDistance < nearestDistance) {
            nearestDistance = chestDistance;
        }

        if (nearestDistance == Double.MAX_VALUE) {
            return;
        }

        double normalized = Math.max(0.0, Math.min(1.0, 1.0 - (nearestDistance / DETECTION_RANGE)));

        float volume = (float) (MIN_VOLUME + (MAX_VOLUME - MIN_VOLUME) * normalized);
        float pitch = (float) (MIN_PITCH + (MAX_PITCH - MIN_PITCH) * normalized);

        serverWorld.playSound(
                null,
                player.getX(),
                player.getY(),
                player.getZ(),
                ModSounds.SONAR_REACTIVE,
                SoundCategory.PLAYERS,
                volume,
                pitch
        );
    }

    private static double findNearestReactiveChestDistance(net.minecraft.entity.player.PlayerEntity player, ServerWorld world) {
        BlockPos center = player.getBlockPos();
        int radius = (int) Math.ceil(DETECTION_RANGE);
        double nearest = Double.MAX_VALUE;

        for (BlockPos pos : BlockPos.iterate(center.add(-radius, -radius, -radius), center.add(radius, radius, radius))) {
            var blockEntity = world.getBlockEntity(pos);
            if (!(blockEntity instanceof Inventory inventory)) {
                continue;
            }
            if (!containsReactive(inventory)) {
                continue;
            }
            double distance = Math.sqrt(pos.getSquaredDistance(player.getPos()));
            if (distance <= DETECTION_RANGE && distance < nearest) {
                nearest = distance;
            }
        }
        return nearest == Double.MAX_VALUE ? -1.0D : nearest;
    }

    private static boolean containsReactive(Inventory inventory) {
        for (int i = 0; i < inventory.size(); i++) {
            ItemStack stack = inventory.getStack(i);
            if (!stack.isEmpty() && stack.isOf(ModItems.REACTIVE)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public void createGeoRenderer(Consumer<GeoRenderProvider> consumer) {
        consumer.accept(new GeoRenderProvider() {
            private GeoArmorRenderer<?> renderer;
            
            @Override
            public <T extends LivingEntity> BipedEntityModel<?> getGeoArmorRenderer(
                    @Nullable T livingEntity, 
                    ItemStack itemStack, 
                    @Nullable EquipmentSlot equipmentSlot, 
                    @Nullable BipedEntityModel<T> original) {
                
                // Р•СЃР»Рё СЌС‚Рѕ РєР»РёРµРЅС‚ Рё Р¶РёРІРѕРµ СЃСѓС‰РµСЃС‚РІРѕ - РёРіСЂРѕРє, РёСЃРїРѕР»СЊР·СѓРµРј РґРёРЅР°РјРёС‡РµСЃРєРёР№ СЂРµРЅРґРµСЂРµСЂ
                if (livingEntity instanceof net.minecraft.client.network.AbstractClientPlayerEntity player) {
                    GeoArmorRenderer<?> dynamicRenderer = HairRenderManager.getRendererForHair(itemStack, player);
                    if (dynamicRenderer != null) {
                        return dynamicRenderer;
                    }
                }
                
                // РРЅР°С‡Рµ РёСЃРїРѕР»СЊР·СѓРµРј СЃС‚Р°РЅРґР°СЂС‚РЅС‹Р№ СЂРµРЅРґРµСЂРµСЂ
                if (this.renderer == null) {
                    this.renderer = new com.z_mods.atm.armor.render.RickHairArmorRenderer();
                }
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
