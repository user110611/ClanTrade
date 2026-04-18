package mc.clanmine.clanTrade;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.ItemStack;

public class TradeListener implements Listener {

    private final TradeManager tradeManager;
    private final ClanTrade plugin;
    private final Trade.PaymentType[] paymentTypes = Trade.PaymentType.values();

    public TradeListener(TradeManager tradeManager, ClanTrade plugin) {
        this.tradeManager = tradeManager;
        this.plugin = plugin;
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) return;
        String title = event.getView().getTitle();

        if (title.startsWith("Трейд: предметы → ")) {
            handleItemsMenu(event, player);
        } else if (title.startsWith("Трейд: оплата → ")) {
            handlePaymentMenu(event, player);
        } else if (title.startsWith("Трейд с игроком ")) {
            handleReceiverMenu(event, player);
        }
    }

    private void handleItemsMenu(InventoryClickEvent event, Player player) {
        Trade trade = tradeManager.getTradeBySelector(player);
        if (trade == null) return;

        int slot = event.getRawSlot();
        int invSize = event.getInventory().getSize();

        if (slot >= invSize) return;

        boolean isItemSlot = false;
        for (int s : TradeGUI.ITEM_SLOTS) {
            if (s == slot) { isItemSlot = true; break; }
        }

        if (isItemSlot) {
            ItemStack current = event.getInventory().getItem(slot);
            if (current != null && current.getType() == Material.GRAY_STAINED_GLASS_PANE) {
                event.setCancelled(true);
                if (event.getCursor() != null && event.getCursor().getType() != Material.AIR) {
                    event.getInventory().setItem(slot, event.getCursor().clone());
                    player.setItemOnCursor(null);
                }
            }
            return;
        }

        if (slot == 33) {
            event.setCancelled(true);
            trade.getOfferedItems().clear();
            for (int s : TradeGUI.ITEM_SLOTS) {
                ItemStack item = event.getInventory().getItem(s);
                if (item != null && item.getType() != Material.AIR
                        && item.getType() != Material.GRAY_STAINED_GLASS_PANE) {
                    trade.getOfferedItems().add(item.clone());
                    event.getInventory().setItem(s, null);
                }
            }
            if (trade.getOfferedItems().isEmpty()) {
                player.sendMessage("§cПоложи хотя бы один предмет!");
                return;
            }
            tradeManager.setSwitching(player.getUniqueId());
            TradeGUI.openPayment(player, trade);
            return;
        }

        if (slot == 35) {
            event.setCancelled(true);
            for (int s : TradeGUI.ITEM_SLOTS) {
                ItemStack item = event.getInventory().getItem(s);
                if (item != null && item.getType() != Material.AIR
                        && item.getType() != Material.GRAY_STAINED_GLASS_PANE) {
                    player.getInventory().addItem(item);
                }
            }
            tradeManager.removeTrade(trade);
            player.closeInventory();
            player.sendMessage("§cТрейд отменён.");
            return;
        }

        event.setCancelled(true);
    }

    private void handlePaymentMenu(InventoryClickEvent event, Player player) {
        event.setCancelled(true);
        Trade trade = tradeManager.getTradeBySelector(player);
        if (trade == null) return;

        if (event.getRawSlot() >= event.getInventory().getSize()) return;

        int slot = event.getSlot();

        switch (slot) {
            case 11 -> {
                trade.setPaymentAmount(trade.getPaymentAmount() - 1);
                tradeManager.setSwitching(player.getUniqueId());
                TradeGUI.openPayment(player, trade);
            }
            case 15 -> {
                trade.setPaymentAmount(trade.getPaymentAmount() + 1);
                tradeManager.setSwitching(player.getUniqueId());
                TradeGUI.openPayment(player, trade);
            }
            case 10 -> {
                int page = (trade.getPaymentPage() - 1 + paymentTypes.length) % paymentTypes.length;
                trade.setPaymentPage(page);
                trade.setPaymentType(paymentTypes[page]);
                tradeManager.setSwitching(player.getUniqueId());
                TradeGUI.openPayment(player, trade);
            }
            case 16 -> {
                int page = (trade.getPaymentPage() + 1) % paymentTypes.length;
                trade.setPaymentPage(page);
                trade.setPaymentType(paymentTypes[page]);
                tradeManager.setSwitching(player.getUniqueId());
                TradeGUI.openPayment(player, trade);
            }
            case 18 -> {
                tradeManager.setSwitching(player.getUniqueId());
                TradeGUI.openItems(player, trade);
            }
            case 22 -> {
                Player receiver = plugin.getServer().getPlayer(trade.getReceiverUUID());
                if (receiver == null) {
                    player.sendMessage("§cИгрок вышел с сервера!");
                    tradeManager.removeTrade(trade);
                    player.closeInventory();
                    return;
                }
                tradeManager.setSwitching(player.getUniqueId());
                player.closeInventory();
                TradeReceiveGUI.open(receiver, trade);
                player.sendMessage("§aТрейд отправлен §f" + trade.getReceiverName() + "§a!");
            }
        }
    }

    private void handleReceiverMenu(InventoryClickEvent event, Player receiver) {
        event.setCancelled(true);
        Trade trade = tradeManager.getTradeByReceiver(receiver);
        if (trade == null) return;

        if (event.getRawSlot() >= event.getInventory().getSize()) return;

        int slot = event.getSlot();

        switch (slot) {
            case 4 -> {
                Player sender = plugin.getServer().getPlayer(trade.getSenderUUID());
                if (sender == null) {
                    receiver.sendMessage("§cИгрок вышел с сервера!");
                    tradeManager.removeTrade(trade);
                    receiver.closeInventory();
                    return;
                }

                Material payMat = trade.getPaymentType().getMaterial();
                int payAmount = trade.getPaymentAmount();

                if (!hasEnough(receiver, payMat, payAmount)) {
                    receiver.sendMessage("§cНедостаточно §f"
                            + trade.getPaymentType().getDisplayName()
                            + "§c! Нужно: §f" + payAmount);
                    return;
                }

                removeItems(receiver, payMat, payAmount);
                sender.getInventory().addItem(new ItemStack(payMat, payAmount));

                for (ItemStack item : trade.getOfferedItems()) {
                    receiver.getInventory().addItem(item.clone());
                }

                receiver.sendMessage("§aТрейд успешно завершён!");
                sender.sendMessage("§aТрейд с §f" + receiver.getName() + " §aзавершён!");
                tradeManager.removeTrade(trade);
                receiver.closeInventory();
                sender.closeInventory();
            }
            case 22 -> {
                Player sender = plugin.getServer().getPlayer(trade.getSenderUUID());
                if (sender != null) {
                    sender.sendMessage("§c" + receiver.getName() + " отклонил трейд.");
                    sender.closeInventory();
                }
                tradeManager.removeTrade(trade);
                receiver.closeInventory();
                receiver.sendMessage("§cТрейд отклонён.");
            }
        }
    }

    private boolean hasEnough(Player player, Material material, int amount) {
        int count = 0;
        for (ItemStack item : player.getInventory().getContents()) {
            if (item != null && item.getType() == material) count += item.getAmount();
        }
        return count >= amount;
    }

    private void removeItems(Player player, Material material, int amount) {
        int toRemove = amount;
        for (ItemStack item : player.getInventory().getContents()) {
            if (item != null && item.getType() == material) {
                if (item.getAmount() <= toRemove) {
                    toRemove -= item.getAmount();
                    item.setAmount(0);
                } else {
                    item.setAmount(item.getAmount() - toRemove);
                    break;
                }
            }
        }
    }

    @EventHandler
    public void onClose(InventoryCloseEvent event) {
        if (!(event.getPlayer() instanceof Player player)) return;
        String title = event.getView().getTitle();

        if (!title.startsWith("Трейд: предметы → ")
                && !title.startsWith("Трейд: оплата → ")) return;

        if (tradeManager.isSwitching(player.getUniqueId())) {
            tradeManager.clearSwitching(player.getUniqueId());
            return;
        }

        Trade trade = tradeManager.getTradeBySelector(player);
        if (trade == null) return;

        for (int s : TradeGUI.ITEM_SLOTS) {
            ItemStack item = event.getInventory().getItem(s);
            if (item != null && item.getType() != Material.AIR
                    && item.getType() != Material.GRAY_STAINED_GLASS_PANE) {
                player.getInventory().addItem(item);
            }
        }
        tradeManager.removeTrade(trade);
    }
}