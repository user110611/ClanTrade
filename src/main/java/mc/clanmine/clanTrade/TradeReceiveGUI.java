package mc.clanmine.clanTrade;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.List;

public class TradeReceiveGUI {

    public static void open(Player receiver, Trade trade) {
        Inventory inv = Bukkit.createInventory(null, 27,
                "Трейд с игроком " + trade.getSenderName());

        // Предметы которые предлагает отправитель
        int[] slots = {0, 1, 2, 9, 10, 11, 18, 19, 20};
        List<ItemStack> items = trade.getOfferedItems();

        if (items.isEmpty()) {
            // Пустой трейд — показываем явный индикатор
            ItemStack emptySign = new ItemStack(Material.BARRIER);
            ItemMeta emptyMeta = emptySign.getItemMeta();
            emptyMeta.setDisplayName("§cПредметов нет");
            emptyMeta.setLore(List.of("§7Отправитель ничего не предлагает"));
            emptySign.setItemMeta(emptyMeta);
            inv.setItem(10, emptySign);
            for (int s : slots) {
                if (s != 10) inv.setItem(s, TradeGUI.makeItem(Material.GRAY_STAINED_GLASS_PANE, " "));
            }
        } else {
            for (int i = 0; i < slots.length; i++) {
                if (i < items.size()) {
                    inv.setItem(slots[i], items.get(i).clone());
                } else {
                    inv.setItem(slots[i], TradeGUI.makeItem(Material.GRAY_STAINED_GLASS_PANE, " "));
                }
            }
        }

        // Разделители
        ItemStack black = TradeGUI.makeItem(Material.BLACK_STAINED_GLASS_PANE, " ");
        inv.setItem(3, black);
        inv.setItem(5, black);
        inv.setItem(12, black);
        inv.setItem(14, black);
        inv.setItem(21, black);
        inv.setItem(23, black);

        // Принять
        inv.setItem(4, TradeGUI.makeItem(Material.LIME_STAINED_GLASS_PANE, "§aПринять"));

        // Отклонить
        inv.setItem(22, TradeGUI.makeItem(Material.RED_STAINED_GLASS_PANE, "§cОтклонить"));

        // Оплата которую просит отправитель
        ItemStack payItem = new ItemStack(trade.getPaymentType().getMaterial(),
                trade.getPaymentAmount());
        ItemMeta payMeta = payItem.getItemMeta();
        payMeta.setDisplayName(trade.getPaymentType().getDisplayName());
        payMeta.setLore(List.of(
                "§7Это будет списано с тебя при принятии",
                "§7Количество: §e" + trade.getPaymentAmount()
        ));
        payItem.setItemMeta(payMeta);
        inv.setItem(16, payItem);

        receiver.openInventory(inv);
    }
}