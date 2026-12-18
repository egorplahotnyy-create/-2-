package dev.visualclient.gui;

import dev.visualclient.Config;
import dev.visualclient.Module;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

/** Перетаскивание элементов HUD мышью. */
public class HudEditorScreen extends Screen {
    private final Screen parent;
    private Module dragged;
    private int offsetX, offsetY;

    public HudEditorScreen(Screen parent) {
        super(Text.literal("HUD Editor"));
        this.parent = parent;
    }

    /** Без размытия, чтобы HUD под редактором было видно. */
    @Override
    public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        ctx.drawCenteredTextWithShadow(textRenderer, "Тащите элементы мышью. Esc: назад",
                width / 2, height / 2 - 20, 0xFFFFFFFF);
        for (Module m : Module.values()) {
            if (!m.movable() || !m.enabled) continue;
            int x = x(m), y = y(m);
            ctx.fill(x, y, x + m.width, y + 1, Config.accent());
            ctx.fill(x, y + m.height - 1, x + m.width, y + m.height, Config.accent());
            ctx.fill(x, y, x + 1, y + m.height, Config.accent());
            ctx.fill(x + m.width - 1, y, x + m.width, y + m.height, Config.accent());
        }
    }

    private int x(Module m) {
        return Math.max(0, Math.min(m.x, width - m.width));
    }

    private int y(Module m) {
        return Math.max(0, Math.min(m.y, height - m.height));
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        for (Module m : Module.values()) {
            if (!m.movable() || !m.enabled) continue;
            if (click.x() >= x(m) && click.x() < x(m) + m.width
                    && click.y() >= y(m) && click.y() < y(m) + m.height) {
                dragged = m;
                offsetX = (int) click.x() - x(m);
                offsetY = (int) click.y() - y(m);
                return true;
            }
        }
        return super.mouseClicked(click, doubled);
    }

    @Override
    public boolean mouseDragged(Click click, double dx, double dy) {
        if (dragged == null) return super.mouseDragged(click, dx, dy);
        dragged.x = Math.max(0, Math.min((int) click.x() - offsetX, width - dragged.width));
        dragged.y = Math.max(0, Math.min((int) click.y() - offsetY, height - dragged.height));
        return true;
    }

    @Override
    public boolean mouseReleased(Click click) {
        dragged = null;
        return super.mouseReleased(click);
    }

    @Override
    public void close() {
        client.setScreen(parent);
    }

    @Override
    public void removed() {
        Config.save();
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
