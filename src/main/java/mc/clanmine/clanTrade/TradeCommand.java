package mc.clanmine.clanTrade;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class TradeCommand implements CommandExecutor {

    private final TradeManager tradeManager;

    public TradeCommand(TradeManager tradeManager) {
        this.tradeManager = tradeManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Только для игроков!");
            return true;
        }

        if (args.length == 0) {
            player.sendMessage("§cИспользование: §f/trade <ник>");
            return true;
        }

        Player target = Bukkit.getPlayer(args[0]);
        if (target == null) {
            player.sendMessage("§cИгрок §f" + args[0] + " §cне в сети!");
            return true;
        }

        if (target.equals(player)) {
            player.sendMessage("§cНельзя торговать с самим собой!");
            return true;
        }

        if (tradeManager.hasActiveTrade(player)) {
            player.sendMessage("§cУ тебя уже есть активный трейд!");
            return true;
        }

        if (tradeManager.hasPendingTrade(target)) {
            player.sendMessage("§cЭтому игроку уже кинули трейд!");
            return true;
        }

        tradeManager.createTrade(player, target);
        TradeGUI.openItems(player, tradeManager.getTradeBySelector(player));

        // Уведомление получателю с кнопками
        Component msg = Component.text("─────────────────────\n", NamedTextColor.GOLD)
                .append(Component.text("⚡ Игрок ", NamedTextColor.YELLOW))
                .append(Component.text(player.getName(), NamedTextColor.WHITE))
                .append(Component.text(" хочет обменяться с тобой!\n", NamedTextColor.YELLOW))
                .append(Component.text("[Посмотреть] ", NamedTextColor.GREEN)
                        .clickEvent(ClickEvent.runCommand("/tradeaccept")))
                .append(Component.text("[Отклонить]\n", NamedTextColor.RED)
                        .clickEvent(ClickEvent.runCommand("/tradedecline")))
                .append(Component.text("─────────────────────", NamedTextColor.GOLD));

        target.sendMessage(msg);

        return true;
    }
}