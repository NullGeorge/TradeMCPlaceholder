package me.nikita.trademc;
import org.bukkit.ChatColor;
import org.bukkit.plugin.java.JavaPlugin;

public class Logger {

    private final JavaPlugin plugin;
    private static final String PREFIX = ChatColor.DARK_AQUA + "["
            + ChatColor.AQUA + "Trade"
            + ChatColor.BLUE + "MC"
            + ChatColor.DARK_AQUA + "] "
            + ChatColor.GRAY; // DARK_AQUA + BLUE

    public Logger(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    public void info(String message) {
        plugin.getLogger().info(PREFIX + message);
    }

    public void warn(String message) {
        plugin.getLogger().warning(PREFIX + message);
    }

    public void error(String message) {
        plugin.getLogger().severe(PREFIX + message);
    }
}
