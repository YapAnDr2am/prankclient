package com.prankclient.gui;

import com.prankclient.PrankClient;
import com.prankclient.module.BoolSetting;
import com.prankclient.module.ModuleManager;
import com.prankclient.module.XRay;
import com.prankclient.util.BlockScanner;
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

import java.util.List;
import java.util.Locale;

/**
 * ESP, Tracers, NameTags и XRay. Рисуются поверх экрана: мировые координаты
 * переводятся в экранные собственной проекцией (камера от первого лица или FreeCam).
 */
public final class Overlay {
    private Overlay() {}

    private static final double NEAR = 0.1;

    private static Vec3d eye, fwd, right, up;
    private static double tanHalf, aspect, sw, sh;

    public static void render(DrawContext c, MinecraftClient mc, float td) {
        ModuleManager mm = PrankClient.modules;
        boolean espOn = mm.esp.isEnabled();
        boolean tracersOn = mm.tracers.isEnabled();
        boolean tagsOn = mm.nameTags.isEnabled();
        boolean xrayOn = mm.xray.isEnabled();
        if (!espOn && !tracersOn && !tagsOn && !xrayOn) return;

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
        int espCount = 0;

        if (xrayOn) renderXray(c, mm.xray);

        if (espOn || tracersOn || tagsOn) {
            for (Entity e : mc.world.getEntities()) {
                if (!(e instanceof LivingEntity le) || !le.isAlive()) continue;
                if (e == self && !free) continue;
                if (e instanceof ArmorStandEntity) continue;
                if (e instanceof PlayerEntity pe && pe.isSpectator()) continue;
                if (!mm.targets.showInOverlay(e)) continue;

                double dist = Math.sqrt(cam.squaredDistanceTo(e));
                Vec3d pos = e.getLerpedPos(td);
                double w = e.getWidth();
                double h = e.getHeight();
                int col = mm.targets.overlayColor(e, colorFor(e));

                if (tracersOn && allowed(e, mm.tracers.players, mm.tracers.mobs, null)
                        && dist <= mm.tracers.range.get()) {
                    double[] p = project(pos.add(0, h / 2, 0));
                    if (p != null) {
                        double fromY = mm.tracers.fromCenter.get() ? sh / 2 : sh;
                        line(c, (int) (sw / 2), (int) fromY, (int) p[0], (int) p[1], col);
                    }
                }

                if (espOn && dist <= mm.esp.range.get()
                        && (mm.esp.allLiving.get() || allowed(e, mm.esp.players, mm.esp.mobs, mm.esp.animals))) {
                    if (drawBox(c, le, pos, w, h, col, mm.esp.health.get(), mm.esp.fill.get(), mm.esp.style.index())) espCount++;
                }

                if (tagsOn && allowed(e, mm.nameTags.players, mm.nameTags.mobs, mm.nameTags.animals)
                        && dist <= mm.nameTags.range.get()) {
                    drawTag(c, tr, le, pos, h, dist, mm.nameTags.distance.get());
                }
            }
        }

        if (espOn && mm.esp.counter.get()) {
            String t = "ESP: " + espCount;
            c.drawTextWithShadow(tr, t, (int) (sw / 2) - tr.getWidth(t) / 2, 4, espCount > 0 ? 0xFF55FF55 : 0xFFAAAAAA);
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

    // ---------- проекция ----------

    private static double depth(Vec3d p) {
        return p.subtract(eye).dotProduct(fwd);
    }

    /** Мировая точка -> {x, y, глубина} на экране, либо null, если точка позади камеры. */
    private static double[] project(Vec3d point) {
        Vec3d d = point.subtract(eye);
        double depth = d.dotProduct(fwd);
        if (depth < 0.05) return null;
        double x = d.dotProduct(right) / depth / (tanHalf * aspect);
        double y = d.dotProduct(up) / depth / tanHalf;
        return new double[]{(x * 0.5 + 0.5) * sw, (0.5 - y * 0.5) * sh, depth};
    }

    private static Vec3d corner(int i, double x1, double y1, double z1, double x2, double y2, double z2) {
        return new Vec3d((i & 1) == 0 ? x1 : x2, (i & 2) == 0 ? y1 : y2, (i & 4) == 0 ? z1 : z2);
    }

    /**
     * Экранный прямоугольник вокруг блока/бокса {minX, minY, maxX, maxY}.
     * Рёбра обрезаются плоскостью камеры, поэтому рамка не пропадает, когда часть бокса позади.
     */
    private static double[] projectAabb(double x1, double y1, double z1, double x2, double y2, double z2) {
        double[] box = {Double.MAX_VALUE, Double.MAX_VALUE, -Double.MAX_VALUE, -Double.MAX_VALUE};
        boolean any = false;
        for (int i = 0; i < 8; i++) {
            for (int bit = 1; bit < 8; bit <<= 1) {
                if ((i & bit) != 0) continue;
                Vec3d a = corner(i, x1, y1, z1, x2, y2, z2);
                Vec3d b = corner(i | bit, x1, y1, z1, x2, y2, z2);
                if (clipProject(a, b, box)) any = true;
            }
        }
        if (!any) return null;
        if (box[2] - box[0] > 6000 || box[3] - box[1] > 6000) return null;
        return box;
    }

    private static boolean clipProject(Vec3d a, Vec3d b, double[] box) {
        double da = depth(a);
        double db = depth(b);
        if (da < NEAR && db < NEAR) return false;
        if (da < NEAR) a = a.add(b.subtract(a).multiply((NEAR - da) / (db - da)));
        else if (db < NEAR) b = b.add(a.subtract(b).multiply((NEAR - db) / (da - db)));

        double[] pa = project(a);
        double[] pb = project(b);
        if (pa == null || pb == null) return false;
        box[0] = Math.min(box[0], Math.min(pa[0], pb[0]));
        box[1] = Math.min(box[1], Math.min(pa[1], pb[1]));
        box[2] = Math.max(box[2], Math.max(pa[0], pb[0]));
        box[3] = Math.max(box[3], Math.max(pa[1], pb[1]));
        return true;
    }

    private static boolean offscreen(double[] b) {
        return b[2] < 0 || b[0] > sw || b[3] < 0 || b[1] > sh;
    }

    // ---------- рисование ----------

    private static void frame(DrawContext c, int x1, int y1, int x2, int y2, int t, int col) {
        c.fill(x1, y1, x2, y1 + t, col);
        c.fill(x1, y2 - t, x2, y2, col);
        c.fill(x1, y1, x1 + t, y2, col);
        c.fill(x2 - t, y1, x2, y2, col);
    }

    /** Рамка только по углам. */
    private static void corners(DrawContext c, int x1, int y1, int x2, int y2, int len, int t, int col) {
        c.fill(x1, y1, x1 + len, y1 + t, col);
        c.fill(x2 - len, y1, x2, y1 + t, col);
        c.fill(x1, y2 - t, x1 + len, y2, col);
        c.fill(x2 - len, y2 - t, x2, y2, col);
        c.fill(x1, y1, x1 + t, y1 + len, col);
        c.fill(x2 - t, y1, x2, y1 + len, col);
        c.fill(x1, y2 - len, x1 + t, y2, col);
        c.fill(x2 - t, y2 - len, x2, y2, col);
    }

    private static boolean drawBox(DrawContext c, LivingEntity le, Vec3d pos, double w, double h, int col,
                                   boolean health, boolean fill, int style) {
        double[] b = projectAabb(pos.x - w / 2, pos.y, pos.z - w / 2, pos.x + w / 2, pos.y + h, pos.z + w / 2);
        if (b == null || offscreen(b)) return false;

        int x1 = (int) b[0], y1 = (int) b[1], x2 = (int) b[2], y2 = (int) b[3];
        if (x2 - x1 < 4) x2 = x1 + 4;
        if (y2 - y1 < 4) y2 = y1 + 4;

        if (fill) c.fill(x1, y1, x2, y2, Theme.withAlpha(col, 0x22));
        if (style == 1) {
            int len = Math.max(4, Math.min((x2 - x1) / 3, (y2 - y1) / 3));
            corners(c, x1 - 1, y1 - 1, x2 + 1, y2 + 1, len + 2, 4, 0xFF000000);
            corners(c, x1, y1, x2, y2, len, 2, col);
        } else {
            frame(c, x1 - 1, y1 - 1, x2 + 1, y2 + 1, 1, 0xFF000000);
            frame(c, x1, y1, x2, y2, 2, col);
        }

        if (health) {
            double ratio = Math.max(0, Math.min(1, le.getHealth() / Math.max(1f, le.getMaxHealth())));
            int barTop = y2 - (int) ((y2 - y1) * ratio);
            c.fill(x1 - 6, y1 - 1, x1 - 3, y2 + 1, 0xCC000000);
            c.fill(x1 - 5, barTop, x1 - 4, y2, Theme.lerp(0xFFFF4444, 0xFF44FF66, ratio));
        }
        return true;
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

    private static void renderXray(DrawContext c, XRay x) {
        List<BlockScanner.Hit> hits = x.scanner.hits();
        int cap = (int) x.limit.get();
        int drawn = 0;
        int traced = 0;
        for (BlockScanner.Hit h : hits) {
            if (drawn >= cap) break;
            double[] b = projectAabb(h.x, h.y, h.z, h.x + 1, h.y + 1, h.z + 1);
            if (b == null || offscreen(b)) continue;
            drawn++;

            int x1 = (int) b[0], y1 = (int) b[1], x2 = (int) b[2], y2 = (int) b[3];
            if (x2 - x1 < 4) x2 = x1 + 4;
            if (y2 - y1 < 4) y2 = y1 + 4;
            int col = XRay.COLORS[h.type];

            if (x.fill.get()) c.fill(x1, y1, x2, y2, Theme.withAlpha(col, 0x30));
            frame(c, x1 - 1, y1 - 1, x2 + 1, y2 + 1, 1, 0xFF000000);
            frame(c, x1, y1, x2, y2, 1, col);

            if (x.tracers.get() && traced < 12) {
                traced++;
                line(c, (int) (sw / 2), (int) sh, (x1 + x2) / 2, (y1 + y2) / 2, col);
            }
        }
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
