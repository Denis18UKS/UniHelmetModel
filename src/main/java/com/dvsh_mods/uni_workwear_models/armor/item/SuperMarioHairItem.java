package com.dvsh_mods.uni_workwear_models.armor.item;

import com.dvsh_mods.uni_workwear_models.armor.render.SuperMarioHairArmorRenderer;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.NbtComponent;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ArmorMaterial;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.Vec3d;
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

import java.util.List;
import java.util.function.Consumer;

public final class SuperMarioHairItem extends ArmorItem implements GeoItem {
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    
    // NBT ключи
    private static final String SUPER_JUMP_ACTIVE_KEY = "SuperJumpActive";
    private static final String LAST_JUMP_TIME_KEY = "LastJumpTime";
    private static final long COOLDOWN_TICKS = 400; // 20 секунд * 20 тиков = 400 тиков
    private static final double SUPER_JUMP_VELOCITY = 1.2; // Высота ~5 блоков

    public SuperMarioHairItem(RegistryEntry<ArmorMaterial> armorMaterial, Type type, Settings settings) {
        super(armorMaterial, type, settings);
    }

    @Override
    public void createGeoRenderer(Consumer<GeoRenderProvider> consumer) {
        consumer.accept(new GeoRenderProvider() {
            private GeoArmorRenderer<?> renderer;
            
            @Override
            public <T extends LivingEntity> BipedEntityModel<?> getGeoArmorRenderer(@Nullable T livingEntity, ItemStack itemStack, @Nullable EquipmentSlot equipmentSlot, @Nullable BipedEntityModel<T> original) {
                if (this.renderer == null)
                    this.renderer = new SuperMarioHairArmorRenderer();
                return this.renderer;
            }
        });
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "controller", 0, state -> PlayState.CONTINUE));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }

    // Работа с NBT
    private NbtCompound getOrCreateNbt(ItemStack stack) {
        NbtComponent component = stack.get(DataComponentTypes.CUSTOM_DATA);
        if (component == null) {
            component = NbtComponent.of(new NbtCompound());
            stack.set(DataComponentTypes.CUSTOM_DATA, component);
        }
        return component.copyNbt();
    }

    private void setNbt(ItemStack stack, NbtCompound nbt) {
        stack.set(DataComponentTypes.CUSTOM_DATA, NbtComponent.of(nbt));
    }

    @Nullable
    private NbtCompound getNbt(ItemStack stack) {
        NbtComponent component = stack.get(DataComponentTypes.CUSTOM_DATA);
        return component != null ? component.copyNbt() : null;
    }

    @Override
    public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
        tooltip.add(Text.literal("§6★ Суперсила Марио ★"));
        tooltip.add(Text.literal("§a✓ Нажмите §eG §aдля суперпрыжка (20 сек кулдаун)"));
        tooltip.add(Text.literal("§a✓ Суперпрыжок на моба §cУБИВАЕТ §aего"));
        tooltip.add(Text.literal("§a✓ Обычный прыжок не убивает"));
        tooltip.add(Text.literal("§a✓ Нет урона от падения"));
        tooltip.add(Text.literal("§a✓ С мобов выпадают §6монетки"));
        super.appendTooltip(stack, context, tooltip, type);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack itemStack = user.getStackInHand(hand);
        
        // Только надевание предмета
        ItemStack currentHelmet = user.getEquippedStack(EquipmentSlot.HEAD);
        
        if (currentHelmet.isEmpty()) {
            // Если слот головы пуст, надеваем предмет
            user.equipStack(EquipmentSlot.HEAD, itemStack.copy());
            itemStack.setCount(0);
            
            world.playSound(null, user.getX(), user.getY(), user.getZ(),
                    SoundEvents.ITEM_ARMOR_EQUIP_LEATHER, SoundCategory.PLAYERS, 1.0F, 1.0F);
            
            if (!world.isClient) {
                user.sendMessage(Text.literal("§a✓ Причёска Супер Марио надета! Нажмите §eG §aдля суперпрыжка"), true);
            }
            
            return TypedActionResult.success(itemStack, world.isClient());
        }
        
        return TypedActionResult.pass(itemStack);
    }

    // Метод для вызова с сервера по нажатию клавиши G
    public static void performSuperJumpFromServer(PlayerEntity player) {
        if (player == null) return;
        
        ItemStack helmet = player.getEquippedStack(EquipmentSlot.HEAD);
        if (!(helmet.getItem() instanceof SuperMarioHairItem)) return;
        
        SuperMarioHairItem item = (SuperMarioHairItem) helmet.getItem();
        NbtCompound nbt = item.getOrCreateNbt(helmet);
        
        long currentTime = player.getWorld().getTime();
        
        // Проверяем кулдаун
        if (nbt.contains(LAST_JUMP_TIME_KEY)) {
            long lastJumpTime = nbt.getLong(LAST_JUMP_TIME_KEY);
            long ticksPassed = currentTime - lastJumpTime;
            
            if (ticksPassed < COOLDOWN_TICKS) {
                double secondsLeft = (COOLDOWN_TICKS - ticksPassed) / 20.0;
                player.sendMessage(Text.literal("§c❄ Суперпрыжок перезаряжается! Осталось: §e" + String.format("%.1f", secondsLeft) + " §cсек"), true);
                return;
            }
        }
        
        // Сохраняем время прыжка и активируем суперпрыжок
        nbt.putLong(LAST_JUMP_TIME_KEY, currentTime);
        nbt.putBoolean(SUPER_JUMP_ACTIVE_KEY, true);
        item.setNbt(helmet, nbt);
        
        // Применяем вертикальную скорость
        Vec3d motion = player.getVelocity();
        player.setVelocity(motion.x, SUPER_JUMP_VELOCITY, motion.z);
        player.velocityModified = true;
        
        // Визуальные эффекты
        World world = player.getWorld();
        world.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.ENTITY_ENDER_DRAGON_FLAP, SoundCategory.PLAYERS, 1.0F, 1.2F);
        
        if (world instanceof ServerWorld serverWorld) {
            serverWorld.spawnParticles(
                ParticleTypes.CLOUD,
                player.getX(), player.getY(), player.getZ(),
                30, 0.5, 0.1, 0.5, 0.1
            );
        }
        
        player.sendMessage(Text.literal("§a✨ СУПЕРПРЫЖОК! ✨"), true);
    }

    // Выпадение монеток при смерти моба
    public static void onMobDeath(LivingEntity entity, DamageSource source) {
        if (entity == null || entity.getWorld().isClient) return;
        
        if (source.getAttacker() instanceof PlayerEntity player) {
            ItemStack helmet = player.getEquippedStack(EquipmentSlot.HEAD);
            
            if (helmet.getItem() instanceof SuperMarioHairItem) {
                spawnCoins(entity);
            }
        }
    }

    private static void spawnCoins(LivingEntity entity) {
        World world = entity.getWorld();
        int coinCount = 3 + world.random.nextInt(5); // 3-7 монеток
        
        for (int i = 0; i < coinCount; i++) {
            ItemStack coinStack = new ItemStack(Items.GOLD_NUGGET);
            
            net.minecraft.entity.ItemEntity coinEntity = new net.minecraft.entity.ItemEntity(
                world,
                entity.getX() + (world.random.nextDouble() - 0.5) * 1.5,
                entity.getY() + 0.5 + (world.random.nextDouble() * 0.5),
                entity.getZ() + (world.random.nextDouble() - 0.5) * 1.5,
                coinStack
            );
            
            coinEntity.setVelocity(
                (world.random.nextDouble() - 0.5) * 0.3,
                0.3 + world.random.nextDouble() * 0.2,
                (world.random.nextDouble() - 0.5) * 0.3
            );
            coinEntity.setPickupDelay(10);
            
            world.spawnEntity(coinEntity);
        }
        
        world.playSound(null, entity.getX(), entity.getY(), entity.getZ(),
                SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, SoundCategory.PLAYERS, 0.5F, 2.0F);
    }

    @Override
    public void inventoryTick(ItemStack stack, World world, Entity entity, int slot, boolean selected) {
        super.inventoryTick(stack, world, entity, slot, selected);
        
        if (world.isClient) return;
        if (!(entity instanceof PlayerEntity player)) return;
        if (slot != EquipmentSlot.HEAD.getEntitySlotId()) return;
        
        NbtCompound nbt = getOrCreateNbt(stack);
        
        // Защита от урона при падении и проверка на мобов (через миксин теперь не обязательно, но оставим для надежности)
        if (nbt.contains(SUPER_JUMP_ACTIVE_KEY) && nbt.getBoolean(SUPER_JUMP_ACTIVE_KEY)) {
            // Защищаем от урона при падении
            player.fallDistance = 0;
            
            // Если игрок приземлился, снимаем флаг (убийство мобов обрабатывается в миксине)
            if (player.isOnGround()) {
                nbt.remove(SUPER_JUMP_ACTIVE_KEY);
                setNbt(stack, nbt);
            }
        }
        
        // Показываем кулдаун если предмет в руке
        if (selected || player.getMainHandStack() == stack || player.getOffHandStack() == stack) {
            if (nbt.contains(LAST_JUMP_TIME_KEY)) {
                long lastJumpTime = nbt.getLong(LAST_JUMP_TIME_KEY);
                long ticksPassed = world.getTime() - lastJumpTime;
                
                if (ticksPassed < COOLDOWN_TICKS) {
                    long ticksLeft = COOLDOWN_TICKS - ticksPassed;
                    double secondsLeft = ticksLeft / 20.0;
                    int percentage = (int)((ticksPassed * 100) / COOLDOWN_TICKS);
                    
                    // Создаем прогресс-бар
                    StringBuilder bar = new StringBuilder();
                    for (int i = 0; i < 10; i++) {
                        if (i < percentage / 10) {
                            bar.append("█");
                        } else {
                            bar.append("░");
                        }
                    }
                    
                    player.sendMessage(Text.literal("§6Суперпрыжок: §a" + bar.toString() + " §e" + String.format("%.1f", secondsLeft) + " сек"), true);
                }
            }
        }
    }
}