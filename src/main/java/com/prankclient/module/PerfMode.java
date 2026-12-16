package com.prankclient.module;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.CloudRenderMode;
import net.minecraft.client.option.GameOptions;
import net.minecraft.particle.ParticlesMode;

/**
 * Режим производительности для телефона: одним переключателем урезает частицы, облака,
 * дальность прорисовки и тени. Прежние значения запоминаются и возвращаются при выключении.
 */
public class PerfMode extends Module {
    /** Читают другие модули (например, XRay сканирует мир реже). */
    public static boolean active;

    public final NumberSetting viewDist = number("ViewDist", 6, 2, 12, 1);

    private boolean applied;
    private ParticlesMode oldParticles;
    private CloudRenderMode oldClouds;
    private double oldEntity;
    private int oldView;
    private int oldSim;
    private boolean oldShadows;

    public PerfMode() {
        super("PerfMode", "Меньше частиц, облаков и дальности: больше FPS на телефоне", Category.MISC);
        persistEnabled = false;
    }

    @Override
    protected void onEnable() {
        active = true;
        MinecraftClient mc = MinecraftClient.getInstance();
        GameOptions o = mc.options;
        if (o == null || applied) return;
        try {
            oldParticles = o.getParticles().getValue();
            oldClouds = o.getCloudRenderMode().getValue();
            oldEntity = o.getEntityDistanceScaling().getValue();
            oldView = o.getViewDistance().getValue();
            oldSim = o.getSimulationDistance().getValue();
            oldShadows = o.getEntityShadows().getValue();
            applied = true;

            o.getParticles().setValue(ParticlesMode.MINIMAL);
            o.getCloudRenderMode().setValue(CloudRenderMode.OFF);
            o.getEntityDistanceScaling().setValue(0.5);
            o.getViewDistance().setValue(Math.min(oldView, (int) viewDist.get()));
            o.getSimulationDistance().setValue(Math.min(oldSim, 5));
            o.getEntityShadows().setValue(false);
        } catch (Exception e) {
            System.err.println("[PrankClient] PerfMode: не удалось изменить настройки: " + e);
        }
    }

    @Override
    protected void onDisable() {
        active = false;
        MinecraftClient mc = MinecraftClient.getInstance();
        GameOptions o = mc.options;
        if (o == null || !applied) return;
        applied = false;
        try {
            o.getParticles().setValue(oldParticles);
            o.getCloudRenderMode().setValue(oldClouds);
            o.getEntityDistanceScaling().setValue(oldEntity);
            o.getViewDistance().setValue(oldView);
            o.getSimulationDistance().setValue(oldSim);
            o.getEntityShadows().setValue(oldShadows);
        } catch (Exception e) {
            System.err.println("[PrankClient] PerfMode: не удалось вернуть настройки: " + e);
        }
    }
}
