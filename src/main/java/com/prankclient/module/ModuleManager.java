package com.prankclient.module;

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
    public final NoHurtCam noHurtCam = new NoHurtCam();
    public final NoSlowDown noSlow = new NoSlowDown();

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
        // Render
        all.add(new Fullbright());
        all.add(esp);
        all.add(tracers);
        all.add(nameTags);
        all.add(hud);
        // World
        all.add(xray);
        all.add(freeCam);
        all.add(noWeather);
        all.add(noHurtCam);
        // Player
        all.add(new AutoRespawn());
        all.add(new ChestStealer());
        all.add(new NoBadEffects());
        all.add(new NoFall());
        all.add(new AutoArmor());
        all.add(new AutoRefill());
        all.add(new AutoFish());
        // Misc
        all.add(new Spin());
        all.add(new Dance());
        all.add(new AntiAFK());
        all.add(new AutoWalk());
        all.add(new PerfMode());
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
        for (Module m : all) {
            if (m.isEnabled()) m.onTick(mc);
        }
    }
}
