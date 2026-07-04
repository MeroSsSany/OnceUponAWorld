package dev.merosssany.onceuponaworld.hud;

import dev.merosssany.onceuponaworld.mutations.Skyborn;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.LayeredDraw;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

import static dev.merosssany.onceuponaworld.mutations.MutationStorage.isMutated;

public abstract class StatusBar {
    protected final int numberOfSprites;
    protected final int states;
    protected final int width;
    protected int total = 100;
    protected int current = 0;
    
    private boolean blinking;
    private double previousFullSlot, previousPartialSlot;
    private double blinkingTick;
    private double tickBeforeBlink;
    private double previousUnits;
    
    public StatusBar(int numberOfSprites, int states, int width) {
        this.numberOfSprites = numberOfSprites;
        this.states = states;
        this.width = width;
        previousFullSlot = numberOfSprites;
        previousPartialSlot = states;
    }
    
    public void render(GuiGraphics graphics, int x, int y, boolean right) {
        LocalPlayer player = Minecraft.getInstance().player;
        double totalUnits = ((double) current / total) * (states * numberOfSprites);
        int fullSlots = (int) Math.floor(totalUnits / states);
        int partialSlotRemainder = states - (int) Math.floor(totalUnits) % states;
        boolean renderOutline = previousFullSlot != fullSlots || previousPartialSlot != partialSlotRemainder;
        
        if (renderOutline) {
            blinking = true;
            tickBeforeBlink = player.tickCount;
        }
        
        if (blinking) {
            blinkingTick = player.tickCount - tickBeforeBlink;
        }
        
        if (blinking && blinkingTick >= 10) {
            blinking = false;
            blinkingTick = 0;
            previousUnits = totalUnits;
        }
        
        for (int i = 0; i < numberOfSprites; i++) {
            int[] uvs;
            if (i == fullSlots) {
                uvs = uv(partialSlotRemainder);
            } else if (i > fullSlots) {
                uvs = uv(states);
            } else {
                uvs = uv(0);
            }
            
            int us = uvs[0];
            int vs = uvs[1];
            
            int xs = right? x - (i * width) : x + (i * width);
            ResourceLocation sprites = sprites();
            graphics.blit(
                    sprites,
                    xs, y,
                    us, vs,
                    9, 9,
                    256, 256
            );
            
            int[] uv;
            int uo;
            int vo;
            
            if (i == fullSlots) {
                if (previousUnits < totalUnits) uv = incrementationFrame();
                else uv = reductionFrame();
            } else uv = frame();
            
            uo = uv[0];
            vo = uv[1];
            
            if (blinking && blinkingTick % 5 == 0) {
                graphics.blit(
                        sprites,
                        xs, y,
                        uo, vo,
                        9, 9,
                        256, 256
                );
                
            }
        }
        
        previousFullSlot = fullSlots;
        previousPartialSlot = partialSlotRemainder;
    }
    
    public abstract int[] frame();
    
    public abstract int[] reductionFrame();
    
    public abstract int[] incrementationFrame();
    
    public abstract int[] uv(int states);
    
    public abstract ResourceLocation sprites();
}
