package net.mcreator.beegenerator.client.gui;

import net.minecraft.world.level.Level;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.chat.Component;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.GuiGraphics;

import net.mcreator.beegenerator.world.inventory.PowerbeemenuMenu;
import net.mcreator.beegenerator.procedures.GetnumberbeesProcedure;
import net.mcreator.beegenerator.procedures.GetnGenerationTextProcedure;
import net.mcreator.beegenerator.init.BeegeneratorModScreens;

import com.mojang.blaze3d.systems.RenderSystem;

public class PowerbeemenuScreen extends AbstractContainerScreen<PowerbeemenuMenu> implements BeegeneratorModScreens.ScreenAccessor {
    private final Level world;
    private final int x, y, z;
    private final Player entity;
    private boolean menuStateUpdateActive = false;
    private static final ResourceLocation BACKGROUND = ResourceLocation.parse("beegenerator:textures/screens/powerbeemenu.png");
    private static final ResourceLocation IMAGE_0 = ResourceLocation.parse("beegenerator:textures/screens/empty_bar.png");
    private static final ResourceLocation GLOW_BAR = ResourceLocation.parse("beegenerator:textures/screens/glow_bar.png");
    
    private static final ResourceLocation GHOST_POLLEN = ResourceLocation.parse("beegenerator:textures/screens/ghost_pollen.png");
    private static final ResourceLocation GHOST_NECTAR = ResourceLocation.parse("beegenerator:textures/screens/ghost_nectar.png");

    public PowerbeemenuScreen(PowerbeemenuMenu container, Inventory inventory, Component text) {
        super(container, inventory, text);
        this.world = container.world;
        this.x = container.x;
        this.y = container.y;
        this.z = container.z;
        this.entity = container.entity;
        this.imageWidth = 176;
        this.imageHeight = 166;
    }

    @Override
    public void updateMenuState(int elementType, String name, Object elementState) {
        menuStateUpdateActive = true;
        menuStateUpdateActive = false;
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTicks) {
        super.render(guiGraphics, mouseX, mouseY, partialTicks);
        this.renderTooltip(guiGraphics, mouseX, mouseY);
    }

    @Override
    protected void renderBg(GuiGraphics guiGraphics, float partialTicks, int mouseX, int mouseY) {
        RenderSystem.setShaderColor(1, 1, 1, 1);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        
        guiGraphics.blit(BACKGROUND, this.leftPos, this.topPos, 0, 0, this.imageWidth, this.imageHeight, this.imageWidth, this.imageHeight);
        guiGraphics.blit(IMAGE_0, this.leftPos + 141, this.topPos + 16, 0, 0, 20, 60, 20, 60);
        
        if (this.menu.getSlot(0).getItem().isEmpty()) {
            guiGraphics.blit(GHOST_POLLEN, this.leftPos + 16, this.topPos + 53, 0, 0, 16, 16, 16, 16);
        }
        if (this.menu.getSlot(1).getItem().isEmpty()) {
            guiGraphics.blit(GHOST_NECTAR, this.leftPos + 43, this.topPos + 53, 0, 0, 16, 16, 16, 16);
        }
        
        net.minecraft.core.BlockPos pos = new net.minecraft.core.BlockPos(this.x, this.y, this.z);
        var handler = this.world.getCapability(net.neoforged.neoforge.capabilities.Capabilities.EnergyStorage.BLOCK, pos, null);
        
        if (handler != null) {
            double currentEnergy = handler.getEnergyStored();
            double maxEnergy = 50000; 
            
            net.minecraft.world.item.ItemStack capSlot = this.menu.getSlot(1).getItem();
            if (net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(capSlot.getItem()).toString().equals("beegenerator:nectar_capacitor")) {
                // ADDITIVE MATH UPDATED FOR THE VISUAL BAR
                maxEnergy = 50000 + (50000 * capSlot.getCount());
            }
            
            if (maxEnergy > 0) {
                int guiX = 141; 
                int guiY = 16;  
                int maxBarHeight = 60;
                int barWidth = 20;
                
                int startX = this.leftPos + guiX;
                int bottomY = this.topPos + guiY + maxBarHeight;
                int fillHeight = (int) ((currentEnergy / maxEnergy) * maxBarHeight);
                
                guiGraphics.blit(GLOW_BAR, startX, bottomY - fillHeight, 0, maxBarHeight - fillHeight, barWidth, fillHeight, barWidth, maxBarHeight);
            }
        }
        RenderSystem.disableBlend();
    }

    @Override
    public boolean keyPressed(int key, int b, int c) {
        if (key == 256) {
            this.minecraft.player.closeContainer();
            return true;
        }
        return super.keyPressed(key, b, c);
    }

    @Override
    protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        guiGraphics.drawString(this.font, GetnumberbeesProcedure.execute(world, x, y, z), 15, 7, -12829636, false);
        
        net.minecraft.core.BlockPos pos = new net.minecraft.core.BlockPos(this.x, this.y, this.z);
        var handler = this.world.getCapability(net.neoforged.neoforge.capabilities.Capabilities.EnergyStorage.BLOCK, pos, null);
        if (handler != null) {
            int current = handler.getEnergyStored();
            int max = 50000; 
            
            net.minecraft.world.item.ItemStack capSlot = this.menu.getSlot(1).getItem();
            if (net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(capSlot.getItem()).toString().equals("beegenerator:nectar_capacitor")) {
                // ADDITIVE MATH UPDATED FOR THE TEXT READOUT
                max = 50000 + (50000 * capSlot.getCount());
            }
            
            String storedText = "Stored: " + current + " / " + max + " FE";
            guiGraphics.drawString(this.font, storedText, 15, 20, -12829636, false); 
        }

        guiGraphics.drawString(this.font, GetnGenerationTextProcedure.execute(world, x, y, z), 15, 34, -12829636, false);
    }

    @Override
    public void init() {
        super.init();
    }
}