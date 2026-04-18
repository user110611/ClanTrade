package mc.clanmine.clanTrade;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class TradeDeclineCommand implements CommandExecutor {

    private final TradeManager tradeManager;
    private final ClanTrade plugin;

    public TradeDeclineCommand(TradeManager tradeManager, ClanTrade plugin) {
        this.tradeManager = tradeManager;
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) return true;

        if (!tradeManager.hasPendingTrade(player)) {
            player.sendMessage("§cНет входящих трейдов!");
            return true;
        }

        Trade trade = tradeManager.getTradeByReceiver(player);
        if (trade == null) return true;

        Player tradeSender = plugin.getServer().getPlayer(trade.getSenderUUID());
        if (tradeSender != null) {
            tradeSender.sendMessage("§c" + player.getName() + " отклонил твой трейд.");
            tradeSender.closeInventory();
        }

        tradeManager.removeTrade(trade);
        player.sendMessage("§cТрейд отклонён.");
        return true;
    }
}