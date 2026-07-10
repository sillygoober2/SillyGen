package github.sillygoober2.com.sillyGen;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.inventory.ItemStack;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class DataManager {
    private SillyGen plugin;
    private File file;
    private FileConfiguration config;

    private final Map<Location, ItemStack> generatorCache = new HashMap<>();

    public DataManager(SillyGen plugin){
        this.plugin = plugin;
        setupFile();
        loadGenerators();
    }

    public void setupFile(){
      if(!plugin.getDataFolder().exists()){
          plugin.getDataFolder().mkdirs();
      }
      file = new File(plugin.getDataFolder(), "generators.yml");

      if(!file.exists()){
          try {
              file.createNewFile();
          } catch (IOException e){
              plugin.getLogger().severe("Could not create generators.yml");
          }
      }
      config = YamlConfiguration.loadConfiguration(file);

    }

    public void loadGenerators(){
        generatorCache.clear();
        if(config.getConfigurationSection("generators") == null) return;

        for (String key : config.getConfigurationSection("generators").getKeys(false)) {
            String[] parts = key.split("_");
            if(parts.length < 4) continue;

            World world = Bukkit.getWorld(parts[0]);
            if (world == null) continue;

            int x = Integer.parseInt(parts[1]);
            int y = Integer.parseInt(parts[2]);
            int z = Integer.parseInt(parts[3]);

            Location loc = new Location(world, x, y, z);
            ItemStack item = config.getItemStack("generators." + key);

            if (item != null) {
                generatorCache.put(loc, item);
            }

        }
        plugin.getLogger().info("Loaded " + generatorCache.size() + " generators.");
    }

    public void saveToFile(){
        config.set("generators", null);

        for (Map.Entry<Location, ItemStack> entry : generatorCache.entrySet()){
            String key = toKey(entry.getKey());
            config.set("generators." + key, entry.getValue());
        }

        try {
            config.save(file);
        } catch (IOException e) {
            plugin.getLogger().severe("Could not save data to generators.yml!");
        }
    }

    private String toKey(Location loc) {
        return loc.getWorld().getName() + "_" + loc.getBlockX() + "_" + loc.getBlockY() + "_" + loc.getBlockZ();
    }

    public void addGenerator(Location loc, ItemStack item) {
        Location blockLoc = loc.getBlock().getLocation();
        generatorCache.put(blockLoc, item);
    }

    public void removeGenerator(Location loc) {
        Location blockLoc = loc.getBlock().getLocation();
        generatorCache.remove(blockLoc);
    }

    public boolean isGenerator(Location loc) {
        return generatorCache.containsKey(loc.getBlock().getLocation());
    }

    public ItemStack getGeneratorItem(Location loc) {
        return generatorCache.get(loc.getBlock().getLocation());
    }

    public Map<Location, ItemStack> getCache(){
        return generatorCache;
    }
}
