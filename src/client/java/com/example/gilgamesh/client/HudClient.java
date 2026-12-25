package com.example.gilgamesh.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.resources.ResourceLocation;
import com.example.gilgamesh.Hud;

public class HudClient implements ClientModInitializer {

	public static int mana = 50;
	public static int thirst = 100;
	public static int counter = 0;
	public static int stamina = 100;
	public static int heat = 30;

	private static final int[][] BARS = {
			{ 1, 56, 189, 248, 6, 0, 0, 0 },
			{ 2, 245, 158, 11, 0, 0, 0, 1 },
			{ 6, 132, 204, 22, 1, 0, 0, 0 }
		};
	private static final String[] LABELS = { "Mana", "Thirst", "Kills", "Stamina", "Heat", "Air", "XP", "Shield" };

	@Override
	public void onInitializeClient() {
		ClientPlayNetworking.registerGlobalReceiver(Hud.StatsPayload.TYPE, (payload, context) -> {
			context.client().execute(() -> {
				mana = payload.mana();
				thirst = payload.thirst();
				counter = payload.counter();
				stamina = payload.stamina();
				heat = payload.heat();
			});
		});
		net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback.EVENT.register((gui, tickCounter) -> drawHud(gui));
	}
	private static final float[] DISP = new float[8];
	private static final int[] DROP_X = { 3, 2, 2, 1, 1, 0, 0, 1 };
	private static final int[] DROP_W = { 1, 3, 3, 5, 5, 7, 7, 5 };

	private static int blend(int[] bar, int add) {
		int r = Math.max(0, Math.min(255, bar[1] + add));
		int g = Math.max(0, Math.min(255, bar[2] + add));
		int b2 = Math.max(0, Math.min(255, bar[3] + add));
		return 0xFF000000 | (r << 16) | (g << 8) | b2;
	}

	private static void drawHud(net.minecraft.client.gui.GuiGraphics gui) {
		net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getInstance();
		if (mc.player == null || mc.options.hideGui) return;
		int w = mc.getWindow().getGuiScaledWidth();
		int hgt = mc.getWindow().getGuiScaledHeight();
		for (int[] bar : BARS) {
			if (bar[4] == 6) { drawDrops(gui, mc, w, hgt); continue; }
			int bx;
			int by;
			switch (bar[4]) {
				case 1 -> { bx = w - 86 + bar[5]; by = 4 + bar[6]; }
				case 2 -> { bx = 4 + bar[5]; by = hgt - 24 + bar[6]; }
				case 3 -> { bx = w - 86 + bar[5]; by = hgt - 24 + bar[6]; }
				case 4 -> { bx = w / 2 - 42 + bar[5]; by = 4 + bar[6]; }
				case 5 -> { bx = w / 2 - 42 + bar[5]; by = hgt - 24 + bar[6]; }
				default -> { bx = 4 + bar[5]; by = 4 + bar[6]; }
			}
			int val = valueFor(bar[0]);
			DISP[bar[0]] += (val - DISP[bar[0]]) * 0.2F;
			if (Math.abs(val - DISP[bar[0]]) < 0.5F) DISP[bar[0]] = val;
			int style = bar[7];
			if (style == 1) { drawBlocks(gui, bx, by, val, bar); continue; }
			if (style == 3) {
				gui.drawString(mc.font, LABELS[bar[0]] + " " + val, bx, by - 2, 0xFFFFFFFF);
				gui.fill(bx, by + 8, bx + 62, by + 11, 0xAA000000);
				gui.fill(bx, by + 8, bx + 2 + (int) (DISP[bar[0]] * 0.6F), by + 11, blend(bar, 0));
				continue;
			}
			/* الشريط الفخم: كبسولة بخلفية داكنة وحدود وتدرج ولمعة أعلى ونسبة متحركة */
			int bw = 78, bh = 11;
			boolean glow = style == 2 && ((java.lang.System.currentTimeMillis() / 450L) % 2L == 0);
			int border = glow ? blend(bar, 90) : blend(bar, 35);
			gui.fill(bx + 1, by, bx + bw - 1, by + bh, 0x8C000000);
			gui.fill(bx, by + 1, bx + bw, by + bh - 1, 0x8C000000);
			gui.fill(bx + 1, by, bx + bw - 1, by + 1, border);
			gui.fill(bx + 1, by + bh - 1, bx + bw - 1, by + bh, border);
			gui.fill(bx, by + 1, bx + 1, by + bh - 1, border);
			gui.fill(bx + bw - 1, by + 1, bx + bw, by + bh - 1, border);
			int fillW = (int) ((bw - 6) * Math.max(0F, Math.min(1F, DISP[bar[0]] / 100F)));
			if (fillW > 0) {
				gui.fill(bx + 3, by + 2, bx + 3 + fillW, by + 5, blend(bar, 70));
				gui.fill(bx + 3, by + 5, bx + 3 + fillW, by + bh - 2, blend(bar, 0));
				gui.fill(bx + 3, by + 2, bx + 3 + fillW, by + 3, blend(bar, 110));
			}
			gui.drawString(mc.font, LABELS[bar[0]] + " " + (int) DISP[bar[0]] + "%", bx, by - 9, 0xFFE8E8E8);
		}
	}

	private static void drawBlocks(net.minecraft.client.gui.GuiGraphics gui, int bx, int by, int val, int[] bar) {
		int full = Math.round(Math.max(0F, Math.min(1F, val / 100F)) * 10F);
		for (int i = 0; i < 10; i++) {
			int x = bx + i * 8;
			gui.fill(x, by, x + 7, by + 9, 0x78000000);
			int c2 = i < full ? blend(bar, 0) : blend(bar, -55);
			gui.fill(x + 1, by + 1, x + 6, by + 8, c2);
			if (i < full) gui.fill(x + 1, by + 1, x + 6, by + 3, blend(bar, 80));
		}
	}

	private static void drawDrops(net.minecraft.client.gui.GuiGraphics gui, net.minecraft.client.Minecraft mc, int w, int hgt) {
		int val = valueFor(1);
		DISP[1] += (val - DISP[1]) * 0.2F;
		if (Math.abs(val - DISP[1]) < 0.5F) DISP[1] = val;
		float dropF = DISP[1] / 10F;
		for (int i = 0; i < 10; i++) {
			int x = w / 2 + 91 - 7 - i * 8;
			drawDrop(gui, x, hgt - 49, dropF - i);
		}
		gui.drawString(mc.font, LABELS[1] + " " + (int) DISP[1] + "%", w / 2 + 91 - 84, hgt - 59, 0xFFBFE8FF);
	}

	private static void drawDrop(net.minecraft.client.gui.GuiGraphics gui, int x, int y, float f) {
		for (int r = 0; r < 8; r++) gui.fill(x + DROP_X[r], y + r, x + DROP_X[r] + DROP_W[r], y + r + 1, 0x56000000);
		int rows = Math.round(8F * Math.max(0F, Math.min(1F, f)));
		for (int r = 0; r < rows; r++) {
			int c3 = r < 2 ? 0xFF9FE8FF : (r < 5 ? 0xFF3FB2F5 : 0xFF1D6FC0);
			gui.fill(x + DROP_X[r], y + r, x + DROP_X[r] + DROP_W[r], y + r + 1, c3);
		}
	}

	private static int valueFor(int src) {
		net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getInstance();
		return switch (src) {
			case 0 -> mana;
			case 1 -> thirst;
			case 2 -> counter;
			case 3 -> stamina;
			case 4 -> heat;
			case 5 -> mc.player.getAirSupply() * 100 / Math.max(1, mc.player.getMaxAirSupply());
			case 6 -> (int) (mc.player.experienceProgress * 100);
			default -> (int) (mc.player.getAbsorptionAmount() * 10);
		};
	}

}
