package mc.clanmine.clanTrade;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class TradeAcceptCommand implements CommandExecutor {

    private final TradeManager tradeManager;

    public TradeAcceptCommand(TradeManager tradeManager) {
        this.tradeManager = tradeManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) return true;

        if (!tradeManager.hasPendingTrade(player)) {
            player.sendMessage("§cНет входящих трейдов!");
            return true;
        }

        Trade trade = tradeManager.getTradeByReceiver(player);
        if (trade == null) {
            player.sendMessage("§cТрейд не найден!");
            return true;
        }

        TradeReceiveGUI.open(player, trade);
        return true;
    }
}