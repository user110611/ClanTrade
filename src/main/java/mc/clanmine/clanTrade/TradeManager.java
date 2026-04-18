package mc.clanmine.clanTrade;

import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class TradeManager {

    private final Map<UUID, Trade> activeTrades = new HashMap<>();
    private final Map<UUID, UUID> pendingTrades = new HashMap<>();
    private final Set<UUID> switching = new HashSet<>();

    public void createTrade(Player sender, Player receiver) {
        Trade trade = new Trade(sender, receiver);
        activeTrades.put(sender.getUniqueId(), trade);
        pendingTrades.put(receiver.getUniqueId(), sender.getUniqueId());
    }

    public Trade getTradeBySelector(Player sender) {
        return activeTrades.get(sender.getUniqueId());
    }

    public Trade getTradeByReceiver(Player receiver) {
        UUID senderUUID = pendingTrades.get(receiver.getUniqueId());
        if (senderUUID == null) return null;
        return activeTrades.get(senderUUID);
    }

    public boolean hasPendingTrade(Player receiver) {
        return pendingTrades.containsKey(receiver.getUniqueId());
    }

    public boolean hasActiveTrade(Player sender) {
        return activeTrades.containsKey(sender.getUniqueId());
    }

    public void removeTrade(Trade trade) {
        activeTrades.remove(trade.getSenderUUID());
        pendingTrades.remove(trade.getReceiverUUID());
    }

    public void setSwitching(UUID uuid) { switching.add(uuid); }
    public void clearSwitching(UUID uuid) { switching.remove(uuid); }
    public boolean isSwitching(UUID uuid) { return switching.contains(uuid); }
}