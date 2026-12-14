package com.prankclient.module;

import net.minecraft.client.MinecraftClient;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ModuleManager {
    public final List<Module> all = new ArrayList<>();
    public final HudModule hud = new HudModule();

    public ModuleManager() {
        // Fight
        all.add(new KillAura());
        all.add(new TriggerBot());
        all.add(new AutoTotem());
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
        all.add(new Sneak());
        // Render
        all.add(new Fullbright());
        all.add(new ESP());
        all.add(hud);
        // Player
        all.add(new AutoRespawn());
        all.add(new ChestStealer());
        all.add(new NoBadEffects());
        // Misc
        all.add(new Spin());
        all.add(new Dance());
        all.add(new AntiAFK());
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
