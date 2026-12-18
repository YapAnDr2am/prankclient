package com.prankclient.module;

import com.prankclient.util.EatUtil;
import com.prankclient.util.HitTracker;
import net.minecraft.client.MinecraftClient;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ModuleManager {
    public final List<Module> all = new ArrayList<>();

    // модули, к которым обращаются миксины и отрисовка
    public final HudModule hud = new HudModule();
    public final Targets targets = new Targets();
    public final Velocity velocity = new Velocity();
    public final Criticals criticals = new Criticals();
    public final ESP esp = new ESP();
    public final Tracers tracers = new Tracers();
    public final NameTags nameTags = new NameTags();
    public final FreeCam freeCam = new FreeCam();
    public final XRay xray = new XRay();
    public final NoWeather noWeather = new NoWeather();
    public final NoFog noFog = new NoFog();
    public final FreeLook freeLook = new FreeLook();
    public final NoHurtCam noHurtCam = new NoHurtCam();
    public final NoSlowDown noSlow = new NoSlowDown();
    public final AutoWeapon autoWeapon = new AutoWeapon();
    public final WTap wtap = new WTap();
    public final BlockESP blockEsp = new BlockESP();
    public final StorageESP storageEsp = new StorageESP();
    public final ItemESP itemEsp = new ItemESP();
    public final Trajectories trajectories = new Trajectories();
    public final Keystrokes keystrokes = new Keystrokes();
    public final StatsHud statsHud = new StatsHud();
    public final ArmorHud armorHud = new ArmorHud();
    public final EffectsHud effectsHud = new EffectsHud();
    public final Waypoints waypoints = new Waypoints();
    public final Breadcrumbs breadcrumbs = new Breadcrumbs();
    public final BlockHighlight blockHighlight = new BlockHighlight();
    public final DamageNumbers damageNumbers = new DamageNumbers();
    public final Crosshair crosshair = new Crosshair();
    public final Tint tint = new Tint();
    public final LowHealth lowHealth = new LowHealth();
    public final HitEffects hitEffects = new HitEffects();
    public final ChatFilter chatFilter = new ChatFilter();
    public final ChatTime chatTime = new ChatTime();
    public final AutoMessage autoMessage = new AutoMessage();

    public ModuleManager() {
        // Fight
        all.add(targets);
        all.add(new KillAura());
        all.add(new TriggerBot());
        all.add(new BowAimbot());
        all.add(new AutoCrystal());
        all.add(new AutoClicker());
        all.add(new AutoTotem());
        all.add(criticals);
        all.add(velocity);
        all.add(new AutoPot());
        all.add(autoWeapon);
        all.add(new AutoBlock());
        all.add(wtap);
        // Movement
        all.add(new Fly());
        all.add(new Speed());
        all.add(new Sprint());
        all.add(new Bhop());
        all.add(new Strafe());
        all.add(new Spider());
        all.add(new Jesus());
        all.add(new WaterSpeed());
        all.add(new Glide());
        all.add(new FastLadder());
        all.add(new Sneak());
        all.add(noSlow);
        all.add(new InventoryMove());
        all.add(new HighJump());
        all.add(new LongJump());
        all.add(new AntiVoid());
        // Render
        all.add(new Fullbright());
        all.add(esp);
        all.add(tracers);
        all.add(nameTags);
        all.add(blockEsp);
        all.add(storageEsp);
        all.add(itemEsp);
        all.add(trajectories);
        all.add(waypoints);
        all.add(breadcrumbs);
        all.add(blockHighlight);
        // Visual
        all.add(hitEffects);
        all.add(damageNumbers);
        all.add(new Aura());
        all.add(new Trail());
        all.add(new JumpCircles());
        all.add(tint);
        // HUD
        all.add(hud);
        all.add(keystrokes);
        all.add(statsHud);
        all.add(armorHud);
        all.add(effectsHud);
        all.add(crosshair);
        all.add(lowHealth);
        // World
        all.add(xray);
        all.add(freeCam);
        all.add(noWeather);
        all.add(noFog);
        all.add(freeLook);
        all.add(new AutoFirework());
        all.add(noHurtCam);
        all.add(new Scaffold());
        all.add(new Nuker());
        all.add(new AutoTool());
        // Player
        all.add(new AutoRespawn());
        all.add(new ChestStealer());
        all.add(new NoBadEffects());
        all.add(new NoFall());
        all.add(new AutoArmor());
        all.add(new AutoRefill());
        all.add(new AutoFish());
        all.add(new AutoEat());
        all.add(new AutoChorus());
        all.add(new AutoSort());
        // Misc
        all.add(new Spin());
        all.add(new Dance());
        all.add(new AntiAFK());
        all.add(new AutoWalk());
        all.add(new PerfMode());
        all.add(chatFilter);
        all.add(chatTime);
        all.add(new PlayerAlert());
        all.add(autoMessage);
    }

    public List<Module> byCategory(Category c) {
        List<Module> out = new ArrayList<>();
        for (Module m : all) if (m.category == c) out.add(m);
        return out;
    }

    public Module find(String name) {
        for (Module m : all) if (m.name.toLowerCase(Locale.ROOT).equals(name.toLowerCase(Locale.ROOT))) return m;
        return null;
    }

    public void tick(MinecraftClient mc) {
        EatUtil.tick(mc, mc.player);
        HitTracker.tick(mc);
        for (Module m : all) {
            if (m.isEnabled()) m.onTick(mc);
        }
    }
}
