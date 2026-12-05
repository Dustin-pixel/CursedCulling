package com.cursedculling.client;

import com.cursedculling.Balance;
import com.cursedculling.energy.CursedEnergyData;
import com.cursedculling.registry.ModAttachments;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.LayeredDraw;

/** Top-left HUD: CE bar, level and grade, RCT progress, active states. */
public class CursedEnergyHud implements LayeredDraw.Layer {
    private static final int X = 6;
    private static final int Y = 6;
    private static final int BAR_WIDTH = 100;
    private static final int BAR_HEIGHT = 6;

    @Override
    public void render(GuiGraphics g, DeltaTracker deltaTracker) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui || mc.player.isSpectator()) return;

        CursedEnergyData data = mc.player.getData(ModAttachments.CURSED_ENERGY);
        Font font = mc.font;
        int y = Y;

        g.drawString(font, "Lv " + data.getLevel() + "  " + data.getGrade().displayName(), X, y, 0xFFB9A7FF);
        y += 10;

        // CE bar
        float ratio = data.getMaxEnergy() <= 0 ? 0 : data.getEnergy() / data.getMaxEnergy();
        int filled = Math.round(BAR_WIDTH * ratio);
        int barColor = data.isChanneling() ? 0xFF7FD4FF : 0xFF4A6CFF;
        g.fill(X - 1, y - 1, X + BAR_WIDTH + 1, y + BAR_HEIGHT + 1, 0xAA000000);
        g.fill(X, y, X + filled, y + BAR_HEIGHT, barColor);
        g.drawString(font, (int) data.getEnergy() + " / " + (int) data.getMaxEnergy(),
                X + BAR_WIDTH + 4, y - 1, 0xFFFFFFFF);
        y += BAR_HEIGHT + 3;

        // Mastery XP sliver
        float xpRatio = data.getMasteryXp() / Balance.xpToNextLevel(data.getLevel());
        g.fill(X, y, X + BAR_WIDTH, y + 1, 0x66000000);
        g.fill(X, y, X + Math.round(BAR_WIDTH * Math.min(1f, xpRatio)), y + 1, 0xFFB9A7FF);
        y += 4;

        if (data.getRctLevel() > 0) {
            String rct = "RCT " + data.getRctLevel();
            if (data.getRctLevel() < Balance.RCT_MAX_LEVEL) {
                int pct = (int) (100 * data.getRctXp() / Balance.RCT_XP_TO_NEXT[data.getRctLevel()]);
                rct += " (" + pct + "%)";
            } else {
                rct += " (output)";
            }
            g.drawString(font, rct, X, y, data.isUsingRct() ? 0xFFFFF2B0 : 0xFFD9C27A);
            y += 10;
        }

        StringBuilder states = new StringBuilder();
        if (data.isReinforced()) states.append("Reinforced ");
        if (data.isChanneling()) states.append("Channeling ");
        if (data.isUsingRct()) states.append("Healing");
        if (!states.isEmpty()) {
            g.drawString(font, states.toString().trim(), X, y, 0xFF8FE3FF);
        }
    }
}
