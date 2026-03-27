package com.eaglestudios;

import com.eaglestudios.data.Arena;
import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.Arrays;

@RequiredArgsConstructor
public class GuiManager {

    private final LuckyBlockRace plugin;

    public void openArenaSelector(Player player) {
        Inventory inventory = Bukkit.createInventory(null, 27, ChatColor.GOLD + "Select Arena");

        int slot = 0;
        for (Arena arena : plugin.getArenaManager().getArenas()) {
            if (slot >= 27) break;

            ItemStack item = new ItemStack(Material.GRASS_BLOCK);
            ItemMeta meta = item.getItemMeta();
            meta.setDisplayName(ChatColor.YELLOW + arena.getDisplayName());
            meta.setLore(Arrays.asList(
                ChatColor.GRAY + "Status: " + (arena.isEnabled() ? ChatColor.GREEN + "Enabled" : ChatColor.RED + "Disabled"),
                ChatColor.GRAY + "Checkpoints: " + arena.getCheckpoints().size(),
                ChatColor.GRAY + "Lucky Blocks: " + arena.getLuckyBlockLocations().size()
            ));
            item.setItemMeta(meta);

            inventory.setItem(slot++, item);
        }

        player.openInventory(inventory);
    }

    public void openSetupGUI(Player player, Arena arena) {
        Inventory inventory = Bukkit.createInventory(null, 27, ChatColor.GOLD + "Setup: " + arena.getName());

        ItemStack spawnItem = new ItemStack(Material.COMPASS);
        ItemMeta spawnMeta = spawnItem.getItemMeta();
        spawnMeta.setDisplayName(ChatColor.GREEN + "Set Spawn Location");
        spawnItem.setItemMeta(spawnMeta);
        inventory.setItem(0, spawnItem);

        ItemStack lobbyItem = new ItemStack(Material.BEDROCK);
        ItemMeta lobbyMeta = lobbyItem.getItemMeta();
        lobbyMeta.setDisplayName(ChatColor.BLUE + "Set Lobby Location");
        lobbyItem.setItemMeta(lobbyMeta);
        inventory.setItem(1, lobbyItem);

        ItemStack checkpointItem = new ItemStack(Material.STONE_BUTTON);
        ItemMeta checkpointMeta = checkpointItem.getItemMeta();
        checkpointMeta.setDisplayName(ChatColor.YELLOW + "Add Checkpoint");
        checkpointItem.setItemMeta(checkpointMeta);
        inventory.setItem(2, checkpointItem);

        ItemStack luckyBlockItem = new ItemStack(Material.SPONGE);
        ItemMeta luckyMeta = luckyBlockItem.getItemMeta();
        luckyMeta.setDisplayName(ChatColor.GOLD + "Add Lucky Block");
        luckyBlockItem.setItemMeta(luckyMeta);
        inventory.setItem(3, luckyBlockItem);

        ItemStack toggleItem = new ItemStack(arena.isEnabled() ? Material.GREEN_WOOL : Material.RED_WOOL);
        ItemMeta toggleMeta = toggleItem.getItemMeta();
        toggleMeta.setDisplayName(ChatColor.AQUA + "Toggle Arena");
        toggleItem.setItemMeta(toggleMeta);
        inventory.setItem(4, toggleItem);

        ItemStack saveItem = new ItemStack(Material.WRITABLE_BOOK);
        ItemMeta saveMeta = saveItem.getItemMeta();
        saveMeta.setDisplayName(ChatColor.GREEN + "Save Arena");
        saveItem.setItemMeta(saveMeta);
        inventory.setItem(26, saveItem);

        player.openInventory(inventory);
    }
}