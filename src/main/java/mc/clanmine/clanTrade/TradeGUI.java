package mc.clanmine.clanTrade;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.List;

public class TradeGUI {

    public static final int[] ITEM_SLOTS = {10, 11, 12, 19, 20, 21, 28, 29, 30};

    // Меню 1 — добавление предметов
    public static void openItems(Player player, Trade trade) {
        Inventory inv = Bukkit.createInventory(null, 36,
                "Трейд: предметы → " + trade.getReceiverName());

        // Фон
        ItemStack black = makeItem(Material.BLACK_STAINED_GLASS_PANE, " ");
        for (int i = 0; i < 36; i++) inv.setItem(i, black);

        // Пустые слоты для предметов
        for (int s : ITEM_SLOTS) {
            inv.setItem(s, makeItem(Material.GRAY_STAINED_GLASS_PANE, "§7Положи предмет"));
        }

        // Уже положенные предметы
        List<ItemStack> items = trade.getOfferedItems();
        for (int i = 0; i < items.size() && i < ITEM_SLOTS.length; i++) {
            inv.setItem(ITEM_SLOTS[i], items.get(i).clone());
        }

        // Кнопка далее
        ItemStack nextBtn = new ItemStack(Material.LIME_STAINED_GLASS_PANE);
        ItemMeta nextMeta = nextBtn.getItemMeta();
        nextMeta.setDisplayName("§aДалее →");
        nextMeta.setLore(List.of("§7Можно отправить без предметов"));
        nextBtn.setItemMeta(nextMeta);
        inv.setItem(33, nextBtn);
        // Кнопка отмена
        inv.setItem(35, makeItem(Material.RED_STAINED_GLASS_PANE, "§cОтмена"));

        player.openInventory(inv);
    }

    // Меню 2 — выбор оплаты
    public static void openPayment(Player player, Trade trade) {
        Inventory inv = Bukkit.createInventory(null, 27,
                "Трейд: оплата → " + trade.getReceiverName());

        // Фон
        ItemStack black = makeItem(Material.BLACK_STAINED_GLASS_PANE, " ");
        for (int i = 0; i < 27; i++) inv.setItem(i, black);

        // Тип оплаты
        ItemStack payItem = new ItemStack(trade.getPaymentType().getMaterial());
        ItemMeta payMeta = payItem.getItemMeta();
        payMeta.setDisplayName(trade.getPaymentType().getDisplayName());
        payMeta.setLore(List.of(
                "§7Количество: §e" + trade.getPaymentAmount(),
                "§7Используй §fБольше/Меньше"
        ));
        payItem.setItemMeta(payMeta);
        inv.setItem(13, payItem);

        // Меньше / Больше
        inv.setItem(11, makeItem(Material.RED_STAINED_GLASS_PANE, "§c- Меньше"));
        inv.setItem(15, makeItem(Material.GREEN_STAINED_GLASS_PANE, "§a+ Больше"));

        // Назад / Вперёд (тип оплаты)
        inv.setItem(10, makeItem(Material.ARROW, "§7◀ Назад"));
        inv.setItem(16, makeItem(Material.ARROW, "§7Вперёд ▶"));

        // Страница
        inv.setItem(4, makeItem(Material.PAPER,
                "§7Тип: §e" + (trade.getPaymentPage() + 1) + "/5"));

        // Отправить
        inv.setItem(22, makeItem(Material.LIME_STAINED_GLASS_PANE, "§aОтправить трейд"));
        // Назад в меню предметов
        inv.setItem(18, makeItem(Material.ARROW, "§7← Назад"));

        player.openInventory(inv);
    }

    public static ItemStack makeItem(Material material, String name) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(name);
        item.setItemMeta(meta);
        return item;
    }
}