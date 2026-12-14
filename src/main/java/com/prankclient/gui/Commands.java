package com.prankclient.gui;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.prankclient.PrankClient;
import com.prankclient.module.Module;
import com.prankclient.util.ChunkReload;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.client.MinecraftClient;
import net.minecraft.command.CommandSource;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;

/** /pc            - открыть меню
 *  /pc toggle <m> - включить/выключить модуль (удобно на телефоне)
 *  /pc reload     - перерисовать чанки (для XRay) */
public final class Commands {
    private Commands() {}

    public static void register(CommandDispatcher<FabricClientCommandSource> d) {
        d.register(ClientCommandManager.literal("pc")
                .executes(ctx -> {
                    MinecraftClient mc = MinecraftClient.getInstance();
                    mc.send(() -> mc.setScreen(new ClickGuiScreen()));
                    return 1;
                })
                .then(ClientCommandManager.literal("reload")
                        .executes(ctx -> {
                            ChunkReload.run(MinecraftClient.getInstance());
                            ctx.getSource().sendFeedback(Text.literal("Чанки перерисованы"));
                            return 1;
                        }))
                .then(ClientCommandManager.literal("toggle")
                        .then(ClientCommandManager.argument("module", StringArgumentType.word())
                                .suggests((ctx, builder) -> CommandSource.suggestMatching(names(), builder))
                                .executes(ctx -> {
                                    String name = StringArgumentType.getString(ctx, "module");
                                    Module m = PrankClient.modules.find(name);
                                    if (m == null) {
                                        ctx.getSource().sendFeedback(Text.literal("Нет такого модуля: " + name));
                                        return 0;
                                    }
                                    m.toggle();
                                    ctx.getSource().sendFeedback(Text.literal(m.name + (m.isEnabled() ? " включён" : " выключен")));
                                    return 1;
                                }))));
    }

    private static List<String> names() {
        List<String> out = new ArrayList<>();
        for (Module m : PrankClient.modules.all) out.add(m.name);
        return out;
    }
}
