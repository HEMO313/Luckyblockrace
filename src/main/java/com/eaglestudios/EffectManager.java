package com.eaglestudios;

import com.cryptomorin.xseries.XMaterial;
import com.cryptomorin.xseries.XPotion;
import com.cryptomorin.xseries.XSound;
import org.bukkit.ChatColor;
import org.bukkit.Color;
import org.bukkit.FireworkEffect;
import org.bukkit.Location;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Firework;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.FireworkMeta;

import java.util.Random;

public class EffectManager {

    private final LuckyBlockRace plugin;
    private final Random random;

    public EffectManager(LuckyBlockRace plugin) {
        this.plugin = plugin;
        this.random = new Random();
    }

    public void triggerRandomEffect(Player player, Location location) {
        int effectType = random.nextInt(10);

        switch (effectType) {
            case 0:
                XPotion.matchXPotion("SPEED").map(xp -> xp.buildPotionEffect(100, 1)).ifPresent(player::addPotionEffect);
                player.sendMessage(ChatColor.GREEN + "Speed boost!");
                XSound.matchXSound("ENTITY_EXPERIENCE_ORB_PICKUP").ifPresent(s -> s.play(player));
                break;

            case 1:
                XPotion.matchXPotion("JUMP_BOOST").map(xp -> xp.buildPotionEffect(100, 1)).ifPresent(player::addPotionEffect);
                player.sendMessage(ChatColor.AQUA + "Jump boost!");
                XSound.matchXSound("ENTITY_BAT_TAKEOFF").ifPresent(s -> s.play(player));
                break;

            case 2:
                XPotion.matchXPotion("REGENERATION").map(xp -> xp.buildPotionEffect(60, 0)).ifPresent(player::addPotionEffect);
                player.sendMessage(ChatColor.RED + "Health regeneration!");
                XSound.matchXSound("ENTITY_PLAYER_BURP").ifPresent(s -> s.play(player));
                break;

            case 3:
                Location newLoc = player.getLocation().add(player.getLocation().getDirection().multiply(5));
                newLoc.setY(player.getLocation().getY());
                player.teleport(newLoc);
                player.sendMessage(ChatColor.LIGHT_PURPLE + "Teleported forward!");
                XSound.matchXSound("ENTITY_ENDERMAN_TELEPORT").ifPresent(s -> s.play(player));
                break;

            case 4:
                giveRandomItem(player);
                player.sendMessage(ChatColor.YELLOW + "Got a random item!");
                XSound.matchXSound("ENTITY_ITEM_PICKUP").ifPresent(s -> s.play(player));
                break;

            case 5:
                player.damage(2.0);
                player.sendMessage(ChatColor.DARK_RED + "Ouch! Took damage!");
                XSound.matchXSound("ENTITY_PLAYER_HURT").ifPresent(s -> s.play(player));
                break;

            case 6:
                XPotion.matchXPotion("SLOWNESS").map(xp -> xp.buildPotionEffect(80, 0)).ifPresent(player::addPotionEffect);
                player.sendMessage(ChatColor.DARK_BLUE + "Slowness!");
                XSound.matchXSound("ENTITY_SPIDER_AMBIENT").ifPresent(s -> s.play(player));
                break;

            case 7:
                XPotion.matchXPotion("LEVITATION").map(xp -> xp.buildPotionEffect(40, 0)).ifPresent(player::addPotionEffect);
                player.sendMessage(ChatColor.GRAY + "Floating uncontrollably!");
                XSound.matchXSound("ENTITY_BLAZE_AMBIENT").ifPresent(s -> s.play(player));
                break;

            case 8:
                spawnFirework(location);
                player.sendMessage(ChatColor.GOLD + "Firework display!");
                break;

            case 9:
                player.sendMessage(ChatColor.LIGHT_PURPLE + "Nothing happened!");
                break;
        }
    }

    private void giveRandomItem(Player player) {
        int itemType = random.nextInt(5);
        ItemStack item = null;

        switch (itemType) {
            case 0:
                item = XMaterial.matchXMaterial("DIAMOND").map(XMaterial::parseItem).orElse(null);
                break;
            case 1:
                item = XMaterial.matchXMaterial("IRON_INGOT").map(XMaterial::parseItem).orElse(null);
                if (item != null) item.setAmount(5);
                break;
            case 2:
                item = XMaterial.matchXMaterial("GOLD_INGOT").map(XMaterial::parseItem).orElse(null);
                if (item != null) item.setAmount(3);
                break;
            case 3:
                item = XMaterial.matchXMaterial("APPLE").map(XMaterial::parseItem).orElse(null);
                if (item != null) item.setAmount(5);
                break;
            case 4:
                item = XMaterial.matchXMaterial("ARROW").map(XMaterial::parseItem).orElse(null);
                if (item != null) item.setAmount(10);
                break;
        }

        if (item != null) {
            player.getInventory().addItem(item);
        }
    }

    private void spawnFirework(Location location) {
        if (location.getWorld() == null) {
            return;
        }
        Firework firework = (Firework) location.getWorld().spawnEntity(location, EntityType.FIREWORK_ROCKET);
        FireworkMeta meta = firework.getFireworkMeta();

        FireworkEffect effect = FireworkEffect.builder()
                .with(FireworkEffect.Type.BALL)
                .withColor(Color.RED, Color.YELLOW, Color.BLUE)
                .withFade(Color.PURPLE, Color.ORANGE)
                .flicker(random.nextBoolean())
                .trail(random.nextBoolean())
                .build();

        meta.addEffect(effect);
        meta.setPower(1);
        firework.setFireworkMeta(meta);
    }
}