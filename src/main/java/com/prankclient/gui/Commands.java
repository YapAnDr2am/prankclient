package com.prankclient.gui;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.prankclient.Config;
import com.prankclient.PrankClient;
import com.prankclient.module.Module;
import com.prankclient.module.Targets;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.client.MinecraftClient;
import net.minecraft.command.CommandSource;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.text.Text;
import net.minecraft.util.hit.EntityHitResult;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;

/**
 * /pc                       открыть меню
 * /pc toggle <модуль>       включить/выключить модуль (удобно на телефоне)
 * /pc targets on|off        режим целей: бить только игроков из списка целей
 * /pc friend|target|ignore add|remove|list [ник]
* /pc config save|load|delete|list <имя>   профили настроек модулей
 * /pc inspect               данные о существе под прицелом (помогает настроить фильтр NPC)
 */
public final class Commands {
    private Commands() {}

    public static void register(CommandDispatcher<FabricClientCommandSource> d) {
        d.register(ClientCommandManager.literal("pc")
                .executes(ctx -> {
                    MinecraftClient mc = MinecraftClient.getInstance();
                    mc.send(() -> mc.setScreen(new ClickGuiScreen()));
                    return 1;
                })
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
                                })))
                .then(ClientCommandManager.literal("targets")
                        .then(ClientCommandManager.literal("on").executes(ctx -> setTargetsOnly(ctx.getSource(), true)))
                        .then(ClientCommandManager.literal("off").executes(ctx -> setTargetsOnly(ctx.getSource(), false))))
                .then(listCommand("friend", t -> t.friends, "Друзья"))
                .then(listCommand("target", t -> t.targets, "Цели"))
                .then(listCommand("ignore", t -> t.ignored, "Игнор"))
                .then(configCommand())
                .then(blockCommand())
                .then(wpCommand())
                .then(markCommand())
                .then(chatCommand())
                .then(autoMsgCommand())
                .then(ClientCommandManager.literal("inspect")
                        .executes(ctx -> {
                            inspect(ctx.getSource());
                            return 1;
                        })));
    }

    private static List<String> wpNames() {
        List<String> out = new ArrayList<>();
        MinecraftClient mc = MinecraftClient.getInstance();
        for (com.prankclient.module.Waypoints.Waypoint w : PrankClient.modules.waypoints.here(mc)) out.add(w.name);
        return out;
    }

    private static LiteralArgumentBuilder<FabricClientCommandSource> wpCommand() {
        return ClientCommandManager.literal("wp")
                .then(ClientCommandManager.literal("add")
                        .then(ClientCommandManager.argument("name", StringArgumentType.word())
                                .executes(ctx -> {
                                    MinecraftClient mc = MinecraftClient.getInstance();
                                    if (mc.player == null) return 0;
                                    String n = StringArgumentType.getString(ctx, "name");
                                    PrankClient.modules.waypoints.add(mc, n, mc.player.getX(), mc.player.getY(), mc.player.getZ());
                                    Config.save();
                                    ctx.getSource().sendFeedback(Text.literal("Метка добавлена: " + n));
                                    return 1;
                                })))
                .then(ClientCommandManager.literal("remove")
                        .then(ClientCommandManager.argument("name", StringArgumentType.word())
                                .suggests((ctx, b) -> CommandSource.suggestMatching(wpNames(), b))
                                .executes(ctx -> {
                                    String n = StringArgumentType.getString(ctx, "name");
                                    boolean ok = PrankClient.modules.waypoints.remove(MinecraftClient.getInstance(), n);
                                    Config.save();
                                    ctx.getSource().sendFeedback(Text.literal(ok ? "Метка удалена: " + n : "Нет метки: " + n));
                                    return ok ? 1 : 0;
                                })))
                .then(ClientCommandManager.literal("list")
                        .executes(ctx -> {
                            MinecraftClient mc = MinecraftClient.getInstance();
                            List<com.prankclient.module.Waypoints.Waypoint> all = PrankClient.modules.waypoints.here(mc);
                            if (all.isEmpty()) ctx.getSource().sendFeedback(Text.literal("Меток здесь нет"));
                            for (com.prankclient.module.Waypoints.Waypoint w : all) {
                                ctx.getSource().sendFeedback(Text.literal(w.name + ": "
                                        + (int) w.x + " " + (int) w.y + " " + (int) w.z));
                            }
                            return 1;
                        }));
    }

    private static LiteralArgumentBuilder<FabricClientCommandSource> markCommand() {
        return ClientCommandManager.literal("mark")
                .executes(ctx -> {
                    MinecraftClient mc = MinecraftClient.getInstance();
                    if (mc.player == null || !(mc.crosshairTarget instanceof BlockHitResult bhr)
                            || bhr.getType() != HitResult.Type.BLOCK) {
                        ctx.getSource().sendFeedback(Text.literal("Наведи прицел на блок"));
                        return 0;
                    }
                    BlockPos bp = bhr.getBlockPos();
                    int n = 1;
                    List<String> names = wpNames();
                    while (names.contains("mark" + n)) n++;
                    String name = "mark" + n;
                    PrankClient.modules.waypoints.add(mc, name, bp.getX() + 0.5, bp.getY() + 1.0, bp.getZ() + 0.5);
                    Config.save();
                    ctx.getSource().sendFeedback(Text.literal("Метка поставлена: " + name));
                    return 1;
                });
    }

    private static LiteralArgumentBuilder<FabricClientCommandSource> chatCommand() {
        return ClientCommandManager.literal("chat")
                .then(ClientCommandManager.literal("add")
                        .then(ClientCommandManager.argument("word", StringArgumentType.greedyString())
                                .executes(ctx -> {
                                    String w = StringArgumentType.getString(ctx, "word").toLowerCase(Locale.ROOT).trim();
                                    PrankClient.modules.chatFilter.words.add(w);
                                    Config.save();
                                    ctx.getSource().sendFeedback(Text.literal("ChatFilter: добавлено \"" + w + "\""));
                                    return 1;
                                })))
                .then(ClientCommandManager.literal("remove")
                        .then(ClientCommandManager.argument("word", StringArgumentType.greedyString())
                                .suggests((ctx, b) -> CommandSource.suggestMatching(
                                        new ArrayList<>(PrankClient.modules.chatFilter.words), b))
                                .executes(ctx -> {
                                    String w = StringArgumentType.getString(ctx, "word").toLowerCase(Locale.ROOT).trim();
                                    boolean ok = PrankClient.modules.chatFilter.words.remove(w);
                                    Config.save();
                                    ctx.getSource().sendFeedback(Text.literal(ok ? "ChatFilter: убрано" : "ChatFilter: нет такого слова"));
                                    return ok ? 1 : 0;
                                })))
                .then(ClientCommandManager.literal("list")
                        .executes(ctx -> {
                            var words = PrankClient.modules.chatFilter.words;
                            ctx.getSource().sendFeedback(Text.literal("ChatFilter (" + words.size() + "): "
                                    + (words.isEmpty() ? "пусто" : String.join(" | ", words))));
                            return 1;
                        }));
    }

    private static LiteralArgumentBuilder<FabricClientCommandSource> autoMsgCommand() {
        return ClientCommandManager.literal("automsg")
                .then(ClientCommandManager.literal("add")
                        .then(ClientCommandManager.argument("text", StringArgumentType.greedyString())
                                .executes(ctx -> {
                                    String t = StringArgumentType.getString(ctx, "text");
                                    PrankClient.modules.autoMessage.messages.add(t);
                                    Config.save();
                                    ctx.getSource().sendFeedback(Text.literal("AutoMessage: добавлено (" 
                                            + PrankClient.modules.autoMessage.messages.size() + ")"));
                                    return 1;
                                })))
                .then(ClientCommandManager.literal("remove")
                        .then(ClientCommandManager.argument("index", com.mojang.brigadier.arguments.IntegerArgumentType.integer(1))
                                .executes(ctx -> {
                                    int i = com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(ctx, "index") - 1;
                                    var list = PrankClient.modules.autoMessage.messages;
                                    if (i < 0 || i >= list.size()) {
                                        ctx.getSource().sendFeedback(Text.literal("Нет сообщения под номером " + (i + 1)));
                                        return 0;
                                    }
                                    list.remove(i);
                                    Config.save();
                                    ctx.getSource().sendFeedback(Text.literal("AutoMessage: убрано"));
                                    return 1;
                                })))
                .then(ClientCommandManager.literal("list")
                        .executes(ctx -> {
                            var list = PrankClient.modules.autoMessage.messages;
                            if (list.isEmpty()) {
                                ctx.getSource().sendFeedback(Text.literal("AutoMessage: список пуст"));
                                return 1;
                            }
                            for (int i = 0; i < list.size(); i++) {
                                ctx.getSource().sendFeedback(Text.literal((i + 1) + ". " + list.get(i)));
                            }
                            return 1;
                        }));
    }

    private static List<String> blockNames() {
        List<String> out = new ArrayList<>();
        for (Identifier id : Registries.BLOCK.getIds()) {
            if ("minecraft".equals(id.getNamespace())) out.add(id.getPath());
        }
        return out;
    }

    private static List<String> espBlockNames() {
        List<String> out = new ArrayList<>();
        for (String s : PrankClient.modules.blockEsp.ids) out.add(s.startsWith("minecraft:") ? s.substring(10) : s);
        return out;
    }

    private static LiteralArgumentBuilder<FabricClientCommandSource> blockCommand() {
        return ClientCommandManager.literal("block")
                .then(ClientCommandManager.literal("add")
                        .then(ClientCommandManager.argument("id", StringArgumentType.word())
                                .suggests((ctx, b) -> CommandSource.suggestMatching(blockNames(), b))
                                .executes(ctx -> {
                                    String id = StringArgumentType.getString(ctx, "id");
                                    boolean ok = PrankClient.modules.blockEsp.add(id);
                                    Config.save();
                                    ctx.getSource().sendFeedback(Text.literal(ok
                                            ? "BlockESP: добавлен " + id
                                            : "Нет такого блока: " + id));
                                    return ok ? 1 : 0;
                                })))
                .then(ClientCommandManager.literal("remove")
                        .then(ClientCommandManager.argument("id", StringArgumentType.word())
                                .suggests((ctx, b) -> CommandSource.suggestMatching(espBlockNames(), b))
                                .executes(ctx -> {
                                    String id = StringArgumentType.getString(ctx, "id");
                                    boolean ok = PrankClient.modules.blockEsp.remove(id);
                                    Config.save();
                                    ctx.getSource().sendFeedback(Text.literal(ok
                                            ? "BlockESP: убран " + id
                                            : "В списке нет: " + id));
                                    return ok ? 1 : 0;
                                })))
                .then(ClientCommandManager.literal("list")
                        .executes(ctx -> {
                            List<String> all = espBlockNames();
                            ctx.getSource().sendFeedback(Text.literal("BlockESP (" + all.size() + "): "
                                    + (all.isEmpty() ? "пусто" : String.join(", ", all))));
                            return 1;
                        }));
    }

    private static LiteralArgumentBuilder<FabricClientCommandSource> configCommand() {
        return ClientCommandManager.literal("config")
                .then(ClientCommandManager.literal("save")
                        .then(ClientCommandManager.argument("name", StringArgumentType.word())
                                .executes(ctx -> {
                                    String n = StringArgumentType.getString(ctx, "name");
                                    boolean ok = Config.saveProfile(n);
                                    ctx.getSource().sendFeedback(Text.literal(ok
                                            ? "Профиль сохранён: " + n
                                            : "Имя профиля: буквы, цифры, _ и -, до 24 символов"));
                                    return ok ? 1 : 0;
                                })))
                .then(ClientCommandManager.literal("load")
                        .then(ClientCommandManager.argument("name", StringArgumentType.word())
                                .suggests((ctx, b) -> CommandSource.suggestMatching(Config.listProfiles(), b))
                                .executes(ctx -> {
                                    String n = StringArgumentType.getString(ctx, "name");
                                    boolean ok = Config.loadProfile(n);
                                    ctx.getSource().sendFeedback(Text.literal(ok
                                            ? "Профиль загружен: " + n
                                            : "Профиль не найден: " + n));
                                    return ok ? 1 : 0;
                                })))
                .then(ClientCommandManager.literal("delete")
                        .then(ClientCommandManager.argument("name", StringArgumentType.word())
                                .suggests((ctx, b) -> CommandSource.suggestMatching(Config.listProfiles(), b))
                                .executes(ctx -> {
                                    String n = StringArgumentType.getString(ctx, "name");
                                    boolean ok = Config.deleteProfile(n);
                                    ctx.getSource().sendFeedback(Text.literal(ok
                                            ? "Профиль удалён: " + n
                                            : "Профиль не найден: " + n));
                                    return ok ? 1 : 0;
                                })))
                .then(ClientCommandManager.literal("list")
                        .executes(ctx -> {
                            List<String> all = Config.listProfiles();
                            ctx.getSource().sendFeedback(Text.literal("Профили (" + all.size() + "): "
                                    + (all.isEmpty() ? "нет" : String.join(", ", all))));
                            return 1;
                        }));
    }

    private static int setTargetsOnly(FabricClientCommandSource src, boolean on) {
        Targets t = PrankClient.modules.targets;
        t.targetsOnly.set(on);
        Config.save();
        src.sendFeedback(Text.literal(on
                ? "Режим целей ВКЛ: модули бьют только игроков из списка /pc target"
                : "Режим целей ВЫКЛ: модули бьют всех подходящих"));
        if (on && !t.isEnabled()) src.sendFeedback(Text.literal("Но модуль Targets выключен: включи его в меню (Fight)"));
        return 1;
    }

    private static LiteralArgumentBuilder<FabricClientCommandSource> listCommand(
            String literal, Function<Targets, Set<String>> getter, String title) {
        return ClientCommandManager.literal(literal)
                .then(ClientCommandManager.literal("add")
                        .then(ClientCommandManager.argument("name", StringArgumentType.word())
                                .suggests((ctx, b) -> CommandSource.suggestMatching(playerNames(), b))
                                .executes(ctx -> {
                                    String n = StringArgumentType.getString(ctx, "name").toLowerCase(Locale.ROOT);
                                    getter.apply(PrankClient.modules.targets).add(n);
                                    Config.save();
                                    ctx.getSource().sendFeedback(Text.literal(title + ": добавлен " + n));
                                    return 1;
                                })))
                .then(ClientCommandManager.literal("remove")
                        .then(ClientCommandManager.argument("name", StringArgumentType.word())
                                .suggests((ctx, b) -> CommandSource.suggestMatching(
                                        new ArrayList<>(getter.apply(PrankClient.modules.targets)), b))
                                .executes(ctx -> {
                                    String n = StringArgumentType.getString(ctx, "name").toLowerCase(Locale.ROOT);
                                    boolean ok = getter.apply(PrankClient.modules.targets).remove(n);
                                    Config.save();
                                    ctx.getSource().sendFeedback(Text.literal(title + (ok ? ": убран " : ": не найден ") + n));
                                    return ok ? 1 : 0;
                                })))
                .then(ClientCommandManager.literal("list")
                        .executes(ctx -> {
                            Set<String> set = getter.apply(PrankClient.modules.targets);
                            ctx.getSource().sendFeedback(Text.literal(title + " (" + set.size() + "): "
                                    + (set.isEmpty() ? "пусто" : String.join(", ", set))));
                            return 1;
                        }));
    }

    private static void inspect(FabricClientCommandSource src) {
        MinecraftClient mc = MinecraftClient.getInstance();
        Targets t = PrankClient.modules.targets;

        Entity e = null;
        if (mc.crosshairTarget instanceof EntityHitResult hit) e = hit.getEntity();
        if (e == null && mc.player != null && mc.world != null) {
            double best = Double.MAX_VALUE;
            for (Entity o : mc.world.getEntities()) {
                if (o == mc.player || !(o instanceof PlayerEntity)) continue;
                double dd = mc.player.squaredDistanceTo(o);
                if (dd < best) {
                    best = dd;
                    e = o;
                }
            }
        }
        if (e == null) {
            src.sendFeedback(Text.literal("Не нашёл цель: наведи прицел на существо или подойди к игроку"));
            return;
        }

        src.sendFeedback(Text.literal("Цель: " + e.getName().getString() + " (" + e.getType().getName().getString() + ")"));
        if (e instanceof PlayerEntity pe) {
            UUID id = pe.getUuid();
            String team = t.teamName(pe);
            src.sendFeedback(Text.literal("UUID: " + id + " (версия " + id.version() + ")"));
            src.sendFeedback(Text.literal("В таб-листе: " + (t.inTabList(pe) ? "да" : "НЕТ")));
            src.sendFeedback(Text.literal("Команда: " + (team.isEmpty() ? "-" : team)));
            src.sendFeedback(Text.literal("Ник обычный: " + (t.oddName(pe) ? "НЕТ" : "да")
                    + ", невидим: " + (pe.isInvisible() ? "да" : "нет")));
            src.sendFeedback(Text.literal("Считается NPC: " + (t.isNpc(pe) ? "ДА" : "нет")
                    + " (по включённым признакам в Targets)"));
            String n = Targets.nameOf(pe);
            src.sendFeedback(Text.literal("Друг: " + (t.friends.contains(n) ? "да" : "нет")
                    + ", цель: " + (t.targets.contains(n) ? "да" : "нет")
                    + ", игнор: " + (t.ignored.contains(n) ? "да" : "нет")));
        }
    }

    private static List<String> names() {
        List<String> out = new ArrayList<>();
        for (Module m : PrankClient.modules.all) out.add(m.name);
        return out;
    }

    private static List<String> playerNames() {
        List<String> out = new ArrayList<>();
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.world != null) {
            for (PlayerEntity p : mc.world.getPlayers()) out.add(p.getName().getString());
        }
        return out;
    }
}
