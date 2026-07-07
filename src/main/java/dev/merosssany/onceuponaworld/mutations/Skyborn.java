package dev.merosssany.onceuponaworld.mutations;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.merosssany.onceuponaworld.UponAWorld;
import dev.merosssany.onceuponaworld.ability.SkybornAbilities;
import dev.merosssany.onceuponaworld.attachment.ModAttachments;
import dev.merosssany.onceuponaworld.hud.StatusBar;
import dev.merosssany.onceuponaworld.registry.ModDamageTypes;
import dev.merosssany.onceuponaworld.registry.ModKeyMappings;
import dev.merosssany.onceuponaworld.registry.ModSoundEvents;
import dev.merosssany.osmiumlib.networking.ToServerAbilityActivationPayload;
import dev.merosssany.osmiumlib.util.AbilityHelper;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.LayeredDraw;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.Unbreakable;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

import static dev.merosssany.onceuponaworld.mutations.MutationStorage.getMutationLevel;
import static dev.merosssany.onceuponaworld.mutations.MutationStorage.isMutated;

public class Skyborn extends Mutation {
    public static Supplier<AttachmentType<SkyExposure>> SKY_EXPOSURE_ATTACHMENT;
    
    public static final int MAX_EXPOSURE_TICKS = 18000; // 15 minutes
    public static final int GENERATED_EXPOSURE_TICKS_PER_TICK = 5;
    
    public static final ResourceLocation SKY_EXPOSURE_ICONS =
            ResourceLocation.fromNamespaceAndPath(UponAWorld.MODID, "textures/gui/icons/sky_exposure.png");
    public static final ResourceLocation SKY_EXPOSURE =
            ResourceLocation.fromNamespaceAndPath(UponAWorld.MODID, "sky_exposure");
    public static final ResourceLocation CLAUSTROPHOBIA =
            ResourceLocation.fromNamespaceAndPath(UponAWorld.MODID, "claustrophobia");
    public static final ResourceLocation RED_VIGNETTE =
            ResourceLocation.fromNamespaceAndPath(UponAWorld.MODID, "textures/gui/vignette/red.png");
    public static final ResourceLocation SKYBORN =
            ResourceLocation.fromNamespaceAndPath(UponAWorld.MODID, "skyborn");
    
    public Skyborn() {
        super("skyborn", "Skyborn");
    }
    
    @Override
    public void apply(Level level, Player player, int lvl) {
        player.setData(SKY_EXPOSURE_ATTACHMENT, new SkyExposure());
        AbilityHelper.apply(player, AbilityHelper.create(SKYBORN, lvl, player));
        UponAWorld.LOGGER.info("Applied at client-side: {}", player.level().isClientSide());
        
        var registry = player.level().registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
        var curseOfBinding = registry.getOrThrow(Enchantments.BINDING_CURSE);
        var curseOfVanishing = registry.getOrThrow(Enchantments.VANISHING_CURSE);
        
        ItemStack elytra = new ItemStack(Items.ELYTRA);
        elytra.enchant(curseOfBinding, 1);
        elytra.enchant(curseOfVanishing, 1);
        elytra.set(DataComponents.UNBREAKABLE, new Unbreakable(false));
        
        player.setItemSlot(EquipmentSlot.CHEST, elytra);
    }
    
    @Override
    public void clear(Player player) {
        player.removeData(SKY_EXPOSURE_ATTACHMENT);
        player.setItemSlot(EquipmentSlot.CHEST, ItemStack.EMPTY);
        AbilityHelper.removeAll(player);
    }
    
    public void boost(Player player) {
        Level level = player.level();
        ItemStack fireworkStack = new ItemStack(Items.FIREWORK_ROCKET);
        
        FireworkRocketEntity rocket = new FireworkRocketEntity(level, fireworkStack, player);
        level.addFreshEntity(rocket);
        
        player.getFoodData().addExhaustion(0.4f);
    }
    
    public static boolean allowFlight(Player player) {
        return player.getFoodData().getFoodLevel() > 6;
    }
    
    @SubscribeEvent
    public void onPlayerTickPost(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        Level level = player.level();
        
        if (player.hasData(ModAttachments.PLAYER_MUTATION)) {
            int lvl = getMutationLevel(player, name);
            
            if (lvl > 0) {
                if (player.isCreative()) return;
                
                if (player.isFallFlying()) {
                    player.getFoodData().addExhaustion(0.01f);
                }
                
                if (!allowFlight(player)) {
                    player.stopFallFlying();
                }
                
                BlockPos pos = player.blockPosition();
                SkyExposure exposure = player.getData(SKY_EXPOSURE_ATTACHMENT);
                int generated = GENERATED_EXPOSURE_TICKS_PER_TICK * lvl;
                int brightness = level.getBrightness(LightLayer.SKY, pos);
                
                if (brightness > 0) {
                    if (exposure.maxTicks > exposure.ticks) {
                        player.setData(
                                SKY_EXPOSURE_ATTACHMENT.get(),
                                new SkyExposure(exposure.ticks + (generated * brightness), exposure.maxTicks)
                        );
                    }
                } else {
                    if (exposure.ticks > 0) {
                        player.setData(
                                SKY_EXPOSURE_ATTACHMENT,
                                new SkyExposure(exposure.ticks - 1, exposure.maxTicks)
                        );
                    } else {
                        var registry = level.registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE);
                        var holder = registry.getOrThrow(ModDamageTypes.CLAUSTROPHOBIA);
                        if (player.tickCount % 40 == 0) player.hurt(new DamageSource(holder), 5);
                    }
                }
            }
        }
    }
    
    @Override
    public void registerAttachments(DeferredRegister<AttachmentType<?>> register) {
        SKY_EXPOSURE_ATTACHMENT = register.register(
                "sky_exposure",
                () -> AttachmentType.builder(SkyExposure::empty)
                        .serialize(SkyExposure.CODEC)
                        .copyOnDeath()
                        .sync(ByteBufCodecs.fromCodec(SkyExposure.CODEC))
                        .build()
        
        );
    }
    
    @Override
    public Object getClientEventListener() {
        return new ClientEventListener();
    }
    
    @EventBusSubscriber(modid = UponAWorld.MODID)
    public static class RegistrationEvent {
        @SubscribeEvent
        public static void onRegisterGuiLayers(RegisterGuiLayersEvent event) {
            event.registerAbove(
                    VanillaGuiLayers.FOOD_LEVEL,
                    SKY_EXPOSURE,
                    new HUDRenderer()
            );
            
            event.registerBelowAll(
                    CLAUSTROPHOBIA,
                    new VignetteRenderer()
            );
        }
    }
    
    public static class VignetteRenderer implements LayeredDraw.Layer {
        
        @Override
        public void render(GuiGraphics graphics, DeltaTracker tracker) {
            Minecraft mc = Minecraft.getInstance();
            LocalPlayer player = mc.player;
            if (player.isCreative()) return;
            
            if (!isMutated(player, "skyborn")) return;
            if (!player.hasData(SKY_EXPOSURE_ATTACHMENT)) return;
            
            SkyExposure exposure = player.getData(SKY_EXPOSURE_ATTACHMENT);
            double suffocationPercentage = (double) exposure.ticks / exposure.maxTicks;
            
            if (suffocationPercentage < 0.4) {
                double dangerProgress = (0.4 - suffocationPercentage) / 0.4; // 0.0 -> 1.0
                float scale = (float) (2.5 - dangerProgress);
                
                int screenWidth = graphics.guiWidth();
                int screenHeight = graphics.guiHeight();
                
                int targetWidth = (int) (screenWidth * scale);
                int targetHeight = (int) (screenHeight * scale);
                
                int xPos = (screenWidth - targetWidth) / 2;
                int yPos = (screenHeight - targetHeight) / 2;
                
                RenderSystem.enableBlend();
                RenderSystem.defaultBlendFunc();
                
                graphics.blit(
                        RED_VIGNETTE,
                        xPos, yPos,
                        0.0F, 0.0F,
                        targetWidth,
                        targetHeight,
                        targetWidth,
                        targetHeight
                );
                
                RenderSystem.disableBlend();
            }
        }
    }
    
    public static class HUDRenderer extends StatusBar implements LayeredDraw.Layer {
        private static final int[] frame = new int[]{20, 10};
        private static final int[] reductionFrame = new int[]{10,10};
        private static final int[] increaseFrame = new int[]{0, 10};
        
        public HUDRenderer() {
            super(10, 4, 8);
        }
        
        @Override
        public int[] frame() {
            return frame;
        }
        
        @Override
        public int[] reductionFrame() {
            return reductionFrame;
        }
        
        @Override
        public int[] incrementationFrame() {
            return increaseFrame;
        }
        
        @Override
        public int[] uv(int states) {
            return new int[]{states * 10, 0};
        }
        
        @Override
        public ResourceLocation sprites() {
            return SKY_EXPOSURE_ICONS;
        }
        
        @Override
        public void render(GuiGraphics graphics, DeltaTracker tracker) {
            LocalPlayer player = Minecraft.getInstance().player;
            if (player.isCreative()) return;
            
            if (isMutated(player, "skyborn")) {
                SkyExposure exposure = player.getData(SKY_EXPOSURE_ATTACHMENT);
                
                total = exposure.maxTicks;
                current = exposure.ticks;
                
                render(
                        graphics,
                        graphics.guiWidth() / 2 + 82,
                        graphics.guiHeight() - Minecraft.getInstance().gui.rightHeight,
                        true
                );
                
                Minecraft.getInstance().gui.rightHeight += 10;
            }
        }
    }
    
    public static class ClientEventListener {
        private static int ticksUntilNextBeat = 0;
        
        @SubscribeEvent
        public void onPlayerTickPost(PlayerTickEvent.Post event) {
            Player player = event.getEntity();
            
            if (player != Minecraft.getInstance().player) return;
            
            int lvl = getMutationLevel(player, "skyborn");
            if (lvl > 0 && player.hasData(SKY_EXPOSURE_ATTACHMENT)) {
                SkyExposure exposure = player.getData(SKY_EXPOSURE_ATTACHMENT);
                
                double ratio = (double) exposure.ticks / exposure.maxTicks;
                if (ratio <= 0.2) {
                    double dangerPercentage = (0.2 - ratio) / 0.2;
                    
                    if (ticksUntilNextBeat > 0) {
                        ticksUntilNextBeat--;
                    }
                    
                    if (ticksUntilNextBeat <= 0) {
                        Minecraft.getInstance().getSoundManager().play(
                                SimpleSoundInstance.forUI(ModSoundEvents.HEARTBEAT.get(), 1.0F, 1.0F)
                        );
                        
                        int minDelay = 8;
                        int maxDelay = 40;
                        ticksUntilNextBeat = maxDelay - (int)((maxDelay - minDelay) * dangerPercentage);
                    }
                } else {
                    ticksUntilNextBeat = 0;
                }
            }
        }
        
        @SubscribeEvent
        public void onClientTickPost(ClientTickEvent.Post event) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null || mc.screen != null) return;
            
            while (ModKeyMappings.MUTATION_ABILITY_KEY.consumeClick()) {
                if (!isMutated(mc.player, "skyborn")) return;
                if (!SkybornAbilities.Boost.canPlayerUse(mc.player)) return;
                
                PacketDistributor.sendToServer(
                        new ToServerAbilityActivationPayload(0)
                );
            }
        }
    }
    
    public record SkyExposure(int ticks, int maxTicks) {
        public static final Codec<SkyExposure> CODEC = RecordCodecBuilder.create(in ->
                in.group(
                        Codec.INT.fieldOf("ticks").forGetter(SkyExposure::ticks),
                        Codec.INT.fieldOf("maxTicks").forGetter(SkyExposure::maxTicks)
                ).apply(in, SkyExposure::new)
        );
        
        public SkyExposure() {
            this(MAX_EXPOSURE_TICKS, 18000);
        }
        
        public static SkyExposure empty() {
            return new SkyExposure();
        }
    }
}
