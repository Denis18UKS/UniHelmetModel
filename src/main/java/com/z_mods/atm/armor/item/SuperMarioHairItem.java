package com.dvsh_mods.uni_workwear_models.armor.item;

import com.dvsh_mods.uni_workwear_models.armor.render.HairRenderManager; // ДОБАВЬТЕ ЭТОТ ИМПОРТ
import com.dvsh_mods.uni_workwear_models.armor.render.SuperMarioHairArmorRenderer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.NbtComponent;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ArmorMaterial;
import net.minecraft.item.ItemStack;
import com.dvsh_mods.uni_workwear_models.init.ModBlocks;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.network.ServerPlayerEntity;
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
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.renderer.GeoArmorRenderer;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;

public final class SuperMarioHairItem extends ArmorItem implements GeoItem {
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    
    // NBT ключи (публичные для доступа из миксина)
    public static final String SUPER_JUMP_ACTIVE_KEY = "SuperJumpActive";
    public static final String LAST_JUMP_TIME_KEY = "LastJumpTime";
    
    private static final long COOLDOWN_TICKS = 400; // 20 секунд * 20 тиков = 400 тиков
    private static final double SUPER_JUMP_VELOCITY = 1.2; // Высота ~5 блоков
    private static final Map<UUID, Long> PENDING_JUMPS = new HashMap<>();
    private static boolean tickRegistered = false;
    
    // Для отслеживания последнего отправленного сообщения (чтобы не спамить)
    private static final int MESSAGE_COOLDOWN = 10; // Отправлять сообщение каждые 10 тиков (0.5 секунды)
    private long lastMessageTime = 0;

    public SuperMarioHairItem(RegistryEntry<ArmorMaterial> armorMaterial, Type type, Settings settings) {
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
                    this.renderer = new SuperMarioHairArmorRenderer();
                }
                return this.renderer;
            }
        });
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "controller", 5, this::animationPredicate));
    }
    
    private PlayState animationPredicate(software.bernie.geckolib.animation.AnimationState<SuperMarioHairItem> state) {
        return state.setAndContinue(RawAnimation.begin().thenLoop("animation.super_mario_hair.idle"));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }

    // Публичные методы для работы с NBT (для доступа из миксина)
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

    @Override
    public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
        tooltip.add(Text.literal("§6★ Суперсила Марио ★"));
        tooltip.add(Text.literal("§a✓ Нажмите §eG §aдля суперпрыжка (20 сек кулдаун)"));
        tooltip.add(Text.literal("§a✓ Суперпрыжок на моба §cУБИВАЕТ §aего"));
        tooltip.add(Text.literal("§a✓ Нет урона от падения"));
        tooltip.add(Text.literal("§a✓ С мобов выпадают §6монетки"));
        super.appendTooltip(stack, context, tooltip, type);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack itemStack = user.getStackInHand(hand);
        ItemStack currentHelmet = user.getEquippedStack(EquipmentSlot.HEAD);
        
        if (currentHelmet.isEmpty()) {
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
    public static void performSuperJumpFromServer(ServerPlayerEntity player) {
        if (player == null) return;
        registerTick();

        if (player.hasVehicle()) {
            player.stopRiding();
            long when = player.getWorld().getTime() + 20L;
            PENDING_JUMPS.put(player.getUuid(), when);
            return;
        }

        performSuperJumpNow(player);
    }

    private static void performSuperJumpNow(ServerPlayerEntity player) {
        ItemStack helmet = player.getEquippedStack(EquipmentSlot.HEAD);
        if (!(helmet.getItem() instanceof SuperMarioHairItem item)) return;

        if (player.hasVehicle()) {
            player.stopRiding();
        }

        NbtCompound nbt = item.getOrCreateNbt(helmet);
        long currentTime = player.getWorld().getTime();

        if (nbt.contains(LAST_JUMP_TIME_KEY)) {
            long lastJumpTime = nbt.getLong(LAST_JUMP_TIME_KEY);
            long ticksPassed = currentTime - lastJumpTime;
            if (ticksPassed < COOLDOWN_TICKS) {
                double secondsLeft = (COOLDOWN_TICKS - ticksPassed) / 20.0;
                player.sendMessage(Text.literal("Cooldown active: " + String.format("%.1f", secondsLeft) + "s"), true);
                return;
            }
        }

        player.fallDistance = 0;
        nbt.putLong(LAST_JUMP_TIME_KEY, currentTime);
        nbt.putBoolean(SUPER_JUMP_ACTIVE_KEY, true);
        item.setNbt(helmet, nbt);

        Vec3d motion = player.getVelocity();
        player.setVelocity(motion.x, SUPER_JUMP_VELOCITY, motion.z);
        player.velocityModified = true;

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

        player.sendMessage(Text.literal("SUPER JUMP!"), true);
    }

    private static void registerTick() {
        if (tickRegistered) {
            return;
        }
        tickRegistered = true;
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (PENDING_JUMPS.isEmpty()) {
                return;
            }
            long now = server.getOverworld().getTime();
            Iterator<Map.Entry<UUID, Long>> iterator = PENDING_JUMPS.entrySet().iterator();
            while (iterator.hasNext()) {
                Map.Entry<UUID, Long> entry = iterator.next();
                if (now < entry.getValue()) {
                    continue;
                }
                ServerPlayerEntity player = server.getPlayerManager().getPlayer(entry.getKey());
                if (player != null) {
                    performSuperJumpNow(player);
                }
                iterator.remove();
            }
        });
    }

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
        int coinCount = 3 + world.random.nextInt(5);
        
        for (int i = 0; i < coinCount; i++) {
            ItemStack coinStack = new ItemStack(ModBlocks.MARIO_COIN);
            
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
            // Collectibles are credited by server logic, not placed into inventory.
            coinEntity.setPickupDelay(32767);
            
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
        
        // ВСЕГДА показываем таймер, если есть кулдаун (независимо от того, в руке предмет или нет)
        if (nbt.contains(LAST_JUMP_TIME_KEY)) {
            long lastJumpTime = nbt.getLong(LAST_JUMP_TIME_KEY);
            long currentTime = world.getTime();
            long ticksPassed = currentTime - lastJumpTime;
            
            if (ticksPassed < COOLDOWN_TICKS) {
                long ticksLeft = COOLDOWN_TICKS - ticksPassed;
                double secondsLeft = ticksLeft / 20.0;
                int percentage = (int)((ticksPassed * 100) / COOLDOWN_TICKS);
                
                // Создаем красивый прогресс-бар
                StringBuilder bar = new StringBuilder("§7[");
                int filledBars = percentage / 10;
                for (int i = 0; i < 10; i++) {
                    if (i < filledBars) {
                        bar.append("§a█");
                    } else {
                        bar.append("§7░");
                    }
                }
                bar.append("§7]");
                
                // Форматируем время
                int minutes = (int)(secondsLeft / 60);
                double seconds = secondsLeft % 60;
                String timeFormatted;
                if (minutes > 0) {
                    timeFormatted = String.format("%d мин %02.0f сек", minutes, seconds);
                } else {
                    timeFormatted = String.format("%.1f сек", seconds);
                }
                
                // Отправляем сообщение в action bar (над хотбаром) - обновляется каждый тик
                player.sendMessage(Text.literal("§6Суперпрыжок: " + bar.toString() + " §e" + timeFormatted + " §7до окончания перезарядки"), true);
            }
        }
    }
}
