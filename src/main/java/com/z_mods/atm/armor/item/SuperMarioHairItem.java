package com.z_mods.atm.armor.item;

import com.z_mods.atm.armor.render.HairRenderManager; // Р”РћР‘РђР’Р¬РўР• Р­РўРћРў РРњРџРћР Рў
import com.z_mods.atm.armor.render.SuperMarioHairArmorRenderer;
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
import com.z_mods.atm.init.ModBlocks;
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
    
    // NBT РєР»СЋС‡Рё (РїСѓР±Р»РёС‡РЅС‹Рµ РґР»СЏ РґРѕСЃС‚СѓРїР° РёР· РјРёРєСЃРёРЅР°)
    public static final String SUPER_JUMP_ACTIVE_KEY = "SuperJumpActive";
    public static final String LAST_JUMP_TIME_KEY = "LastJumpTime";
    
    private static final long COOLDOWN_TICKS = 400; // 20 СЃРµРєСѓРЅРґ * 20 С‚РёРєРѕРІ = 400 С‚РёРєРѕРІ
    private static final double SUPER_JUMP_VELOCITY = 1.2; // Р’С‹СЃРѕС‚Р° ~5 Р±Р»РѕРєРѕРІ
    private static final Map<UUID, Long> PENDING_JUMPS = new HashMap<>();
    private static boolean tickRegistered = false;
    
    // Р”Р»СЏ РѕС‚СЃР»РµР¶РёРІР°РЅРёСЏ РїРѕСЃР»РµРґРЅРµРіРѕ РѕС‚РїСЂР°РІР»РµРЅРЅРѕРіРѕ СЃРѕРѕР±С‰РµРЅРёСЏ (С‡С‚РѕР±С‹ РЅРµ СЃРїР°РјРёС‚СЊ)
    private static final int MESSAGE_COOLDOWN = 10; // РћС‚РїСЂР°РІР»СЏС‚СЊ СЃРѕРѕР±С‰РµРЅРёРµ РєР°Р¶РґС‹Рµ 10 С‚РёРєРѕРІ (0.5 СЃРµРєСѓРЅРґС‹)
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
                
                // Р•СЃР»Рё СЌС‚Рѕ РєР»РёРµРЅС‚ Рё Р¶РёРІРѕРµ СЃСѓС‰РµСЃС‚РІРѕ - РёРіСЂРѕРє, РёСЃРїРѕР»СЊР·СѓРµРј РґРёРЅР°РјРёС‡РµСЃРєРёР№ СЂРµРЅРґРµСЂРµСЂ
                if (livingEntity instanceof net.minecraft.client.network.AbstractClientPlayerEntity player) {
                    GeoArmorRenderer<?> dynamicRenderer = HairRenderManager.getRendererForHair(itemStack, player);
                    if (dynamicRenderer != null) {
                        return dynamicRenderer;
                    }
                }
                
                // РРЅР°С‡Рµ РёСЃРїРѕР»СЊР·СѓРµРј СЃС‚Р°РЅРґР°СЂС‚РЅС‹Р№ СЂРµРЅРґРµСЂРµСЂ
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

    // РџСѓР±Р»РёС‡РЅС‹Рµ РјРµС‚РѕРґС‹ РґР»СЏ СЂР°Р±РѕС‚С‹ СЃ NBT (РґР»СЏ РґРѕСЃС‚СѓРїР° РёР· РјРёРєСЃРёРЅР°)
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
        tooltip.add(Text.literal("В§6в… РЎСѓРїРµСЂСЃРёР»Р° РњР°СЂРёРѕ в…"));
        tooltip.add(Text.literal("В§aвњ“ РќР°Р¶РјРёС‚Рµ В§eG В§aРґР»СЏ СЃСѓРїРµСЂРїСЂС‹Р¶РєР° (20 СЃРµРє РєСѓР»РґР°СѓРЅ)"));
        tooltip.add(Text.literal("В§aвњ“ РЎСѓРїРµСЂРїСЂС‹Р¶РѕРє РЅР° РјРѕР±Р° В§cРЈР‘РР’РђР•Рў В§aРµРіРѕ"));
        tooltip.add(Text.literal("В§aвњ“ РќРµС‚ СѓСЂРѕРЅР° РѕС‚ РїР°РґРµРЅРёСЏ"));
        tooltip.add(Text.literal("В§aвњ“ РЎ РјРѕР±РѕРІ РІС‹РїР°РґР°СЋС‚ В§6РјРѕРЅРµС‚РєРё"));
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
                user.sendMessage(Text.literal("В§aвњ“ РџСЂРёС‡С‘СЃРєР° РЎСѓРїРµСЂ РњР°СЂРёРѕ РЅР°РґРµС‚Р°! РќР°Р¶РјРёС‚Рµ В§eG В§aРґР»СЏ СЃСѓРїРµСЂРїСЂС‹Р¶РєР°"), true);
            }
            
            return TypedActionResult.success(itemStack, world.isClient());
        }
        
        return TypedActionResult.pass(itemStack);
    }

    // РњРµС‚РѕРґ РґР»СЏ РІС‹Р·РѕРІР° СЃ СЃРµСЂРІРµСЂР° РїРѕ РЅР°Р¶Р°С‚РёСЋ РєР»Р°РІРёС€Рё G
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
        
        // Р’РЎР•Р“Р”Рђ РїРѕРєР°Р·С‹РІР°РµРј С‚Р°Р№РјРµСЂ, РµСЃР»Рё РµСЃС‚СЊ РєСѓР»РґР°СѓРЅ (РЅРµР·Р°РІРёСЃРёРјРѕ РѕС‚ С‚РѕРіРѕ, РІ СЂСѓРєРµ РїСЂРµРґРјРµС‚ РёР»Рё РЅРµС‚)
        if (nbt.contains(LAST_JUMP_TIME_KEY)) {
            long lastJumpTime = nbt.getLong(LAST_JUMP_TIME_KEY);
            long currentTime = world.getTime();
            long ticksPassed = currentTime - lastJumpTime;
            
            if (ticksPassed < COOLDOWN_TICKS) {
                long ticksLeft = COOLDOWN_TICKS - ticksPassed;
                double secondsLeft = ticksLeft / 20.0;
                int percentage = (int)((ticksPassed * 100) / COOLDOWN_TICKS);
                
                // РЎРѕР·РґР°РµРј РєСЂР°СЃРёРІС‹Р№ РїСЂРѕРіСЂРµСЃСЃ-Р±Р°СЂ
                StringBuilder bar = new StringBuilder("В§7[");
                int filledBars = percentage / 10;
                for (int i = 0; i < 10; i++) {
                    if (i < filledBars) {
                        bar.append("В§aв–€");
                    } else {
                        bar.append("В§7в–‘");
                    }
                }
                bar.append("В§7]");
                
                // Р¤РѕСЂРјР°С‚РёСЂСѓРµРј РІСЂРµРјСЏ
                int minutes = (int)(secondsLeft / 60);
                double seconds = secondsLeft % 60;
                String timeFormatted;
                if (minutes > 0) {
                    timeFormatted = String.format("%d РјРёРЅ %02.0f СЃРµРє", minutes, seconds);
                } else {
                    timeFormatted = String.format("%.1f СЃРµРє", seconds);
                }
                
                // РћС‚РїСЂР°РІР»СЏРµРј СЃРѕРѕР±С‰РµРЅРёРµ РІ action bar (РЅР°Рґ С…РѕС‚Р±Р°СЂРѕРј) - РѕР±РЅРѕРІР»СЏРµС‚СЃСЏ РєР°Р¶РґС‹Р№ С‚РёРє
                player.sendMessage(Text.literal("В§6РЎСѓРїРµСЂРїСЂС‹Р¶РѕРє: " + bar.toString() + " В§e" + timeFormatted + " В§7РґРѕ РѕРєРѕРЅС‡Р°РЅРёСЏ РїРµСЂРµР·Р°СЂСЏРґРєРё"), true);
            }
        }
    }
}
