package dev.kivi.client.ui;

import dev.kivi.client.KiviClient;
import dev.kivi.client.config.ConfigManager;
import dev.kivi.client.module.Category;
import dev.kivi.client.module.Module;
import dev.kivi.client.module.ModuleManager;
import dev.kivi.client.setting.BooleanSetting;
import dev.kivi.client.setting.ModeSetting;
import dev.kivi.client.setting.NumberSetting;
import dev.kivi.client.setting.Setting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * The KIVI ClickGUI: one draggable panel per category.
 *
 * <ul>
 *   <li>Left click on a module: toggle it.</li>
 *   <li>Right click on a module: show or hide its settings.</li>
 *   <li>Middle click on a module: bind a key (ESC clears the bind).</li>
 *   <li>Drag a header: move the panel. Right click a header: collapse it.</li>
 * </ul>
 *
 * Mouse and keyboard are read straight from GLFW each frame, which keeps this class independent of
 * the input-event API that changed between Minecraft versions.
 */
public class ClickGuiScreen extends Screen {
    private static final int PANEL_W = 128;
    private static final int HEADER_H = 20;
    private static final int ROW_H = 16;
    private static final int SET_H = 14;
    private static final int PAD = 6;

    // Remembered between openings of the GUI.
    private static final Map<Category, int[]> POSITIONS = new EnumMap<>(Category.class);
    private static final Set<Module> EXPANDED = new HashSet<>();
    private static final Set<Category> COLLAPSED = EnumSet.noneOf(Category.class);

    private boolean prevLmb;
    private boolean prevRmb;
    private boolean prevMmb;
    private boolean prevToggleKey;

    private Category dragCategory;
    private int dragDx;
    private int dragDy;
    private NumberSetting dragSlider;
    private Module binding;

    public ClickGuiScreen() {
        super(Text.literal(KiviClient.NAME));
        long handle = MinecraftClient.getInstance().getWindow().getHandle();
        prevLmb = GLFW.glfwGetMouseButton(handle, GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
        prevRmb = GLFW.glfwGetMouseButton(handle, GLFW.GLFW_MOUSE_BUTTON_RIGHT) == GLFW.GLFW_PRESS;
        prevMmb = GLFW.glfwGetMouseButton(handle, GLFW.GLFW_MOUSE_BUTTON_MIDDLE) == GLFW.GLFW_PRESS;
        prevToggleKey = GLFW.glfwGetKey(handle, GLFW.GLFW_KEY_RIGHT_SHIFT) == GLFW.GLFW_PRESS;

        Category[] categories = Category.values();
        for (int i = 0; i < categories.length; i++) {
            POSITIONS.computeIfAbsent(categories[i], c -> new int[0]);
            if (POSITIONS.get(categories[i]).length == 0) {
                POSITIONS.put(categories[i], new int[]{20 + i * (PANEL_W + 12), 24});
            }
        }
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    @Override
    public boolean shouldCloseOnEsc() {
        // While waiting for a key bind, ESC clears the bind instead of closing the GUI.
        return binding == null;
    }

    /** A plain dim overlay: avoids the vanilla blur, which may only run once per frame. */
    @Override
    public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {
        ctx.fill(0, 0, this.width, this.height, Theme.SHADE);
    }

    @Override
    public void removed() {
        ConfigManager.save(ModuleManager.get());
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);

        long handle = this.client.getWindow().getHandle();
        boolean lmb = GLFW.glfwGetMouseButton(handle, GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
        boolean rmb = GLFW.glfwGetMouseButton(handle, GLFW.GLFW_MOUSE_BUTTON_RIGHT) == GLFW.GLFW_PRESS;
        boolean mmb = GLFW.glfwGetMouseButton(handle, GLFW.GLFW_MOUSE_BUTTON_MIDDLE) == GLFW.GLFW_PRESS;
        boolean toggleKey = GLFW.glfwGetKey(handle, GLFW.GLFW_KEY_RIGHT_SHIFT) == GLFW.GLFW_PRESS;

        boolean lClick = lmb && !prevLmb;
        boolean rClick = rmb && !prevRmb;
        boolean mClick = mmb && !prevMmb;
        boolean closeRequested = toggleKey && !prevToggleKey && binding == null;
        prevLmb = lmb;
        prevRmb = rmb;
        prevMmb = mmb;
        prevToggleKey = toggleKey;

        if (closeRequested) {
            this.close();
            return;
        }
        if (!lmb) {
            dragCategory = null;
            dragSlider = null;
        }
        pollBinding(handle);

        TextRenderer tr = this.client.textRenderer;
        drawThemePicker(ctx, tr, mouseX, mouseY, lClick, rClick);
        for (Category category : Category.values()) {
            drawPanel(ctx, tr, category, mouseX, mouseY, lmb, lClick, rClick, mClick);
        }

        String hint = binding != null
                ? "Press a key for " + binding.getName() + "  (ESC = clear)"
                : "LMB toggle  |  RMB settings  |  MMB bind key  |  drag header to move  |  RSHIFT/ESC close  |  theme LMB/RMB";
        ctx.drawText(tr, hint, 8, this.height - 14, Theme.TEXT_DIM, true);
        String brand = KiviClient.NAME + " v" + KiviClient.VERSION;
        ctx.drawText(tr, brand, this.width - tr.getWidth(brand) - 8, this.height - 14, Theme.ACCENT, true);
    }

    private void drawThemePicker(DrawContext ctx, TextRenderer tr, int mouseX, int mouseY,
                                 boolean lClick, boolean rClick) {
        String label = "THEME: " + Theme.name();
        int w = tr.getWidth(label) + 24;
        int x = this.width - w - 8;
        int y = 8;
        boolean hovered = hover(mouseX, mouseY, x, y, w, 18);
        ctx.fill(x, y, x + w, y + 18, Theme.PANEL);
        ctx.fill(x, y, x + w, y + 2, Theme.ACCENT);
        ctx.drawText(tr, label, x + 6, y + 6, Theme.TEXT, true);
        if (hovered && lClick) {
            Theme.next();
            ConfigManager.save(ModuleManager.get());
        } else if (hovered && rClick) {
            Theme.previous();
            ConfigManager.save(ModuleManager.get());
        }
    }

    private void pollBinding(long handle) {
        if (binding == null) {
            return;
        }
        for (int k = GLFW.GLFW_KEY_SPACE; k <= GLFW.GLFW_KEY_LAST; k++) {
            if (GLFW.glfwGetKey(handle, k) == GLFW.GLFW_PRESS) {
                binding.setKey(k == GLFW.GLFW_KEY_ESCAPE ? -1 : k);
                binding = null;
                return;
            }
        }
    }

    private void drawPanel(DrawContext ctx, TextRenderer tr, Category category,
                           int mouseX, int mouseY, boolean lmb, boolean lClick, boolean rClick, boolean mClick) {
        int[] pos = POSITIONS.get(category);
        if (dragCategory == category && lmb) {
            pos[0] = Math.max(0, Math.min(this.width - PANEL_W, mouseX - dragDx));
            pos[1] = Math.max(0, Math.min(this.height - HEADER_H, mouseY - dragDy));
        }
        int x = pos[0];
        int y = pos[1];

        // Header
        ctx.fill(x, y, x + PANEL_W, y + HEADER_H, Theme.HEADER);
        ctx.fill(x, y, x + PANEL_W, y + 2, Theme.ACCENT);
        ctx.drawText(tr, category.getDisplayName().toUpperCase(), x + PAD, y + 7, Theme.ACCENT, true);
        boolean collapsed = COLLAPSED.contains(category);
        String arrow = collapsed ? "+" : "-";
        ctx.drawText(tr, arrow, x + PANEL_W - PAD - tr.getWidth(arrow), y + 7, Theme.TEXT_DIM, true);

        if (hover(mouseX, mouseY, x, y, PANEL_W, HEADER_H)) {
            if (lClick) {
                dragCategory = category;
                dragDx = mouseX - x;
                dragDy = mouseY - y;
            } else if (rClick) {
                if (collapsed) {
                    COLLAPSED.remove(category);
                } else {
                    COLLAPSED.add(category);
                }
            }
        }

        int cy = y + HEADER_H;
        if (collapsed) {
            return;
        }

        List<Module> modules = ModuleManager.get().byCategory(category);
        for (Module module : modules) {
            boolean hovered = hover(mouseX, mouseY, x, cy, PANEL_W, ROW_H);
            ctx.fill(x, cy, x + PANEL_W, cy + ROW_H, hovered ? Theme.ROW_HOVER : Theme.PANEL);
            if (module.isEnabled()) {
                ctx.fill(x, cy, x + 2, cy + ROW_H, Theme.ACCENT);
            }
            int nameColor = module.isEnabled() ? Theme.ACCENT : Theme.TEXT;
            ctx.drawText(tr, module.getName(), x + PAD, cy + 4, nameColor, true);

            // Right side: key bind or settings indicator
            String right;
            if (binding == module) {
                right = "[...]";
            } else if (module.getKey() > 0) {
                right = "[" + KeyNames.of(module.getKey()) + "]";
            } else {
                right = module.getSettings().isEmpty() ? "" : (EXPANDED.contains(module) ? "-" : "+");
            }
            if (!right.isEmpty()) {
                ctx.drawText(tr, right, x + PANEL_W - PAD - tr.getWidth(right), cy + 4, Theme.TEXT_DIM, true);
            }

            if (hovered) {
                if (lClick) {
                    module.toggle();
                } else if (rClick && !module.getSettings().isEmpty()) {
                    if (!EXPANDED.remove(module)) {
                        EXPANDED.add(module);
                    }
                } else if (mClick) {
                    binding = module;
                }
            }
            cy += ROW_H;

            if (EXPANDED.contains(module)) {
                for (Setting setting : module.getSettings()) {
                    drawSetting(ctx, tr, setting, x, cy, mouseX, mouseY, lmb, lClick, rClick);
                    cy += SET_H;
                }
            }
        }
        ctx.fill(x, cy, x + PANEL_W, cy + 2, Theme.HEADER);
    }

    private void drawSetting(DrawContext ctx, TextRenderer tr, Setting setting, int x, int y,
                             int mouseX, int mouseY, boolean lmb, boolean lClick, boolean rClick) {
        boolean hovered = hover(mouseX, mouseY, x, y, PANEL_W, SET_H);
        ctx.fill(x, y, x + PANEL_W, y + SET_H, hovered ? Theme.ROW_HOVER : Theme.PANEL);
        ctx.fill(x + 2, y, x + 3, y + SET_H, Theme.ACCENT_DARK);
        int textX = x + PAD + 4;

        if (setting instanceof BooleanSetting bool) {
            ctx.drawText(tr, bool.getName(), textX, y + 3, Theme.TEXT, true);
            int boxX = x + PANEL_W - PAD - 8;
            ctx.fill(boxX, y + 3, boxX + 8, y + 11, Theme.SLIDER_BG);
            if (bool.get()) {
                ctx.fill(boxX + 1, y + 4, boxX + 7, y + 10, Theme.ACCENT);
            }
            if (hovered && lClick) {
                bool.toggle();
            }
        } else if (setting instanceof NumberSetting number) {
            int barX = x + 4;
            int barW = PANEL_W - 8;
            ctx.fill(barX, y + 1, barX + barW, y + SET_H - 1, Theme.SLIDER_BG);
            if (hovered && lClick) {
                dragSlider = number;
            }
            if (dragSlider == number && lmb) {
                number.setFromRatio((mouseX - barX) / (double) barW);
            }
            int fillW = (int) Math.round(number.getRatio() * barW);
            ctx.fill(barX, y + 1, barX + fillW, y + SET_H - 1, Theme.ACCENT_DARK);
            ctx.drawText(tr, number.getName(), textX, y + 3, Theme.TEXT, true);
            String value = number.display();
            ctx.drawText(tr, value, x + PANEL_W - PAD - tr.getWidth(value), y + 3, Theme.ACCENT, true);
        } else if (setting instanceof ModeSetting mode) {
            ctx.drawText(tr, mode.getName(), textX, y + 3, Theme.TEXT, true);
            String value = mode.get();
            ctx.drawText(tr, value, x + PANEL_W - PAD - tr.getWidth(value), y + 3, Theme.ACCENT, true);
            if (hovered && lClick) {
                mode.cycle(1);
            } else if (hovered && rClick) {
                mode.cycle(-1);
            }
        }
    }

    private static boolean hover(int mx, int my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }
}
