package com.eaglestudios;

import com.cryptomorin.xseries.XMaterial;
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

            Material mat = XMaterial.matchXMaterial("GRASS_BLOCK").map(XMaterial::parseMaterial).orElse(Material.STONE);
            ItemStack item = new ItemStack(mat);
            ItemMeta meta = item.getItemMeta();
            if (meta != null) {
                meta.setDisplayName(ChatColor.YELLOW + arena.getDisplayName());
                meta.setLore(Arrays.asList(
                    ChatColor.GRAY + "Status: " + (arena.isEnabled() ? ChatColor.GREEN + "Enabled" : ChatColor.RED + "Disabled"),
                    ChatColor.GRAY + "Checkpoints: " + arena.getCheckpoints().size(),
                    ChatColor.GRAY + "Lucky Blocks: " + arena.getLuckyBlockLocations().size()
                ));
                item.setItemMeta(meta);
            }

            inventory.setItem(slot++, item);
        }

        player.openInventory(inventory);
    }

    public void openSetupGUI(Player player, Arena arena) {
        Inventory inventory = Bukkit.createInventory(null, 27, ChatColor.GOLD + "Setup: " + arena.getName());

        Material compassMat = XMaterial.matchXMaterial("COMPASS").map(XMaterial::parseMaterial).orElse(Material.STONE);
        ItemStack spawnItem = new ItemStack(compassMat);
        ItemMeta spawnMeta = spawnItem.getItemMeta();
        if (spawnMeta != null) {
            spawnMeta.setDisplayName(ChatColor.GREEN + "Set Spawn Location");
            spawnItem.setItemMeta(spawnMeta);
        }
        inventory.setItem(0, spawnItem);

        Material bedrockMat = XMaterial.matchXMaterial("BEDROCK").map(XMaterial::parseMaterial).orElse(Material.STONE);
        ItemStack lobbyItem = new ItemStack(bedrockMat);
        ItemMeta lobbyMeta = lobbyItem.getItemMeta();
        if (lobbyMeta != null) {
            lobbyMeta.setDisplayName(ChatColor.BLUE + "Set Lobby Location");
            lobbyItem.setItemMeta(lobbyMeta);
        }
        inventory.setItem(1, lobbyItem);

        Material buttonMat = XMaterial.matchXMaterial("STONE_BUTTON").map(XMaterial::parseMaterial).orElse(Material.STONE);
        ItemStack checkpointItem = new ItemStack(buttonMat);
        ItemMeta checkpointMeta = checkpointItem.getItemMeta();
        if (checkpointMeta != null) {
            checkpointMeta.setDisplayName(ChatColor.YELLOW + "Add Checkpoint");
            checkpointItem.setItemMeta(checkpointMeta);
        }
        inventory.setItem(2, checkpointItem);

        Material spongeMat = XMaterial.matchXMaterial("SPONGE").map(XMaterial::parseMaterial).orElse(Material.STONE);
        ItemStack luckyBlockItem = new ItemStack(spongeMat);
        ItemMeta luckyMeta = luckyBlockItem.getItemMeta();
        if (luckyMeta != null) {
            luckyMeta.setDisplayName(ChatColor.GOLD + "Add Lucky Block");
            luckyBlockItem.setItemMeta(luckyMeta);
        }
        inventory.setItem(3, luckyBlockItem);

        String woolName = arena.isEnabled() ? "GREEN_WOOL" : "RED_WOOL";
        Material woolMat = XMaterial.matchXMaterial(woolName).map(XMaterial::parseMaterial).orElse(Material.STONE);
        ItemStack toggleItem = new ItemStack(woolMat);
        ItemMeta toggleMeta = toggleItem.getItemMeta();
        if (toggleMeta != null) {
            toggleMeta.setDisplayName(ChatColor.AQUA + "Toggle Arena");
            toggleItem.setItemMeta(toggleMeta);
        }
        inventory.setItem(4, toggleItem);

        Material bookMat = XMaterial.matchXMaterial("WRITABLE_BOOK").map(XMaterial::parseMaterial).orElse(Material.STONE);
        ItemStack saveItem = new ItemStack(bookMat);
        ItemMeta saveMeta = saveItem.getItemMeta();
        if (saveMeta != null) {
            saveMeta.setDisplayName(ChatColor.GREEN + "Save Arena");
            saveItem.setItemMeta(saveMeta);
        }
        inventory.setItem(26, saveItem);

        player.openInventory(inventory);
    }
}