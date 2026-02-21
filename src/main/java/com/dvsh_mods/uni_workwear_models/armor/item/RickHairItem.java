package com.dvsh_mods.uni_workwear_models.armor.item;

import com.dvsh_mods.uni_workwear_models.armor.render.HairRenderManager;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ArmorMaterial;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.entry.RegistryEntry;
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

    public RickHairItem(RegistryEntry<ArmorMaterial> armorMaterial, Type type, Settings settings) {
        super(armorMaterial, type, settings);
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
                
                // Если это клиент и живое существо - игрок, используем динамический рендерер
                if (livingEntity instanceof net.minecraft.client.network.AbstractClientPlayerEntity player) {
                    GeoArmorRenderer<?> dynamicRenderer = HairRenderManager.getRendererForHair(itemStack, player);
                    if (dynamicRenderer != null) {
                        return dynamicRenderer;
                    }
                }
                
                // Иначе используем стандартный рендерер
                if (this.renderer == null) {
                    this.renderer = new com.dvsh_mods.uni_workwear_models.armor.render.RickHairArmorRenderer();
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