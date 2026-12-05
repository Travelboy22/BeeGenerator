package net.mcreator.beegenerator.client.gui;

import net.minecraft.world.level.Level;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.util.Mth;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.chat.Component;
import net.minecraft.core.BlockPos;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.GuiGraphics;

import net.mcreator.beegenerator.world.inventory.PowerbeemenuMenu;
import net.mcreator.beegenerator.init.BeegeneratorModTags;
import net.mcreator.beegenerator.init.BeegeneratorModScreens;
import net.mcreator.beegenerator.configuration.BeegenClientConfiguration;
import net.mcreator.beegenerator.block.entity.BeepowerBlockEntity;

import javax.annotation.Nullable;

import java.util.Locale;
import java.util.List;
import java.util.ArrayList;

import com.mojang.blaze3d.systems.RenderSystem;

/**
 * The Bee Generator menu: a honeycomb panel with live stats (bees, generation, stored energy), a honey tank that
 * fills smoothly and bubbles while the generator works, and a strip where a few bees fly about, one per connected
 * bee (up to six), faster when more power is being made.
 *
 * All numbers are read from the synced block entity. Positions in the layout constants are relative to the panel's
 * top-left corner; the background is textures/screens/powerbeemenu.png (176x166). The animations can be turned off
 * in the client config (menu_animations, menu_bees_shown).
 */
public class PowerbeemenuScreen extends AbstractContainerScreen<PowerbeemenuMenu> implements BeegeneratorModScreens.ScreenAccessor {
	private final Level world;
	private final int x, y, z;
	private final Player entity;
	private static final ResourceLocation BACKGROUND = ResourceLocation.parse("beegenerator:textures/screens/powerbeemenu.png");
	private static final ResourceLocation HONEY = ResourceLocation.parse("beegenerator:textures/screens/honey_fill.png");
	private static final ResourceLocation BUBBLE = ResourceLocation.parse("beegenerator:textures/screens/honey_bubble.png");
	private static final ResourceLocation BEE = ResourceLocation.parse("beegenerator:textures/screens/bee_sprite.png");
	private static final ResourceLocation ICON_BEE = ResourceLocation.parse("beegenerator:textures/screens/icon_bee.png");
	private static final ResourceLocation ICON_BOLT = ResourceLocation.parse("beegenerator:textures/screens/icon_bolt.png");
	private static final ResourceLocation ICON_JAR = ResourceLocation.parse("beegenerator:textures/screens/icon_jar.png");
	private static final ResourceLocation GHOST_POLLEN = ResourceLocation.parse("beegenerator:textures/screens/ghost_pollen.png");
	private static final ResourceLocation GHOST_NECTAR = ResourceLocation.parse("beegenerator:textures/screens/ghost_nectar.png");

	// layout (relative to the panel)
	private static final int TANK_X = 147, TANK_Y = 16, TANK_W = 19, TANK_H = 60;
	private static final int STRIP_X0 = 64, STRIP_Y0 = 53, STRIP_X1 = 138, STRIP_Y1 = 68;
	private static final int TITLE = 0xFF4A2D0E, LABEL = 0xFFFFF1C2, VALUE = 0xFFFFD34D, MUTED = 0xFFC9A46A;

	private float shownFraction = -1;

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
	}

	// ---- data ----

	private BlockPos pos() {
		return new BlockPos(this.x, this.y, this.z);
	}

	private boolean hasFence() {
		return world.getBlockState(pos().above()).is(BeegeneratorModTags.BEE_POSTS);
	}

	@Nullable
	private BeepowerBlockEntity generator() {
		return world.getBlockEntity(pos()) instanceof BeepowerBlockEntity be ? be : null;
	}

	// The numbers below come from the block entity, which the server syncs after each update. Reading them (rather
	// than counting bees on the client) keeps the menu right when the server's config, tags or scripts differ.

	private int bees() {
		BeepowerBlockEntity be = generator();
		return be == null ? 0 : be.getBees();
	}

	private double generation() {
		BeepowerBlockEntity be = generator();
		return be == null ? 0 : be.getGeneration();
	}

	private int stored() {
		BeepowerBlockEntity be = generator();
		return be == null ? 0 : be.getEnergyStorage().getEnergyStored();
	}

	private int capacity() {
		BeepowerBlockEntity be = generator();
		return be == null ? 1 : be.getEnergyStorage().getMaxEnergyStored();
	}

	private static String grouped(long n) {
		return String.format(Locale.ROOT, "%,d", n);
	}

	private static String compact(long n) {
		if (n >= 1_000_000)
			return trim(n / 1_000_000.0) + "M";
		if (n >= 10_000)
			return trim(n / 1_000.0) + "k";
		return grouped(n);
	}

	private static String trim(double v) {
		return v == Math.floor(v) || v >= 100 ? String.valueOf((long) Math.floor(v)) : String.format(Locale.ROOT, "%.1f", v);
	}

	private static String rate(double fe) {
		return fe == Math.floor(fe) ? String.valueOf((long) fe) : String.format(Locale.ROOT, "%.1f", fe);
	}

	// ---- drawing ----

	@Override
	public void render(GuiGraphics g, int mouseX, int mouseY, float partialTicks) {
		super.render(g, mouseX, mouseY, partialTicks);
		renderTankTooltip(g, mouseX, mouseY);
		renderGhostTooltips(g, mouseX, mouseY);
		this.renderTooltip(g, mouseX, mouseY);
	}

	@Override
	protected void renderBg(GuiGraphics g, float partialTicks, int mouseX, int mouseY) {
		RenderSystem.setShaderColor(1, 1, 1, 1);
		RenderSystem.enableBlend();
		RenderSystem.defaultBlendFunc();
		g.blit(BACKGROUND, leftPos, topPos, 0, 0, imageWidth, imageHeight, imageWidth, imageHeight);

		if (this.menu.getSlot(0).getItem().isEmpty())
			g.blit(GHOST_POLLEN, leftPos + 16, topPos + 53, 0, 0, 16, 16, 16, 16);
		if (this.menu.getSlot(1).getItem().isEmpty())
			g.blit(GHOST_NECTAR, leftPos + 43, topPos + 53, 0, 0, 16, 16, 16, 16);

		float time = (world.getGameTime() % 24000L) + partialTicks;
		double gen = generation();
		drawTank(g, time, gen > 0);
		drawBees(g, time, bees(), gen);
		RenderSystem.disableBlend();
	}

	private void drawTank(GuiGraphics g, float time, boolean working) {
		float target = Mth.clamp(stored() / (float) Math.max(1, capacity()), 0, 1);
		if (shownFraction < 0)
			shownFraction = target;
		if (BeegenClientConfiguration.MENU_ANIMATIONS.get())
			shownFraction += (target - shownFraction) * 0.15F; // eases toward the real value instead of jumping
		else
			shownFraction = target;
		int fill = Math.round(shownFraction * TANK_H);
		if (fill == 0 && stored() > 0)
			fill = 1;
		int left = leftPos + TANK_X, bottom = topPos + TANK_Y + TANK_H;
		if (fill > 0) {
			// a gentle wave on the honey surface
			int wave = fill >= TANK_H || !BeegenClientConfiguration.MENU_ANIMATIONS.get() ? 0 : Math.round((float) Math.sin(time * 0.15F) * 0.8F);
			int top = Math.max(topPos + TANK_Y, bottom - fill - wave);
			int h = bottom - top;
			g.blit(HONEY, left, top, 0, TANK_H - h, TANK_W, h, 21, 60);
			if (working && h > 6 && BeegenClientConfiguration.MENU_ANIMATIONS.get()) {
				for (int i = 0; i < 4; i++) {
					float speed = 0.35F + i * 0.12F;
					int by = bottom - 3 - (int) ((time * speed + i * 17) % (h - 4));
					int bx = left + 3 + (i * 5) % (TANK_W - 5);
					g.blit(BUBBLE, bx, by, 0, 0, 3, 3, 3, 3);
				}
			}
		}
		// glass shine down the tank, then tick marks every quarter
		g.fill(left + TANK_W - 4, topPos + TANK_Y + 2, left + TANK_W - 3, bottom - 2, 0x30FFF1C2);
		g.fill(left + TANK_W - 6, topPos + TANK_Y + 4, left + TANK_W - 5, topPos + TANK_Y + 16, 0x20FFF1C2);
		for (int q = 1; q < 4; q++)
			g.fill(left, topPos + TANK_Y + q * TANK_H / 4, left + 3, topPos + TANK_Y + q * TANK_H / 4 + 1, 0x80FFF1C2);
	}

	private void drawBees(GuiGraphics g, float time, int beeCount, double gen) {
		int shown = Math.min(beeCount, BeegenClientConfiguration.MENU_BEES_SHOWN.get());
		if (shown == 0)
			return;
		if (!BeegenClientConfiguration.MENU_ANIMATIONS.get())
			time = 0; // still picture: bees spread along the strip
		float speed = 0.05F + (float) Math.min(gen, 40) * 0.004F;
		// bees are drawn at twice their pixel size; positions are in strip pixels
		int w = STRIP_X1 - STRIP_X0 + 1 - 14, h = STRIP_Y1 - STRIP_Y0 + 1 - 12;
		g.enableScissor(leftPos + STRIP_X0, topPos + STRIP_Y0, leftPos + STRIP_X1 + 1, topPos + STRIP_Y1 + 1);
		for (int i = 0; i < shown; i++) {
			float t = time * speed + i * (float) (Math.PI * 2 / shown);
			int bx = leftPos + STRIP_X0 + (int) ((Math.sin(t) * 0.5 + 0.5) * w);
			int by = topPos + STRIP_Y0 + (int) ((Math.sin(t * 3 + i) * 0.5 + 0.5) * h);
			boolean facingLeft = Math.cos(t) < 0;
			int frame = ((int) (time / 2) + i) % 2 + (facingLeft ? 2 : 0); // frames 2 and 3 are mirrored copies
			g.pose().pushPose();
			g.pose().translate(bx, by, 0);
			g.pose().scale(2, 2, 1);
			g.blit(BEE, 0, 0, frame * 7, 0, 7, 6, 28, 6);
			g.pose().popPose();
		}
		g.disableScissor();
	}

	@Override
	protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
		g.drawString(font, this.title, 8, 5, TITLE, false);
		g.drawString(font, playerInventoryTitle, 8, 73, TITLE, false);

		int beeCount = bees();
		double gen = generation();
		int stored = stored(), max = capacity();

		g.blit(ICON_BEE, 10, 19, 0, 0, 8, 8, 8, 8);
		if (!hasFence())
			g.drawString(font, "Put a fence on top", 21, 19, MUTED, false);
		else if (beeCount == 0)
			g.drawString(font, "Leash bees here", 21, 19, MUTED, false);
		else {
			String n = String.valueOf(beeCount);
			g.drawString(font, n, 21, 19, VALUE, false);
			g.drawString(font, beeCount == 1 ? " bee working" : " bees working", 21 + font.width(n), 19, LABEL, false);
		}

		g.blit(ICON_BOLT, 10, 29, 0, 0, 8, 8, 8, 8);
		String r = rate(gen);
		g.drawString(font, r, 21, 29, gen > 0 ? VALUE : MUTED, false);
		g.drawString(font, " FE/t", 21 + font.width(r), 29, LABEL, false);

		g.blit(ICON_JAR, 10, 39, 0, 0, 8, 8, 8, 8);
		String s = compact(stored);
		g.drawString(font, s, 21, 39, VALUE, false);
		g.drawString(font, " / " + compact(max) + " FE", 21 + font.width(s), 39, LABEL, false);

		if (beeCount == 0)
			g.drawString(font, hasFence() ? "No bees yet" : "No fence", 101 - font.width(hasFence() ? "No bees yet" : "No fence") / 2, 57, 0xFF7A5524, false);
	}

	private void renderTankTooltip(GuiGraphics g, int mouseX, int mouseY) {
		int lx = mouseX - leftPos, ly = mouseY - topPos;
		if (lx < TANK_X || lx >= TANK_X + TANK_W || ly < TANK_Y || ly >= TANK_Y + TANK_H)
			return;
		int stored = stored(), max = capacity();
		List<Component> lines = new ArrayList<>();
		lines.add(Component.literal("Stored energy"));
		lines.add(Component.literal(grouped(stored) + " / " + grouped(max) + " FE").withStyle(s -> s.withColor(0xFFD34D)));
		lines.add(Component.literal(Math.round(100.0 * stored / Math.max(1, max)) + "% full").withStyle(s -> s.withColor(0xC9A46A)));
		g.renderComponentTooltip(font, lines, mouseX, mouseY);
	}

	private void renderGhostTooltips(GuiGraphics g, int mouseX, int mouseY) {
		int lx = mouseX - leftPos, ly = mouseY - topPos;
		if (ly < 53 || ly >= 69)
			return;
		if (lx >= 16 && lx < 32 && this.menu.getSlot(0).getItem().isEmpty())
			g.renderComponentTooltip(font, List.of(Component.literal("Pollen Processors"), Component.literal("More power per bee").withStyle(s -> s.withColor(0xC9A46A))), mouseX, mouseY);
		else if (lx >= 43 && lx < 59 && this.menu.getSlot(1).getItem().isEmpty())
			g.renderComponentTooltip(font, List.of(Component.literal("Nectar Capacitors"), Component.literal("More energy storage").withStyle(s -> s.withColor(0xC9A46A))), mouseX, mouseY);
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
	public void init() {
		super.init();
	}
}
