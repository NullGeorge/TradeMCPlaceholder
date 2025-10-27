package me.nikita.trademc;

import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.ChatColor;

public class TradeMCPlaceholder extends JavaPlugin {

    private TradeMCExpansion expansion;
    private Logger log;

    @Override
    public void onEnable() {
        log = new Logger(this);
        log("Плагин успешно запущен!");

        expansion = new TradeMCExpansion(this, log); // <-- передаём логгер в расширение
        expansion.register();
    }

    @Override
    public void onDisable() {
        if (expansion != null) expansion.unregister();
        log.error("Плагин выключен!");
    }

    public static void log(String message) {
        String prefix = ChatColor.DARK_AQUA + "["
                + ChatColor.AQUA + "Trade"
                + ChatColor.BLUE + "MC"
                + ChatColor.DARK_AQUA + "] "
                + ChatColor.GRAY;
        Bukkit.getConsoleSender().sendMessage(prefix + message);
    }
}
