package github.sillygoober2.com.sillyGen;

import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.slf4j.helpers.LegacyAbstractLogger;

public final class SillyGen extends JavaPlugin {

    private DataManager dataManager;

    @Override
    public void onEnable() {

        this.dataManager = new DataManager(this);

        GenCommand genCommand = new GenCommand(this);
        this.getCommand("gen").setExecutor(genCommand);
        this.getCommand("gen").setTabCompleter(genCommand);

        getServer().getPluginManager().registerEvents(new GenListener(this), this);

        getLogger().info("SillyGen has been successfully enabled!");
    }

    @Override
    public void onDisable() {
        if (this.dataManager != null) {
            this.dataManager.saveToFile();
        }

        getLogger().info("SillyGen has been disabled. Data saved securely.");
    }

    public DataManager getDataManager() {
        return this.dataManager;
    }

    public void sendMessage(Player player, String message){
        String pluginPrefix = "&d[SillyGen] ";
        String finalMessage = pluginPrefix + message;
        player.sendMessage(LegacyComponentSerializer.legacyAmpersand().deserialize(finalMessage));
    }
}
