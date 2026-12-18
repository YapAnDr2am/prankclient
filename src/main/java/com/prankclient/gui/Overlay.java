package com.prankclient.gui;

import com.prankclient.PrankClient;
import com.prankclient.module.BoolSetting;
import com.prankclient.module.ModuleManager;
import com.prankclient.module.BlockHighlight;
import com.prankclient.module.Breadcrumbs;
import com.prankclient.module.StorageESP;
import com.prankclient.module.Trajectories;
import com.prankclient.module.Waypoints;
import com.prankclient.module.XRay;
import com.prankclient.util.BlockScanner;
import com.prankclient.util.HitTracker;
import com.prankclient.util.Theme;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

import java.util.List;
import java.util.Locale;

/**
 * ESP, Tracers, NameTags, ItemESP, XRay, BlockESP, StorageESP и Trajectories.
 * Рисуются поверх экрана: мировые координаты переводятся в экранные собственной проекцией
 * (камера от первого лица или FreeCam).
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
        boolean blockOn = mm.blockEsp.isEnabled();
        boolean storageOn = mm.storageEsp.isEnabled();
        boolean itemOn = mm.itemEsp.isEnabled();
        boolean trajOn = mm.trajectories.isEnabled();
        boolean wpOn = mm.waypoints.isEnabled();
        boolean crumbOn = mm.breadcrumbs.isEnabled();
        boolean hlOn = mm.blockHighlight.isEnabled();
        boolean popOn = mm.damageNumbers.isEnabled();
        if (!espOn && !tracersOn && !tagsOn && !xrayOn && !blockOn && !storageOn && !itemOn && !trajOn
                && !wpOn && !crumbOn && !hlOn && !popOn) return;

        ClientPlayerEntity self = mc.player;
        if (self == null || mc.world == null) return;
        boolean free = mm.freeCam.isEnabled();
        if (!free && !mc.options.getPerspective().isFirstPerson()) return;

        // FreeCam и FreeLook меняют позицию/поворот камеры (см. CameraMixin), но не саму сущность
        Entity cam = self;
        boolean lookOverride = mm.freeLook.isEnabled();

        sw = c.getScaledWindowWidth();
        sh = c.getScaledWindowHeight();
        aspect = sw / sh;

        eye = free ? mm.freeCam.camPos() : cam.getCameraPosVec(td);
        float camYaw = lookOverride ? mm.freeLook.yaw() : cam.getYaw();
        float camPitch = lookOverride ? mm.freeLook.pitch() : cam.getPitch();
        double yaw = Math.toRadians(camYaw);
        double pitch = Math.toRadians(camPitch);
        fwd = new Vec3d(-Math.sin(yaw) * Math.cos(pitch), -Math.sin(pitch), Math.cos(yaw) * Math.cos(pitch));
        right = new Vec3d(-Math.cos(yaw), 0, -Math.sin(yaw));
        up = right.crossProduct(fwd);

        double fov = mc.options.getFov().getValue() * fovMultiplier(self);
        tanHalf = Math.tan(Math.toRadians(fov) / 2.0);

        TextRenderer tr = mc.textRenderer;
        int espCount = 0;

        // блоки
        if (xrayOn) {
            XRay x = mm.xray;
            drawHits(c, x.scanner.hits(), XRay.COLORS, (int) x.limit.get(), x.fill.get(), x.tracers.get());
        }
        if (storageOn) {
            StorageESP s = mm.storageEsp;
            drawHits(c, s.scanner.hits(), StorageESP.COLORS, (int) s.limit.get(), s.fill.get(), s.tracers.get());
        }
        if (blockOn) {
            var b = mm.blockEsp;
            drawHits(c, b.scanner.hits(), b.colors(), (int) b.limit.get(), b.fill.get(), b.tracers.get());
            if (b.ids.isEmpty()) {
                String t = "BlockESP: список пуст, добавь блок: /pc block add <блок>";
                c.drawTextWithShadow(tr, t, (int) (sw / 2) - tr.getWidth(t) / 2, 18, 0xFFFFE066);
            }
        }

        // существа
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
                    if (drawBox(c, le, pos, w, h, col, mm.esp.health.get(), mm.esp.fill.get(), mm.esp.style.index())) {
                        espCount++;
                    }
                }

                if (tagsOn && allowed(e, mm.nameTags.players, mm.nameTags.mobs, mm.nameTags.animals)
                        && dist <= mm.nameTags.range.get()) {
                    drawTag(c, tr, le, pos, h, dist, mm.nameTags.distance.get());
                }
            }
        }

        if (itemOn) renderItems(c, tr, mc, mm, cam, td);
        if (trajOn) renderTrajectory(c, tr, mc, self, mm.trajectories);
        if (crumbOn) renderBreadcrumbs(c, mm.breadcrumbs);
        if (hlOn) renderBlockHighlight(c, mc, mm.blockHighlight);
        if (wpOn) renderWaypoints(c, tr, mc, mm.waypoints);
        if (popOn) renderPops(c, tr);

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

    /** Рамки найденных блоков (XRay, BlockESP, StorageESP). */
    private static void drawHits(DrawContext c, List<BlockScanner.Hit> hits, int[] colors, int cap,
                                 boolean fill, boolean tracers) {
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
            int col = colors[Math.min(h.type, colors.length - 1)];

            if (fill) c.fill(x1, y1, x2, y2, Theme.withAlpha(col, 0x30));
            frame(c, x1 - 1, y1 - 1, x2 + 1, y2 + 1, 1, 0xFF000000);
            frame(c, x1, y1, x2, y2, 1, col);

            if (tracers && traced < 12) {
                traced++;
                line(c, (int) (sw / 2), (int) sh, (x1 + x2) / 2, (y1 + y2) / 2, col);
            }
        }
    }

    private static void renderItems(DrawContext c, TextRenderer tr, MinecraftClient mc, ModuleManager mm,
                                    Entity cam, float td) {
        var m = mm.itemEsp;
        int drawn = 0;
        for (Entity e : mc.world.getEntities()) {
            if (drawn >= 200) break;
            if (!(e instanceof ItemEntity ie)) continue;
            if (Math.sqrt(cam.squaredDistanceTo(e)) > m.range.get()) continue;

            Vec3d pos = ie.getLerpedPos(td);
            double[] b = projectAabb(pos.x - 0.2, pos.y, pos.z - 0.2, pos.x + 0.2, pos.y + 0.4, pos.z + 0.2);
            if (b == null || offscreen(b)) continue;
            drawn++;

            int x1 = (int) b[0], y1 = (int) b[1], x2 = (int) b[2], y2 = (int) b[3];
            if (x2 - x1 < 5) x2 = x1 + 5;
            if (y2 - y1 < 5) y2 = y1 + 5;
            int col = 0xFFFFD83A;
            if (m.fill.get()) c.fill(x1, y1, x2, y2, Theme.withAlpha(col, 0x30));
            frame(c, x1 - 1, y1 - 1, x2 + 1, y2 + 1, 1, 0xFF000000);
            frame(c, x1, y1, x2, y2, 1, col);

            if (m.names.get()) {
                ItemStack st = ie.getStack();
                String label = st.getName().getString() + (st.getCount() > 1 ? " x" + st.getCount() : "");
                int tw = tr.getWidth(label);
                int tx = (x1 + x2) / 2 - tw / 2;
                int ty = y1 - 12;
                Theme.roundRect(c, tx - 3, ty - 2, tx + tw + 3, ty + 10, 0xAA101018);
                c.drawTextWithShadow(tr, label, tx, ty, 0xFFFFFFFF);
            }
        }
    }

    private static double pullOf(int useTicks) {
        double pull = useTicks / 20.0;
        pull = (pull * pull + pull * 2.0) / 3.0;
        return Math.min(1.0, pull);
    }

    /** Траектория снаряда из руки: лук, арбалет, трезубец, жемчуг, снежок, яйцо, зелья. */
    private static void renderTrajectory(DrawContext c, TextRenderer tr, MinecraftClient mc,
                                         ClientPlayerEntity self, Trajectories t) {
        ItemStack held = self.getMainHandStack();
        double speed;
        double gravity = 0.05;
        if (held.isOf(Items.BOW)) {
            double pull = self.isUsingItem() ? pullOf(self.getItemUseTime()) : 1.0;
            if (pull < 0.1) return;
            speed = pull * 3.0;
        } else if (held.isOf(Items.CROSSBOW)) {
            speed = 3.15;
        } else if (held.isOf(Items.TRIDENT)) {
            speed = 2.5;
        } else if (held.isOf(Items.ENDER_PEARL) || held.isOf(Items.SNOWBALL) || held.isOf(Items.EGG)) {
            speed = 1.5;
            gravity = 0.03;
        } else if (held.isOf(Items.SPLASH_POTION) || held.isOf(Items.LINGERING_POTION)) {
            speed = 0.5;
        } else {
            return;
        }

        double yaw = Math.toRadians(self.getYaw());
        double pitch = Math.toRadians(self.getPitch());
        Vec3d vel = new Vec3d(-Math.sin(yaw) * Math.cos(pitch), -Math.sin(pitch), Math.cos(yaw) * Math.cos(pitch))
                .multiply(speed);
        Vec3d pos = self.getEyePos().subtract(0, 0.1, 0);
        Vec3d start = pos;
        ClientWorld w = mc.world;

        boolean hit = false;
        int steps = (int) t.steps.get();
        for (int i = 0; i < steps; i++) {
            Vec3d next = pos.add(vel);
            BlockPos bp = BlockPos.ofFloored(next.x, next.y, next.z);
            BlockState bs = w.getBlockState(bp);
            boolean solid = !bs.getCollisionShape(w, bp).isEmpty();

            double[] a = project(pos);
            double[] b = project(next);
            if (a != null && b != null) line(c, (int) a[0], (int) a[1], (int) b[0], (int) b[1], 0xCCFFFFFF);

            pos = next;
            if (solid) {
                hit = true;
                break;
            }
            vel = vel.multiply(0.99).subtract(0, gravity, 0);
            if (pos.y < w.getBottomY()) break;
        }

        if (t.landing.get()) {
            double[] m = project(pos);
            if (m != null) {
                int col = hit ? 0xFFFF5555 : 0xFF55FF55;
                int x = (int) m[0], y = (int) m[1];
                frame(c, x - 4, y - 4, x + 4, y + 4, 1, 0xFF000000);
                frame(c, x - 3, y - 3, x + 3, y + 3, 2, col);
                String label = String.format(Locale.ROOT, "%.0fm", start.distanceTo(pos));
                c.drawTextWithShadow(tr, label, x + 7, y - 4, col);
            }
        }
    }

    private static void marker(DrawContext c, int x, int y, int col) {
        c.fill(x - 4, y - 4, x + 4, y + 4, 0xFF000000);
        c.fill(x - 3, y - 3, x + 3, y + 3, col);
    }

    /** Метки: на экране - ромб с названием и расстоянием, за краем - маркер у границы экрана. */
    private static void renderWaypoints(DrawContext c, TextRenderer tr, MinecraftClient mc, Waypoints w) {
        for (Waypoints.Waypoint wp : w.here(mc)) {
            Vec3d pos = new Vec3d(wp.x, wp.y + 0.5, wp.z);
            double dist = eye.distanceTo(pos);
            String label = wp.name + (w.distance.get() ? " " + (int) dist + "m" : "");
            int col = wp.name.equals("death") ? 0xFFFF5555 : 0xFF55FFFF;
            int tw = tr.getWidth(label);

            double[] pr = project(pos);
            if (pr != null && pr[0] >= 8 && pr[0] <= sw - 8 && pr[1] >= 8 && pr[1] <= sh - 8) {
                int x = (int) pr[0];
                int y = (int) pr[1];
                marker(c, x, y, col);
                Theme.roundRect(c, x - tw / 2 - 3, y - 20, x + tw / 2 + 3, y - 8, 0xAA101018);
                c.drawTextWithShadow(tr, label, x - tw / 2, y - 18, col);
            } else if (w.arrows.get()) {
                Vec3d d = pos.subtract(eye);
                double cx = d.dotProduct(right);
                double cy = d.dotProduct(up);
                if (Math.abs(cx) + Math.abs(cy) < 1.0e-6) continue;
                double ang = Math.atan2(-cy, cx);
                double dx = Math.cos(ang);
                double dy = Math.sin(ang);
                double mx = sw / 2 - 24;
                double my = sh / 2 - 24;
                double t = Math.min(Math.abs(dx) > 1.0e-6 ? mx / Math.abs(dx) : 1.0e9,
                        Math.abs(dy) > 1.0e-6 ? my / Math.abs(dy) : 1.0e9);
                int x = (int) (sw / 2 + dx * t);
                int y = (int) (sh / 2 + dy * t);
                marker(c, x, y, col);
                int lx = (int) (x - dx * (tw / 2 + 10)) - tw / 2;
                int ly = (int) (y - dy * 12) - 4;
                c.drawTextWithShadow(tr, label, lx, ly, col);
            }
        }
    }

    private static void renderBreadcrumbs(DrawContext c, Breadcrumbs b) {
        double[] prev = null;
        int n = b.points.size();
        for (int i = 0; i < n; i++) {
            double[] p = project(b.points.get(i));
            if (p != null && prev != null) {
                line(c, (int) prev[0], (int) prev[1], (int) p[0], (int) p[1], Theme.withAlpha(Theme.accent(i * 0.05), 0xCC));
            }
            prev = p;
        }
    }

    private static void renderBlockHighlight(DrawContext c, MinecraftClient mc, BlockHighlight m) {
        if (!(mc.crosshairTarget instanceof BlockHitResult bhr) || bhr.getType() != HitResult.Type.BLOCK) return;
        BlockPos bp = bhr.getBlockPos();
        double[] b = projectAabb(bp.getX(), bp.getY(), bp.getZ(), bp.getX() + 1, bp.getY() + 1, bp.getZ() + 1);
        if (b == null || offscreen(b)) return;

        int x1 = (int) b[0], y1 = (int) b[1], x2 = (int) b[2], y2 = (int) b[3];
        int col = Theme.accent(0);
        int t = (int) m.thickness.get();
        if (m.fill.get()) c.fill(x1, y1, x2, y2, Theme.withAlpha(col, 0x28));
        frame(c, x1 - 1, y1 - 1, x2 + 1, y2 + 1, 1, 0xFF000000);
        frame(c, x1, y1, x2, y2, t, col);
    }

    /** Цифры урона: всплывают над целью и исчезают за секунду. */
    private static void renderPops(DrawContext c, TextRenderer tr) {
        long now = System.currentTimeMillis();
        for (HitTracker.Pop pop : HitTracker.POPS) {
            double age = now - pop.born;
            double[] p = project(pop.pos.add(0, 0.2 + age * 0.0012, 0));
            if (p == null) continue;
            int alpha = (int) (255 * (1 - age / 1000.0));
            if (alpha < 24) continue;
            int tw = tr.getWidth(pop.text);
            c.drawTextWithShadow(tr, pop.text, (int) p[0] - tw / 2, (int) p[1], Theme.withAlpha(pop.color, alpha));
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
