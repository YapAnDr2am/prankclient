package com.prankclient.gui;

import com.prankclient.PrankClient;
import com.prankclient.util.Theme;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.MathHelper;

import java.util.Locale;

public final class TargetHud {

    private TargetHud() {}

    public static void render(DrawContext c, MinecraftClient mc, TextRenderer tr, boolean preview) {
        LivingEntity target = PrankClient.modules.attackAura.target;

        // В редакторе HUD показываем самого игрока для примера
        if (target == null && preview) {
            target = mc.player;
        }
        if (target == null) return;

        int x = c.getScaledWindowWidth() / 2 + 16;
        int y = c.getScaledWindowHeight() / 2 + 12;
        int w = 132;
        int h = 36;

        // Фон и градиент в стиле PrankClient
        Theme.roundRect(c, x, y, x + w, y + h, 0xCC121218);
        Theme.hGradient(c, x + 3, y + h - 2, x + w - 3, y + h - 1, Theme.accent(0), Theme.accent(1.6));

        // Ник цели
        String name = tr.trimToWidth(target.getName().getString(), 76);
        Theme.gradientText(c, tr, name, x + 6, y + 5, 0);

        // Дистанция до цели
        float dist = mc.player != null ? mc.player.distanceTo(target) : 0f;
        String distText = String.format(Locale.ROOT, "%.1fm", dist);
        c.drawTextWithShadow(tr, distText, x + w - tr.getWidth(distText) - 6, y + 5, Theme.TEXT_DIM);

        // Полоска здоровья (HP + золотые сердца)
        float hp = target.getHealth() + target.getAbsorptionAmount();
        float maxHp = Math.max(1.0f, target.getMaxHealth() + target.getAbsorptionAmount());
        float ratio = MathHelper.clamp(hp / maxHp, 0.0f, 1.0f);

        int barW = w - 12;
        int fillW = (int) (barW * ratio);

        Theme.roundRect(c, x + 6, y + 20, x + 6 + barW, y + 28, 0xAA101018);
        if (fillW > 2) {
            Theme.hGradient(c, x + 6, y + 20, x + 6 + fillW, y + 28, Theme.accent(0.2), Theme.accent(1.4));
        }

        // Текст с цифрами HP
        String hpText = String.format(Locale.ROOT, "%.1f HP", hp);
        c.drawTextWithShadow(tr, hpText, x + 6 + (barW - tr.getWidth(hpText)) / 2, y + 20, 0xFFFFFFFF);
    }
          }
