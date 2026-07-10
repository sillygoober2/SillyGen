package github.sillygoober2.com.sillyGen;

import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.block.Block;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class GenCommand implements CommandExecutor, TabCompleter {

    private final SillyGen plugin;

    public GenCommand(SillyGen plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args){
        if(!(sender instanceof Player)){
            sender.sendMessage("Only players can use this command");
            return true;
        }

        Player player = (Player) sender;

        if (args.length < 1) {
            plugin.sendMessage(player,"§cUsage: /gen create [minXp] [maxXp] or /gen remove");
            return true;
        }

        String subCommand = args[0].toLowerCase();

        if (args[0].equalsIgnoreCase("create")){
            Integer minXp = null;
            Integer maxXp = null;

            if(args.length >= 3){
                try {
                    minXp = Integer.parseInt(args[1]);
                    maxXp = Integer.parseInt(args[2]);
                } catch(NumberFormatException guh) {
                    plugin.sendMessage(player, "§cXP arguments must be valid whole numbers!");
                    return true;
                }
            }
            
            handleCreate(player, minXp, maxXp);
        } else if (args[0].equalsIgnoreCase("remove")) {
            handleRemove(player);
        } else if (args[0].equalsIgnoreCase("allgens")) {

        }

        return true;
    };

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender commandSender, @NotNull Command command, @NotNull String s, @NotNull String[] args) {
        List<String> suggestions = new ArrayList<>();

        if (args.length == 1) {
            suggestions.add("create");
            suggestions.add("remove");
            suggestions.add("allgens");
        }

        return suggestions;
    }

    public boolean handleCreate(Player player, Integer min, Integer max){
        Block targetBlock = player.getTargetBlockExact(5);
        if(targetBlock == null || targetBlock.getType().isAir()){
            plugin.sendMessage(player, "§cYou must be looking at a valid block!");
            return true;
        }

        if(plugin.getDataManager().isGenerator(targetBlock.getLocation())){
            plugin.sendMessage(player, "§cThis block is already a generator! remove it first!");
            return true;
        }

        ItemStack itemHeld = player.getInventory().getItemInMainHand();
        if(itemHeld.getType().isAir()){
            plugin.sendMessage(player, "§cYou must be holding an item to assign as the drop!");
            return true;
        }

        ItemStack generatorDrop = itemHeld.clone();
        generatorDrop.setAmount(1);

        if(min != null && max != null){

            if (min < 0 || max < 0) {
                plugin.sendMessage(player, "§cXP values cannot be negative numbers!");
                return true;
            }

            if (min > max) {
                plugin.sendMessage(player, "§cMinimum XP cannot be greater than Maximum XP!");
                return true;
            }

            ItemMeta meta = generatorDrop.getItemMeta();

            if(meta != null){
                NamespacedKey minKey = new NamespacedKey(plugin, "xp_min");
                NamespacedKey maxKey = new NamespacedKey(plugin, "xp_max");

                meta.getPersistentDataContainer().set(minKey, PersistentDataType.INTEGER, min);
                meta.getPersistentDataContainer().set(maxKey, PersistentDataType.INTEGER, max);

                generatorDrop.setItemMeta(meta);
            }


            plugin.sendMessage(player,"&aCreated "+itemHeld.getType().name()+" generator with custom XP range: " + min + " to " + max);
        }
        else{
            plugin.sendMessage(player,"&aCreating standard a "+itemHeld.getType().name()+" generator with no custom XP drops.");
        }

        plugin.getDataManager().addGenerator(targetBlock.getLocation(), generatorDrop);

        return false;
    }

    public boolean handleRemove(Player player){
        Block targetBlock = player.getTargetBlockExact(5);
        if(targetBlock == null || targetBlock.getType().isAir()){
            plugin.sendMessage(player ,"§cYou must be looking at a valid block!");
            return true;
        }

        Location loc = targetBlock.getLocation();

        if(!plugin.getDataManager().isGenerator(loc)){
            plugin.sendMessage(player, "§cThis block is not a generator!");
            return true;
        }

        plugin.getDataManager().removeGenerator(loc);
        plugin.sendMessage(player,"&aSuccessfully removed generator.");
        return false;
    }

    public void getAllGens(){
        Map<Location, ItemStack> cache = plugin.getDataManager().getCache();
        for i
    }

};

