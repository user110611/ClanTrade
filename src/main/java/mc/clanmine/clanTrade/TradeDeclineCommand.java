package mc.clanmine.clanTrade;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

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
            // setSwitching чтобы onClose не трогал новый трейд отправителя
            tradeManager.setSwitching(tradeSender.getUniqueId());
            for (ItemStack item : trade.getOfferedItems()) {
                tradeSender.getInventory().addItem(item.clone());
            }
            tradeSender.sendMessage("§c" + player.getName() + " отклонил твой трейд. Предметы возвращены.");
            tradeSender.closeInventory();
        }

        tradeManager.removeTrade(trade);
        player.sendMessage("§cТрейд отклонён.");
        return true;
    }
}