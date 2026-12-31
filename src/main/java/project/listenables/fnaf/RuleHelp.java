package project.listenables.fnaf;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.level.gamerules.GameRule;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

final class RuleHelp {
    private static final String PATH = "/lfnaf help gamerules";

    static void register(LiteralArgumentBuilder<CommandSourceStack> root) {
        root.then(Commands.literal("welcome").executes(ctx -> {
            Welcome.show(ctx.getSource().getPlayerOrException(), true);
            return 1;
        }));
        var rules = Commands.literal("gamerules");
        Map<String, List<String>> groups = new LinkedHashMap<>();
        for (var option : WorldSettings.Option.values()) add(rules, groups, option.rule, option.description);
        for (var number : WorldSettings.NumberRule.values()) add(rules, groups, number.rule, number.description);
        groups.forEach((group, names) -> rules.then(Commands.literal(group).executes(ctx -> {
            var source = ctx.getSource();
            source.sendSystemMessage(link("All categories", "").append(" / " + group));
            for (int i = 0; i < names.size(); i += 3)
                source.sendSystemMessage(links(names.subList(i, Math.min(i + 3, names.size()))));
            return 1;
        })));
        rules.executes(ctx -> {
            var source = ctx.getSource();
            source.sendSystemMessage(Component.literal("FNaF gamerules • Click a category or type a rule name."));
            source.sendSystemMessage(links(List.copyOf(groups.keySet())));
            source.sendSystemMessage(link(PATH + " breaker_limit", "breaker_limit"));
            return 1;
        });
        var help = Commands.literal("help").then(rules).executes(ctx -> {
            var source = ctx.getSource();
            source.sendSystemMessage(Component.literal("/lfnaf welcome • Replay the welcome message"));
            source.sendSystemMessage(link(PATH, "").append(" • Browse settings and current values"));
            source.sendSystemMessage(Component.literal("/lfnaf set_stage [name] • Move the nearest matching animatronic to your position"));
            source.sendSystemMessage(Component.literal("/lfnaf jumpscare <name> • Preview a jumpscare without dying"));
            return 1;
        });
        root.then(help);
    }

    private static void add(LiteralArgumentBuilder<CommandSourceStack> rules, Map<String, List<String>> groups,
                            GameRule<?> rule, String description) {
        var id = rule.getIdentifier();
        String name = id.getPath();
        var info = WorldSettings.DEFAULTS.help(name);
        String group = info.section().toLowerCase(Locale.ROOT).replace("freddy ", "");
        groups.computeIfAbsent(group, ignored -> new ArrayList<>()).add(name);
        rules.then(Commands.literal(name).executes(ctx -> {
            var source = ctx.getSource();
            var value = source.getLevel().getGameRules().get(rule);
            source.sendSystemMessage(link(group, group).append(" / " + name));
            source.sendSystemMessage(Component.translatableWithFallback(rule.getDescriptionId() + ".description", description));
            source.sendSystemMessage(Component.literal("Current " + value + "   Default " + rule.defaultValue())
                    .withStyle(ChatFormatting.GREEN));
            source.sendSystemMessage(Component.literal("Values • " + info.values()));
            String command = "/gamerule " + id + " ";
            source.sendSystemMessage(Component.literal(command + "<value>").withStyle(style -> style
                    .withColor(ChatFormatting.GRAY).withClickEvent(new ClickEvent.SuggestCommand(command))));
            return 1;
        }));
    }

    private static MutableComponent links(List<String> names) {
        var row = Component.empty();
        for (String name : names) row.append(link("[" + name + "]", name)).append(" ");
        return row;
    }

    private static MutableComponent link(String label, String target) {
        String command = target.isEmpty() ? PATH : PATH + " " + target;
        return Component.literal(label).withStyle(style -> style.withColor(ChatFormatting.AQUA)
                .withClickEvent(new ClickEvent.RunCommand(command)));
    }
}
