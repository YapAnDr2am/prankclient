package com.prankclient.gui;

import com.prankclient.PrankClient;
import com.prankclient.module.BoolSetting;
import com.prankclient.module.ModuleManager;
import com.prankclient.util.Theme;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;

import java.util.Locale;

/**
 * ESP, Tracers и NameTags. Рисуются поверх экрана: мировые координаты
 * переводятся в экранные собственной проекцией (камера от первого лица или FreeCam).
 */
public final class Overlay {
    private Overlay() {}

    private static Vec3d eye, fwd, right, up;
    private static double tanHalf, aspect, sw, sh;

    public static void render(DrawContext c, MinecraftClient mc, float td) {
        ModuleManager mm = PrankClient.modules;
        boolean esp = mm.esp.isEnabled();
        boolean tracers = mm.tracers.isEnabled();
        boolean tags = mm.nameTags.isEnabled();
        if (!esp && !tracers && !tags) return;

        ClientPlayerEntity self = mc.player;
        if (self == null || mc.world == null) return;
        boolean free = mm.freeCam.isEnabled();
        if (!free && !mc.options.getPerspective().isFirstPerson()) return;

        Entity cam = mc.getCameraEntity();
        if (cam == null) cam = self;

        sw = c.getScaledWindowWidth();
        sh = c.getScaledWindowHeight();
        aspect = sw / sh;

        eye = cam.getCameraPosVec(td);
        double yaw = Math.toRadians(cam.getYaw());
        double pitch = Math.toRadians(cam.getPitch());
        fwd = new Vec3d(-Math.sin(yaw) * Math.cos(pitch), -Math.sin(pitch), Math.cos(yaw) * Math.cos(pitch));
        right = new Vec3d(-Math.cos(yaw), 0, -Math.sin(yaw));
        up = right.crossProduct(fwd);

        double fov = mc.options.getFov().getValue() * fovMultiplier(self);
        tanHalf = Math.tan(Math.toRadians(fov) / 2.0);

        TextRenderer tr = mc.textRenderer;

        for (Entity e : mc.world.getEntities()) {
            if (!(e instanceof LivingEntity le) || !le.isAlive()) continue;
            if (e == self && !free) continue;
            if (e instanceof ArmorStandEntity) continue;
            if (e instanceof PlayerEntity pe && pe.isSpectator()) continue;

            double dist = Math.sqrt(cam.squaredDistanceTo(e));
            Vec3d pos = e.getLerpedPos(td);
            double w = e.getWidth();
            double h = e.getHeight();

            if (tracers && allowed(e, mm.tracers.players, mm.tracers.mobs, null) && dist <= mm.tracers.range.get()) {
                double[] p = project(pos.add(0, h / 2, 0));
                if (p != null) {
                    double fromX = sw / 2;
                    double fromY = mm.tracers.fromCenter.get() ? sh / 2 : sh;
                    line(c, (int) fromX, (int) fromY, (int) p[0], (int) p[1], colorFor(e));
                }
            }

            if (esp && allowed(e, mm.esp.players, mm.esp.mobs, mm.esp.animals) && dist <= mm.esp.range.get()) {
                drawBox(c, le, pos, w, h, mm.esp.health.get());
            }

            if (tags && allowed(e, mm.nameTags.players, mm.nameTags.mobs, mm.nameTags.animals)
                    && dist <= mm.nameTags.range.get()) {
                drawTag(c, tr, le, pos, h, dist, mm.nameTags.distance.get());
            }
        }
    }

    private static boolean allowed(Entity e, BoolSetting players, BoolSetting mobs, BoolSetting animals) {
        if (e instanceof PlayerEntity) return players.get();
        if (e instanceof Monster) return mobs.get();
        if (e instanceof AnimalEntity) return animals != null && animals.get();
        return false;
    }

    private static int colorFor(Entity e) {
        if (e instanceof PlayerEntity) return Theme.accent(0);
        if (e instanceof Monster) return 0xFFFF6B6B;
        return 0xFF6BFF8B;
    }

    /** Множитель FOV, как в ванили: бег, полёт и эффекты скорости расширяют обзор. */
    private static double fovMultiplier(ClientPlayerEntity p) {
        double m = 1.0;
        if (p.getAbilities().flying) m *= 1.1;
        float walk = p.getAbilities().getWalkSpeed();
        if (walk > 0) m *= ((p.getMovementSpeed() / walk) + 1.0) / 2.0;
        return m;
    }

    /** Мировая точка -> {x, y, глубина} на экране, либо null, если точка позади камеры. */
    private static double[] project(Vec3d point) {
        Vec3d d = point.subtract(eye);
        double depth = d.dotProduct(fwd);
        if (depth < 0.1) return null;
        double x = d.dotProduct(right) / depth / (tanHalf * aspect);
        double y = d.dotProduct(up) / depth / tanHalf;
        return new double[]{(x * 0.5 + 0.5) * sw, (0.5 - y * 0.5) * sh, depth};
    }

    private static void drawBox(DrawContext c, LivingEntity le, Vec3d pos, double w, double h, boolean health) {
        double minX = Double.MAX_VALUE, minY = Double.MAX_VALUE, maxX = -Double.MAX_VALUE, maxY = -Double.MAX_VALUE;
        for (int i = 0; i < 8; i++) {
            double cx = pos.x + ((i & 1) == 0 ? -w / 2 : w / 2);
            double cy = pos.y + ((i & 2) == 0 ? 0 : h);
            double cz = pos.z + ((i & 4) == 0 ? -w / 2 : w / 2);
            double[] p = project(new Vec3d(cx, cy, cz));
            if (p == null) return;
            minX = Math.min(minX, p[0]);
            maxX = Math.max(maxX, p[0]);
            minY = Math.min(minY, p[1]);
            maxY = Math.max(maxY, p[1]);
        }
        if (maxX - minX > 4000 || maxY - minY > 4000) return;

        int x1 = (int) minX, y1 = (int) minY, x2 = (int) maxX, y2 = (int) maxY;
        int col = colorFor(le);
        c.fill(x1, y1, x2, y2, Theme.withAlpha(col, 0x22));
        c.fill(x1, y1, x2, y1 + 1, col);
        c.fill(x1, y2 - 1, x2, y2, col);
        c.fill(x1, y1, x1 + 1, y2, col);
        c.fill(x2 - 1, y1, x2, y2, col);

        if (health) {
            double ratio = Math.max(0, Math.min(1, le.getHealth() / Math.max(1f, le.getMaxHealth())));
            int barTop = y2 - (int) ((y2 - y1) * ratio);
            c.fill(x1 - 4, y1, x1 - 2, y2, 0xAA000000);
            c.fill(x1 - 4, barTop, x1 - 2, y2, Theme.lerp(0xFFFF4444, 0xFF44FF66, ratio));
        }
    }

    private static void drawTag(DrawContext c, TextRenderer tr, LivingEntity le, Vec3d pos, double h,
                                double dist, boolean showDist) {
        double[] p = project(pos.add(0, h + 0.35, 0));
        if (p == null) return;

        int hp = (int) Math.ceil(le.getHealth());
        String text = le.getName().getString() + "  " + hp;
        if (showDist) text += "  " + String.format(Locale.ROOT, "%.0fm", dist);

        int tw = tr.getWidth(text);
        int x = (int) p[0] - tw / 2;
        int y = (int) p[1] - 12;
        double ratio = Math.max(0, Math.min(1, le.getHealth() / Math.max(1f, le.getMaxHealth())));

        Theme.roundRect(c, x - 4, y - 2, x + tw + 4, y + 11, 0xAA101018);
        c.drawTextWithShadow(tr, text, x, y, Theme.lerp(0xFFFF5555, 0xFFFFFFFF, ratio));
    }

    private static void line(DrawContext c, int x1, int y1, int x2, int y2, int col) {
        int dx = x2 - x1;
        int dy = y2 - y1;
        if (Math.abs(dx) > 6000 || Math.abs(dy) > 6000) return;
        int steps = Math.max(Math.abs(dx), Math.abs(dy));
        if (steps == 0) return;
        double sx = dx / (double) steps;
        double sy = dy / (double) steps;
        int w = (int) sw;
        int h = (int) sh;
        for (int i = 0; i <= steps; i += 2) {
            int x = (int) (x1 + sx * i);
            int y = (int) (y1 + sy * i);
            if (x < 0 || y < 0 || x >= w || y >= h) continue;
            c.fill(x, y, x + 2, y + 2, col);
        }
    }
}
