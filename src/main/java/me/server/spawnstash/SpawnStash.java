package me.server.spawnstash;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.Chest;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.Map;

public class SpawnStash extends JavaPlugin implements CommandExecutor, Listener {

    private final Map<Location, String> traps = new HashMap<>();
    private final String perm = "stash.admin";

    @Override
    public void onEnable() {
        getCommand("spawnstash").setExecutor(this);
        getServer().getPluginManager().registerEvents(this, this);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) return true;
        Player player = (Player) sender;
        if (!player.hasPermission(perm)) return true;

        Location center;
        if (args.length > 0) {
            String targetName = args[0];
            Player target = Bukkit.getPlayer(targetName);
            if (target == null) return true;
            center = target.getLocation().add(target.getLocation().getDirection().setY(0).normalize().multiply(6));
            center.setY(target.getLocation().getY() - 5);
            center = center.getBlock().getLocation();
        } else {
            center = player.getLocation().getBlock().getLocation();
        }

        Block chestBlock = center.getBlock();
        chestBlock.setType(Material.CHEST);
        if (chestBlock.getState() instanceof Chest) {
            Chest chest = (Chest) chestBlock.getState();
            Inventory inv = chest.getBlockInventory();
            inv.addItem(new ItemStack(Material.DIAMOND, 16));
            inv.addItem(new ItemStack(Material.GOLDEN_APPLE, 3));
            inv.addItem(new ItemStack(Material.NETHERITE_INGOT, 1));
            inv.addItem(new ItemStack(Material.OBSIDIAN, 32));
        }

        Block westSpawner = chestBlock.getRelative(BlockFace.WEST);
        Block eastSpawner = chestBlock.getRelative(BlockFace.EAST);
        westSpawner.setType(Material.SPAWNER);
        eastSpawner.setType(Material.SPAWNER);

        Block topCenter = chestBlock.getRelative(BlockFace.UP);
        Block topWest = westSpawner.getRelative(BlockFace.UP);
        Block topEast = eastSpawner.getRelative(BlockFace.UP);
        topCenter.setType(Material.POLISHED_DEEPSLATE);
        topWest.setType(Material.POLISHED_DEEPSLATE);
        topEast.setType(Material.POLISHED_DEEPSLATE);

        traps.put(chestBlock.getLocation(), "Sandik");
        traps.put(westSpawner.getLocation(), "Spawner");
        traps.put(eastSpawner.getLocation(), "Spawner");
        traps.put(topCenter.getLocation(), "Blok");
        traps.put(topWest.getLocation(), "Blok");
        traps.put(topEast.getLocation(), "Blok");

        return true;
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent e) {
        if (e.getAction() != Action.RIGHT_CLICK_BLOCK || e.getClickedBlock() == null) return;
        Location loc = e.getClickedBlock().getLocation();
        if (traps.containsKey(loc) && !e.getPlayer().hasPermission(perm)) {
            e.setCancelled(true);
            notifyAdmins(e.getPlayer(), traps.get(loc), loc);
        }
    }

    @EventHandler
    public void onBreak(BlockBreakEvent e) {
        Location loc = e.getBlock().getLocation();
        if (traps.containsKey(loc) && !e.getPlayer().hasPermission(perm)) {
            e.setCancelled(true);
            notifyAdmins(e.getPlayer(), traps.get(loc), loc);
        }
    }

    private void notifyAdmins(Player suspect, String type, Location loc) {
        String msg = "§c" + suspect.getName() + " §7-> §e" + type + " §8(" + loc.getBlockX() + ", " + loc.getBlockY() + ", " + loc.getBlockZ() + ")";
        for (Player p : Bukkit.getOnlinePlayers()) {
            if (p.hasPermission(perm)) {
                p.sendMessage(msg);
            }
        }
    }
}
