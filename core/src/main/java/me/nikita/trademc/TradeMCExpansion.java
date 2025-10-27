package me.nikita.trademc;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.entity.Player;

import java.io.InputStreamReader;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;

public class TradeMCExpansion extends PlaceholderExpansion {

    private final Logger log;
    private final TradeMCPlaceholder plugin;
    private final Map<String, String> placeholders = new HashMap<>();
    private final String shopId;
    private int updateIntervalMinutes;

    public TradeMCExpansion(TradeMCPlaceholder plugin, Logger log) {
        this.plugin = plugin;
        this.log = log;

        // читаем конфиг
        this.shopId = plugin.getConfig().getString("shop_id");
        if (shopId == null || shopId.isEmpty()) {
            log.warn("⚠️ shop_id не указан в config.yml! Плагин не будет работать.");
            return;
        }

        this.updateIntervalMinutes = plugin.getConfig().getInt("update_interval_minutes", 5);

        // запуск автообновления
        long intervalTicks = updateIntervalMinutes * 60L * 20L; // 1 секунда = 20 тиков
        plugin.getServer().getScheduler().runTaskTimerAsynchronously(plugin, this::updateCache, 0L, intervalTicks);

        TradeMCPlaceholder.log("PlaceholderAPI расширение инициализировано. Автообновление каждые " + updateIntervalMinutes + " мин.");
    }

    @Override
    public String getIdentifier() {
        return "trademc";
    }

    @Override
    public String getAuthor() {
        return "Nikita";
    }

    @Override
    public String getVersion() {
        return "1.0";
    }

    @Override
    public boolean persist() {
        return true; // чтобы PlaceholderAPI не удалял расширение при перезагрузке
    }

    @Override
    public String onPlaceholderRequest(Player player, String identifier) {
        return placeholders.getOrDefault(identifier, "§7N/A");
    }

    private void updateCache() {
        String apiUrl = "https://api.trademc.org/shop.getItems&shop=" + shopId;

        try {
            JsonObject root = JsonParser.parseReader(new InputStreamReader(new URL(apiUrl).openStream()))
                    .getAsJsonObject();

            JsonObject response = root.getAsJsonObject("response");
            if (response == null) {
                log.warn("TradeMC API вернул пустой response");
                return;
            }

            JsonArray categories = response.getAsJsonArray("categories");
            if (categories == null) {
                log.warn("TradeMC API вернул пустой массив categories");
                return;
            }

            placeholders.clear();

            for (JsonElement catEl : categories) {
                JsonObject category = catEl.getAsJsonObject();
                int catId = category.get("id").getAsInt();

                JsonArray items = category.getAsJsonArray("items");
                if (items == null) continue;

                for (JsonElement itemEl : items) {
                    JsonObject item = itemEl.getAsJsonObject();
                    String itemId = item.get("id").getAsString();

                    String name = item.has("name") ? item.get("name").getAsString() : "N/A";
                    int cost = item.has("cost") ? item.get("cost").getAsInt() : 0;
                    String desc = item.has("description") ? item.get("description").getAsString() : "";
                    String image = item.has("image") ? item.get("image").getAsString() : "";

                    // создаём плейсхолдеры
                    placeholders.put("item_" + catId + "_" + itemId + "_name", name);
                    placeholders.put("item_" + catId + "_" + itemId + "_price", String.valueOf(cost));
                    placeholders.put("item_" + catId + "_" + itemId + "_desc", desc);
                    placeholders.put("item_" + catId + "_" + itemId + "_image", image);
                }
            }

            TradeMCPlaceholder.log("Обновлено плейсхолдеров: " + placeholders.size());
        } catch (Exception ex) {
            log.error("Ошибка обновления данных TradeMC: " + ex.getMessage());
        }
    }



}
