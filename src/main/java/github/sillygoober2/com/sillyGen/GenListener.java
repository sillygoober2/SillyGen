package github.sillygoober2.com.sillyGen;

import io.papermc.paper.event.block.BlockBreakBlockEvent;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

import java.util.HashMap;
import java.util.Random;
import java.util.concurrent.ThreadLocalRandom;

public class GenListener implements Listener {

    public SillyGen plugin;
    private final Random random = new Random();

    public GenListener(SillyGen plugin){
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.NORMAL, ignoreCancelled = true)
    public void onBlockBreak(BlockBreakEvent event){
        Block block = event.getBlock();
        Location location = block.getLocation();

        if(plugin.getDataManager().isGenerator(location)){
            event.setDropItems(false);
            event.setExpToDrop(0);

            ItemStack dropItem = plugin.getDataManager().getGeneratorItem(location);
            if(dropItem != null){
                Player player = event.getPlayer();

                ItemStack tool = player.getInventory().getItemInMainHand();

                if (block.getBlockData().requiresCorrectToolForDrops()) {
                    if (block.getDrops(tool).isEmpty()) {
                        // Tool is too weak
                        resetBlock(block);
                        return;
                    }
                }

                int fortuneLevel = tool.getEnchantmentLevel(Enchantment.FORTUNE);

                ItemStack finalDrop = dropItem.clone();
                int dropAmount = calculateFortuneDrops(fortuneLevel);
                finalDrop.setAmount(dropAmount);

                HashMap<Integer, ItemStack> overflowItems = player.getInventory().addItem(finalDrop);

                if (!overflowItems.isEmpty()) {
                    plugin.sendMessage(player,"&cInventory Full!");

                    player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 1.0f, 1.0f);
                    resetBlock(block);
                    return;
                }

                ItemMeta meta = finalDrop.getItemMeta();
                if (meta != null) {
                    PersistentDataContainer pdc = meta.getPersistentDataContainer();
                    NamespacedKey minKey = new NamespacedKey(plugin, "xp_min");
                    NamespacedKey maxKey = new NamespacedKey(plugin, "xp_max");
                    if (pdc.has(minKey, PersistentDataType.INTEGER) && pdc.has(maxKey, PersistentDataType.INTEGER)) {
                        Integer min = pdc.get(minKey, PersistentDataType.INTEGER);
                        Integer max = pdc.get(maxKey, PersistentDataType.INTEGER);

                        if (min != null && max != null) {
                            int randomXp = random.nextInt(min, max + 1);

                            if (randomXp > 0) {
                                player.giveExp(randomXp);
                            }
                        }
                    }
                }

            }

            resetBlock(block);
        }
    }

    private void resetBlock(Block block){
        Material originalMaterial = block.getType();
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            block.setType(originalMaterial);
        }, 1L);
    }

    private int calculateFortuneDrops(int level) {
        if (level <= 0) {
            return 1;
        }
        return 1 + random.nextInt(level + 1);
    }
}
