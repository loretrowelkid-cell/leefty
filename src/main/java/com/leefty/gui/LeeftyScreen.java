package com.leefty.gui;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.leefty.config.ConfigManager;
import com.leefty.module.Category;
import com.leefty.module.HudModule;
import com.leefty.module.Module;
import com.leefty.module.ModuleManager;
import com.leefty.modules.hud.InterfaceModule;
import com.leefty.setting.BoolSetting;
import com.leefty.setting.ColorSetting;
import com.leefty.setting.ModeSetting;
import com.leefty.setting.NumberSetting;
import com.leefty.setting.Setting;
import com.leefty.util.Colors;
import com.mojang.blaze3d.platform.InputConstants;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/**
 * Das Leefty-Menue. Zeichnet im Immediate-Mode: Jeder Frame baut die Trefferflaechen neu auf.
 * Alle Koordinaten innerhalb von {@link #drawPanel} sind lokale Panel-Pixel (Panel ist {@code W x H}).
 */
public final class LeeftyScreen extends Screen {
	private static final int W = 580;
	private static final int H = 360;
	private static final int SB_X = 8;
	private static final int SB_W = 128;
	private static final int CX = 146;
	private static final int CW = 424;
	private static final int LY = 46;
	private static final int LH = 262;
	private static final int BAR_Y = 318;
	private static final int BAR_H = 28;
	private static final int ROW_GAP = 6;

	private interface Click {
		void run(int button);
	}

	private interface Drag {
		void run(double localX);
	}

	private record Hit(int x, int y, int w, int h, boolean scrolls, Click click, Drag drag) {
		boolean contains(double mx, double my) {
			return mx >= x && mx < x + w && my >= y && my < y + h;
		}
	}

	private final List<Hit> hits = new ArrayList<>();
	private final Map<Module, Float> expandAnim = new HashMap<>();
	private final Map<Module, Float> toggleAnim = new HashMap<>();
	private final Map<Setting<?>, Float> boolAnim = new HashMap<>();
	private final Set<Module> expanded = new HashSet<>();
	private final StringBuilder query = new StringBuilder();
	private final LeafField leaves = new LeafField();

	private Category category = Category.RENDER;
	private List<String> profiles;
	private String status = "";
	private long statusTime;

	private boolean searchFocused;
	private boolean hudEdit;
	private HudModule draggedHud;
	private int dragOffX;
	private int dragOffY;
	private Drag activeDrag;

	private float scroll;
	private float targetScroll;
	private float contentHeight;
	private float highlightY = -1;
	private float fade = 0f;
	private float alpha = 0f;
	private float extra = 1f;
	private float speed = 1f;
	private float dt = 0.016f;
	private float scale = 1f;
	private float originX;
	private float originY;
	private long lastFrame;
	private final long openStart = System.nanoTime();

	public LeeftyScreen() {
		super(Component.literal("Leefty"));
		profiles = ConfigManager.list();
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	@Override
	public void onClose() {
		ConfigManager.save(ConfigManager.current());
		super.onClose();
	}

	// ---------------------------------------------------------------- Hilfen

	private int p(int color) {
		return Colors.mulAlpha(color, alpha);
	}

	private int c(int color) {
		return Colors.mulAlpha(color, alpha * fade * extra);
	}

	private float approach(float current, float target, float rate) {
		return current + (target - current) * Math.min(1f, dt * rate * speed);
	}

	private double toLocalX(double mx) {
		return (mx - originX) / scale;
	}

	private double toLocalY(double my) {
		return (my - originY) / scale;
	}

	private void say(String message) {
		status = message;
		statusTime = System.currentTimeMillis();
	}

	private void switchCategory(Category next) {
		if (next == category) {
			return;
		}
		category = next;
		scroll = 0;
		targetScroll = 0;
		fade = 0;
		query.setLength(0);
		profiles = ConfigManager.list();
	}

	// ---------------------------------------------------------------- Render

	@Override
	public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
		long now = System.nanoTime();
		dt = lastFrame == 0 ? 0.016f : Math.min(0.05f, (now - lastFrame) / 1_000_000_000f);
		lastFrame = now;

		InterfaceModule ui = ModuleManager.get(InterfaceModule.class);
		boolean animated = ui.isEnabled();
		speed = animated ? ui.animSpeed.asFloat() : 60f;
		float open = animated ? Math.min(1f, (now - openStart) / 1_000_000_000f * 3.5f * speed) : 1f;
		alpha = 1f - (1f - open) * (1f - open) * (1f - open);

		hits.clear();
		if (hudEdit) {
			renderHudEdit(g);
			return;
		}

		super.render(g, mouseX, mouseY, delta);

		scale = Math.min(1f, Math.min((width - 20f) / W, (height - 20f) / H)) * (0.95f + 0.05f * alpha);
		originX = (width - W * scale) / 2f;
		originY = (height - H * scale) / 2f + (1f - alpha) * 12f;
		fade = approach(fade, 1f, 10f);

		double lx = toLocalX(mouseX);
		double ly = toLocalY(mouseY);
		var pose = g.pose();
		pose.pushMatrix();
		pose.translate(originX, originY);
		pose.scale(scale, scale);
		drawPanel(g, lx, ly);
		pose.popMatrix();

		if (animated && ui.leaves.on()) {
			leaves.render(g, width, height, ui.leafCount.asInt(), alpha * 0.75f, 1f, dt);
		}
	}

	private void drawPanel(GuiGraphics g, double lx, double ly) {
		Gfx.fillRound(g, 3, 5, W, H, 14, p(0x66000000));
		Gfx.fillRound(g, 0, 0, W, H, 14, p(Colors.PANEL));
		Gfx.strokeRound(g, 0, 0, W, H, 14, p(Colors.BORDER));
		drawSidebar(g, lx, ly);
		drawContent(g, lx, ly);
	}

	// ---------------------------------------------------------------- Seitenleiste

	private void drawSidebar(GuiGraphics g, double lx, double ly) {
		Gfx.fillRound(g, SB_X, SB_X, SB_W, H - 16, 10, p(Colors.SIDEBAR));

		Gfx.leaf(g, SB_X + 20, 32, 2.6f, -0.7f, p(Colors.ORANGE));
		Gfx.leaf(g, SB_X + 31, 27, 1.5f, 0.6f, p(Colors.GOLD));
		Gfx.scaledText(g, "Leefty", SB_X + 42, 20, 1.6f, p(Colors.GOLD));
		Gfx.text(g, "autumn client", SB_X + 43, 36, p(Colors.TEXT_DIM));
		g.fill(SB_X + 12, 52, SB_X + SB_W - 12, 53, p(Colors.withAlpha(Colors.BORDER, 40)));

		Category[] cats = Category.values();
		int top = 62;
		int itemH = 28;
		float targetY = top + category.ordinal() * (itemH + 2);
		highlightY = highlightY < 0 ? targetY : approach(highlightY, targetY, 14f);
		Gfx.fillRound(g, SB_X + 8, Math.round(highlightY), SB_W - 16, itemH, 8, p(Colors.withAlpha(Colors.ORANGE, 42)));
		g.fill(SB_X + 8, Math.round(highlightY) + 7, SB_X + 10, Math.round(highlightY) + itemH - 7, p(Colors.ORANGE));

		for (int i = 0; i < cats.length; i++) {
			Category cat = cats[i];
			int y = top + i * (itemH + 2);
			boolean selected = cat == category;
			boolean hover = lx >= SB_X + 8 && lx < SB_X + SB_W - 8 && ly >= y && ly < y + itemH;
			int color = selected ? Colors.GOLD : hover ? Colors.TEXT : Colors.TEXT_DIM;
			Gfx.leaf(g, SB_X + 24, y + 14, 1.1f, -0.5f + i * 0.4f, p(selected ? Colors.ORANGE : Colors.withAlpha(color, 160)));
			Gfx.text(g, cat.label(), SB_X + 38, y + 10, p(color));
			hits.add(new Hit(SB_X + 8, y, SB_W - 16, itemH, false, b -> switchCategory(cat), null));
		}

		// Profil und HUD-Editor
		Gfx.text(g, "Profile", SB_X + 14, H - 66, p(Colors.TEXT_DIM));
		Gfx.text(g, ConfigManager.current(), SB_X + 14 + Gfx.width("Profile ") + 2, H - 66, p(Colors.GOLD));
		pill(g, lx, ly, SB_X + 12, H - 50, SB_W - 24, 22, "Edit HUD", Colors.ORANGE, false, b -> hudEdit = true);
	}

	// ---------------------------------------------------------------- Inhalt

	private void drawContent(GuiGraphics g, double lx, double ly) {
		boolean searching = !query.isEmpty() && category != Category.CONFIG;
		List<Module> mods = category == Category.CONFIG ? List.of()
				: searching ? ModuleManager.search(query.toString()) : ModuleManager.in(category);

		String title = searching ? "Search results" : category.label();
		Gfx.scaledText(g, title, CX, 14, 1.5f, c(Colors.TEXT));
		String right;
		if (!status.isEmpty() && System.currentTimeMillis() - statusTime < 3500) {
			right = status;
		} else {
			right = category == Category.CONFIG ? profiles.size() + " profiles" : mods.size() + " modules";
		}
		Gfx.text(g, right, CX + CW - 10 - Gfx.width(right), 20, c(Colors.TEXT_DIM));
		g.fill(CX, 40, CX + CW - 10, 41, c(Colors.withAlpha(Colors.BORDER, 40)));

		if (category == Category.CONFIG) {
			drawConfig(g, lx, ly);
		} else {
			drawModules(g, lx, ly, mods);
		}
		drawSearchBar(g, lx, ly);
	}

	private void drawSearchBar(GuiGraphics g, double lx, double ly) {
		int w = CW - 10;
		Gfx.fillRound(g, CX, BAR_Y, w, BAR_H, 10, c(Colors.FIELD));
		Gfx.strokeRound(g, CX, BAR_Y, w, BAR_H, 10,
				c(searchFocused ? Colors.ORANGE : Colors.withAlpha(Colors.BORDER, 70)));
		// Lupe
		Gfx.strokeRound(g, CX + 11, BAR_Y + 9, 9, 9, 4, c(Colors.TEXT_DIM));
		g.fill(CX + 19, BAR_Y + 17, CX + 22, BAR_Y + 19, c(Colors.TEXT_DIM));

		boolean config = category == Category.CONFIG;
		String text = query.toString();
		if (text.isEmpty() && !searchFocused) {
			Gfx.text(g, config ? "Profile name" : "Search for module", CX + 30, BAR_Y + 10, c(Colors.TEXT_DIM));
		} else {
			Gfx.text(g, text, CX + 30, BAR_Y + 10, c(Colors.TEXT));
			if (searchFocused && (System.currentTimeMillis() / 500) % 2 == 0) {
				g.fill(CX + 30 + Gfx.width(text), BAR_Y + 8, CX + 31 + Gfx.width(text), BAR_Y + 19, c(Colors.ORANGE));
			}
		}
		hits.add(new Hit(CX, BAR_Y, w, BAR_H, false, b -> searchFocused = true, null));
	}

	// ---------------------------------------------------------------- Modulliste

	private void drawModules(GuiGraphics g, double lx, double ly, List<Module> mods) {
		int cw = CW - 10;
		InterfaceModule ui = ModuleManager.get(InterfaceModule.class);
		targetScroll = Math.max(0, Math.min(targetScroll, Math.max(0, contentHeight - LH + 4)));
		scroll += (targetScroll - scroll) * Math.min(1f, dt * 14f);

		g.enableScissor(CX - 4, LY, CX + CW, LY + LH);
		int startY = Math.round(LY - scroll) + 2;
		int y = startY;
		for (Module module : mods) {
			boolean open = expanded.contains(module);
			float ex = approach(expandAnim.getOrDefault(module, 0f), open ? 1f : 0f, 14f);
			expandAnim.put(module, ex);
			float tg = approach(toggleAnim.getOrDefault(module, module.isEnabled() ? 1f : 0f),
					module.isEnabled() ? 1f : 0f, 16f);
			toggleAnim.put(module, tg);

			int inner = (open || ex > 0.01f) ? settingsHeight(module) : 0;
			int cardH = 30 + Math.round(inner * ex);
			if (y + cardH > LY && y < LY + LH) {
				drawCard(g, lx, ly, module, y, cw, cardH, ex, tg, ui.descriptions.on());
			}
			y += cardH + ROW_GAP;
		}
		contentHeight = y - startY;
		g.disableScissor();

		if (mods.isEmpty()) {
			Gfx.centered(g, "No modules found", CX + cw / 2, LY + 60, c(Colors.TEXT_DIM));
		}
		drawScrollbar(g, cw);
	}

	private void drawScrollbar(GuiGraphics g, int cw) {
		if (contentHeight <= LH) {
			return;
		}
		float range = contentHeight - LH;
		int thumb = Math.max(24, Math.round(LH * LH / contentHeight));
		int thumbY = LY + Math.round((Math.min(scroll, range) / range) * (LH - thumb));
		Gfx.fillRound(g, CX + cw + 3, LY, 3, LH, 1, c(Colors.withAlpha(Colors.TEXT_DIM, 40)));
		Gfx.fillRound(g, CX + cw + 3, thumbY, 3, thumb, 1, c(Colors.ORANGE));
	}

	private void drawCard(GuiGraphics g, double lx, double ly, Module module, int y, int cw, int cardH,
			float ex, float tg, boolean descriptions) {
		boolean inList = ly >= LY && ly <= LY + LH;
		boolean hover = inList && lx >= CX && lx < CX + cw && ly >= y && ly < y + 30;
		Gfx.fillRound(g, CX, y, cw, cardH, 8, c(hover ? Colors.CARD_HOVER : Colors.CARD));
		Gfx.strokeRound(g, CX, y, cw, cardH, 8,
				c(module.isEnabled() ? Colors.withAlpha(Colors.ORANGE, 130) : Colors.withAlpha(Colors.BORDER, 35)));

		int nameColor = Colors.lerp(Colors.TEXT_DIM, Colors.TEXT, tg);
		Gfx.text(g, module.getName(), CX + 12, y + (descriptions ? 6 : 11), c(nameColor));
		if (descriptions) {
			Gfx.text(g, module.getDescription(), CX + 12, y + 17, c(Colors.TEXT_DIM));
		}

		int swX = CX + cw - 12 - 34;
		drawSwitch(g, swX, y + 7, 34, 16, tg);
		boolean hasSettings = !module.getSettings().isEmpty();
		hits.add(new Hit(CX, y, cw, 30, true, b -> {
			if (b == 1 && hasSettings) {
				toggleExpanded(module);
			} else if (b == 0) {
				module.toggle();
			}
		}, null));
		if (hasSettings) {
			boolean open = expanded.contains(module);
			Gfx.text(g, open ? "-" : "+", swX - 16, y + 11, c(open ? Colors.ORANGE : Colors.TEXT_DIM));
			hits.add(new Hit(swX - 24, y, 20, 30, true, b -> toggleExpanded(module), null));
		}
		hits.add(new Hit(swX, y + 5, 34, 20, true, b -> {
			if (b == 0) {
				module.toggle();
			} else if (hasSettings) {
				toggleExpanded(module);
			}
		}, null));

		if (ex > 0.02f) {
			float savedExtra = extra;
			extra = ex;
			g.enableScissor(CX, y + 1, CX + cw, y + cardH - 1);
			g.fill(CX + 10, y + 30, CX + cw - 10, y + 31, c(Colors.withAlpha(Colors.BORDER, 50)));
			int sy = y + 36;
			for (Setting<?> setting : module.getSettings()) {
				if (setting.isVisible()) {
					sy += drawSetting(g, lx, ly, setting, CX + 14, sy, cw - 28);
				}
			}
			g.disableScissor();
			extra = savedExtra;
		}
	}

	private void toggleExpanded(Module module) {
		if (!expanded.remove(module)) {
			expanded.add(module);
		}
	}

	private int rowHeight(Setting<?> setting) {
		if (setting instanceof NumberSetting) {
			return 28;
		}
		if (setting instanceof ColorSetting) {
			return 40;
		}
		return 22;
	}

	private int settingsHeight(Module module) {
		int total = 10;
		for (Setting<?> setting : module.getSettings()) {
			if (setting.isVisible()) {
				total += rowHeight(setting);
			}
		}
		return total;
	}

	private int drawSetting(GuiGraphics g, double lx, double ly, Setting<?> setting, int x, int y, int w) {
		int h = rowHeight(setting);
		boolean visibleRow = y + h > LY && y < LY + LH;
		if (setting instanceof BoolSetting bool) {
			float anim = approach(boolAnim.getOrDefault(setting, bool.on() ? 1f : 0f), bool.on() ? 1f : 0f, 16f);
			boolAnim.put(setting, anim);
			Gfx.text(g, setting.getName(), x, y + 5, c(Colors.TEXT));
			drawSwitch(g, x + w - 26, y + 4, 26, 12, anim);
			if (visibleRow) {
				hits.add(new Hit(x, y, w, 20, true, b -> bool.toggle(), null));
			}
		} else if (setting instanceof NumberSetting number) {
			Gfx.text(g, setting.getName(), x, y + 3, c(Colors.TEXT));
			String value = number.display();
			Gfx.text(g, value, x + w - Gfx.width(value), y + 3, c(Colors.GOLD));
			int barY = y + 17;
			Gfx.fillRound(g, x, barY, w, 5, 2, c(Colors.FIELD));
			int fill = Math.max(5, (int) Math.round(w * number.fraction()));
			Gfx.fillRound(g, x, barY, fill, 5, 2, c(Colors.lerp(Colors.ORANGE, Colors.GOLD, (float) number.fraction())));
			Gfx.fillRound(g, Math.min(x + w - 9, Math.max(x, x + fill - 5)), barY - 2, 9, 9, 4, c(Colors.TEXT));
			if (visibleRow) {
				hits.add(new Hit(x, y + 10, w, 16, true, null, mx -> {
					double fraction = Math.max(0, Math.min(1, (mx - x) / w));
					number.set(number.getMin() + fraction * (number.getMax() - number.getMin()));
				}));
			}
		} else if (setting instanceof ModeSetting mode) {
			Gfx.text(g, setting.getName(), x, y + 5, c(Colors.TEXT));
			String value = mode.get();
			int pw = Gfx.width(value) + 16;
			Gfx.fillRound(g, x + w - pw, y + 1, pw, 17, 8, c(Colors.FIELD));
			Gfx.strokeRound(g, x + w - pw, y + 1, pw, 17, 8, c(Colors.withAlpha(Colors.ORANGE, 110)));
			Gfx.text(g, value, x + w - pw + 8, y + 5, c(Colors.GOLD));
			if (visibleRow) {
				hits.add(new Hit(x, y, w, 20, true, b -> mode.cycle(b == 1 ? -1 : 1), null));
			}
		} else if (setting instanceof ColorSetting color) {
			Gfx.text(g, setting.getName(), x, y + 5, c(Colors.TEXT));
			Gfx.fillRound(g, x + w - 28, y + 3, 28, 12, 5, c(color.rgb()));
			Gfx.strokeRound(g, x + w - 28, y + 3, 28, 12, 5, c(Colors.withAlpha(Colors.TEXT, 120)));
			int barW = 170;
			int barY = y + 23;
			Gfx.hueBar(g, x, barY, barW, 9);
			int marker = x + Math.round(color.hue() * (barW - 1));
			g.fill(marker - 1, barY - 2, marker + 1, barY + 11, c(Colors.TEXT));
			if (visibleRow) {
				hits.add(new Hit(x, barY - 3, barW, 15, true, null,
						mx -> color.setHue((float) Math.max(0, Math.min(0.999, (mx - x) / barW)))));
			}
			for (int i = 0; i < Colors.PRESETS.length; i++) {
				int chipX = x + barW + 14 + i * 15;
				int preset = Colors.PRESETS[i];
				Gfx.fillRound(g, chipX, barY - 1, 11, 11, 3, c(preset));
				if ((color.rgb() & 0xFFFFFF) == (preset & 0xFFFFFF)) {
					Gfx.strokeRound(g, chipX - 1, barY - 2, 13, 13, 4, c(Colors.TEXT));
				}
				if (visibleRow) {
					hits.add(new Hit(chipX, barY - 1, 11, 11, true, b -> color.set(preset), null));
				}
			}
		}
		return h;
	}

	private void drawSwitch(GuiGraphics g, int x, int y, int w, int h, float anim) {
		Gfx.fillRound(g, x, y, w, h, h / 2, c(Colors.lerp(Colors.FIELD, Colors.ORANGE, anim)));
		Gfx.strokeRound(g, x, y, w, h, h / 2, c(Colors.withAlpha(Colors.BORDER, 60)));
		int knob = h - 4;
		Gfx.fillRound(g, x + 2 + Math.round((w - h) * anim), y + 2, knob, knob, knob / 2, c(Colors.TEXT));
	}

	// ---------------------------------------------------------------- Config-Seite

	private void drawConfig(GuiGraphics g, double lx, double ly) {
		int cw = CW - 10;
		targetScroll = Math.max(0, Math.min(targetScroll, Math.max(0, contentHeight - LH + 4)));
		scroll += (targetScroll - scroll) * Math.min(1f, dt * 14f);

		g.enableScissor(CX - 4, LY, CX + CW, LY + LH);
		int startY = Math.round(LY - scroll) + 2;
		int y = startY;

		String name = ConfigManager.sanitize(query.toString());
		Gfx.fillRound(g, CX, y, cw, 30, 8, c(Colors.CARD));
		Gfx.strokeRound(g, CX, y, cw, 30, 8, c(Colors.withAlpha(Colors.BORDER, 60)));
		Gfx.text(g, "Save current settings as new profile", CX + 12, y + 6, c(Colors.TEXT));
		Gfx.text(g, name.isEmpty() ? "type a name in the bar below" : name, CX + 12, y + 17,
				c(name.isEmpty() ? Colors.TEXT_DIM : Colors.GOLD));
		pill(g, lx, ly, CX + cw - 60, y + 7, 48, 16, "Save", Colors.ORANGE, true, b -> {
			if (name.isEmpty()) {
				say("Enter a profile name first");
			} else if (ConfigManager.save(name)) {
				say("Saved " + name);
				query.setLength(0);
				profiles = ConfigManager.list();
			} else {
				say("Could not save");
			}
		});
		y += 30 + ROW_GAP;

		for (String profile : new ArrayList<>(profiles)) {
			boolean active = profile.equals(ConfigManager.current());
			Gfx.fillRound(g, CX, y, cw, 30, 8, c(Colors.CARD));
			Gfx.strokeRound(g, CX, y, cw, 30, 8,
					c(active ? Colors.withAlpha(Colors.ORANGE, 130) : Colors.withAlpha(Colors.BORDER, 35)));
			Gfx.text(g, profile, CX + 12, y + 6, c(active ? Colors.GOLD : Colors.TEXT));
			Gfx.text(g, active ? "active" : "profile", CX + 12, y + 17, c(Colors.TEXT_DIM));
			int bx = CX + cw - 12;
			bx -= 54;
			pill(g, lx, ly, bx, y + 7, 54, 16, "Delete", Colors.RED, true, b -> {
				if (ConfigManager.delete(profile)) {
					say("Deleted " + profile);
				}
				profiles = ConfigManager.list();
			});
			bx -= 50;
			pill(g, lx, ly, bx, y + 7, 46, 16, "Save", Colors.GOLD, true, b -> {
				say(ConfigManager.save(profile) ? "Saved " + profile : "Could not save");
			});
			bx -= 50;
			pill(g, lx, ly, bx, y + 7, 46, 16, "Load", Colors.GREEN, true, b -> {
				say(ConfigManager.load(profile) ? "Loaded " + profile : "Could not load");
			});
			y += 30 + ROW_GAP;
		}
		contentHeight = y - startY;
		g.disableScissor();
		drawScrollbar(g, cw);
	}

	private void pill(GuiGraphics g, double lx, double ly, int x, int y, int w, int h, String label, int color,
			boolean scrolls, Click click) {
		boolean inArea = !scrolls || (ly >= LY && ly <= LY + LH);
		boolean hover = inArea && lx >= x && lx < x + w && ly >= y && ly < y + h;
		int fill = hover ? Colors.lerp(color, Colors.TEXT, 0.2f) : color;
		boolean darkText = color != Colors.RED && color != Colors.GREEN;
		Gfx.fillRound(g, x, y, w, h, h / 2, scrolls ? c(Colors.withAlpha(fill, 235)) : p(Colors.withAlpha(fill, 235)));
		int textColor = darkText ? 0xFF1B130B : Colors.TEXT;
		Gfx.centered(g, label, x + w / 2, y + (h - 8) / 2, scrolls ? c(textColor) : p(textColor));
		hits.add(new Hit(x, y, w, h, scrolls, click, null));
	}

	// ---------------------------------------------------------------- HUD-Editor

	private void renderHudEdit(GuiGraphics g) {
		g.fill(0, 0, width, height, 0x88000000);
		for (Module module : ModuleManager.in(Category.HUD)) {
			if (module instanceof HudModule hud && hud.isEnabled()) {
				boolean dragging = hud == draggedHud;
				int color = dragging ? Colors.GOLD : Colors.ORANGE;
				Gfx.fillRound(g, hud.getX() - 2, hud.getY() - 2, hud.getWidth() + 4, hud.getHeight() + 4, 5,
						Colors.withAlpha(color, dragging ? 60 : 30));
				Gfx.strokeRound(g, hud.getX() - 2, hud.getY() - 2, hud.getWidth() + 4, hud.getHeight() + 4, 5, color);
				Gfx.textShadow(g, hud.getName(), hud.getX(), hud.getY() - 12, color);
			}
		}
		Gfx.centered(g, "Drag HUD elements to move them. Enable or disable them in the HUD/GUI tab.",
				width / 2, 38, Colors.TEXT);
		int bx = width / 2 - 40;
		Gfx.fillRound(g, bx, 10, 80, 20, 10, Colors.ORANGE);
		Gfx.centered(g, "Done", width / 2, 16, 0xFF1B130B);
		hits.add(new Hit(bx, 10, 80, 20, false, b -> hudEdit = false, null));
	}

	// ---------------------------------------------------------------- Eingabe

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		double mx = event.x();
		double my = event.y();
		int button = event.button();
		searchFocused = false;

		if (hudEdit) {
			for (Hit hit : hits) {
				if (hit.contains(mx, my) && hit.click != null) {
					hit.click.run(button);
					return true;
				}
			}
			List<Module> modules = ModuleManager.in(Category.HUD);
			for (int i = modules.size() - 1; i >= 0; i--) {
				if (modules.get(i) instanceof HudModule hud && hud.isEnabled()
						&& mx >= hud.getX() - 2 && mx < hud.getX() + hud.getWidth() + 2
						&& my >= hud.getY() - 2 && my < hud.getY() + hud.getHeight() + 2) {
					draggedHud = hud;
					dragOffX = (int) mx - hud.getX();
					dragOffY = (int) my - hud.getY();
					return true;
				}
			}
			return true;
		}

		double lx = toLocalX(mx);
		double ly = toLocalY(my);
		for (int i = hits.size() - 1; i >= 0; i--) {
			Hit hit = hits.get(i);
			if (hit.scrolls && (ly < LY || ly > LY + LH)) {
				continue;
			}
			if (hit.contains(lx, ly)) {
				if (hit.click != null) {
					hit.click.run(button);
				}
				if (hit.drag != null) {
					activeDrag = hit.drag;
					hit.drag.run(lx);
				}
				return true;
			}
		}
		return super.mouseClicked(event, doubleClick);
	}

	@Override
	public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
		if (draggedHud != null) {
			draggedHud.moveTo((int) event.x() - dragOffX, (int) event.y() - dragOffY);
			return true;
		}
		if (activeDrag != null) {
			activeDrag.run(toLocalX(event.x()));
			return true;
		}
		return super.mouseDragged(event, dragX, dragY);
	}

	@Override
	public boolean mouseReleased(MouseButtonEvent event) {
		draggedHud = null;
		activeDrag = null;
		return super.mouseReleased(event);
	}

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
		if (!hudEdit) {
			targetScroll -= (float) scrollY * 30f;
			targetScroll = Math.max(0, Math.min(targetScroll, Math.max(0, contentHeight - LH + 4)));
		}
		return true;
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		int key = event.key();
		if (key == InputConstants.KEY_RSHIFT && !hudEdit) {
			onClose();
			return true;
		}
		if (key == InputConstants.KEY_ESCAPE) {
			if (hudEdit) {
				hudEdit = false;
				return true;
			}
			if (searchFocused) {
				searchFocused = false;
				return true;
			}
		}
		if (searchFocused && !hudEdit) {
			if (key == InputConstants.KEY_BACKSPACE) {
				if (!query.isEmpty()) {
					query.deleteCharAt(query.length() - 1);
					targetScroll = 0;
				}
				return true;
			}
			if (key == InputConstants.KEY_RETURN) {
				searchFocused = false;
				return true;
			}
			return true;
		}
		return super.keyPressed(event);
	}

	@Override
	public boolean charTyped(CharacterEvent event) {
		if (searchFocused && !hudEdit) {
			int codePoint = event.codepoint();
			if (codePoint >= 32 && codePoint != 127 && query.length() < 28) {
				query.appendCodePoint(codePoint);
				targetScroll = 0;
			}
			return true;
		}
		return super.charTyped(event);
	}
}
