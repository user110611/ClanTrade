package mc.clanmine.clanTrade;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class Trade {

    public enum PaymentType {
        EMERALD, DIAMOND, GOLD_INGOT, NETHERITE_SCRAP, NETHERITE_INGOT;

        public Material getMaterial() {
            return switch (this) {
                case EMERALD -> Material.EMERALD;
                case DIAMOND -> Material.DIAMOND;
                case GOLD_INGOT -> Material.GOLD_INGOT;
                case NETHERITE_SCRAP -> Material.NETHERITE_SCRAP;
                case NETHERITE_INGOT -> Material.NETHERITE_INGOT;
            };
        }

        public String getDisplayName() {
            return switch (this) {
                case EMERALD -> "§aИзумруд";
                case DIAMOND -> "§bАлмаз";
                case GOLD_INGOT -> "§6Золотой слиток";
                case NETHERITE_SCRAP -> "§8Незеритовый скрап";
                case NETHERITE_INGOT -> "§8Незеритовый слиток";
            };
        }
    }

    private final UUID senderUUID;
    private final UUID receiverUUID;
    private final String senderName;
    private final String receiverName;

    // Предметы которые отдаёт отправитель
    private final List<ItemStack> offeredItems = new ArrayList<>();

    // Оплата которую хочет получить отправитель
    private PaymentType paymentType = PaymentType.EMERALD;
    private int paymentAmount = 1;
    private int paymentPage = 0; // страница выбора типа оплаты

    public Trade(Player sender, Player receiver) {
        this.senderUUID = sender.getUniqueId();
        this.receiverUUID = receiver.getUniqueId();
        this.senderName = sender.getName();
        this.receiverName = receiver.getName();
    }

    public UUID getSenderUUID() { return senderUUID; }
    public UUID getReceiverUUID() { return receiverUUID; }
    public String getSenderName() { return senderName; }
    public String getReceiverName() { return receiverName; }
    public List<ItemStack> getOfferedItems() { return offeredItems; }
    public PaymentType getPaymentType() { return paymentType; }
    public void setPaymentType(PaymentType paymentType) { this.paymentType = paymentType; }
    public int getPaymentAmount() { return paymentAmount; }
    public void setPaymentAmount(int paymentAmount) { this.paymentAmount = Math.max(1, Math.min(64, paymentAmount)); }
    public int getPaymentPage() { return paymentPage; }
    public void setPaymentPage(int page) { this.paymentPage = page; }

    public void addItem(ItemStack item) {
        if (offeredItems.size() < 9) offeredItems.add(item);
    }

    public void removeItem(int index) {
        if (index >= 0 && index < offeredItems.size()) offeredItems.remove(index);
    }
}