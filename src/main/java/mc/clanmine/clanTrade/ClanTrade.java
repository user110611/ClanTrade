package mc.clanmine.clanTrade;

import org.bukkit.plugin.java.JavaPlugin;

public class ClanTrade extends JavaPlugin {

    private TradeManager tradeManager;

    @Override
    public void onEnable() {
        this.tradeManager = new TradeManager();

        getServer().getPluginManager().registerEvents(new TradeListener(tradeManager, this), this);
        getCommand("trade").setExecutor(new TradeCommand(tradeManager));
        getCommand("tradeaccept").setExecutor(new TradeAcceptCommand(tradeManager));
        getCommand("tradedecline").setExecutor(new TradeDeclineCommand(tradeManager, this));

        getLogger().info("ClanTrade включён!");
    }

    @Override
    public void onDisable() {
        getLogger().info("ClanTrade выключён!");
    }

    public TradeManager getTradeManager() {
        return tradeManager;
    }
}