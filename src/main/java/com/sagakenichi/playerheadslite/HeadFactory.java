package com.sagakenichi.playerheadslite;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.profile.PlayerProfile;

import java.util.Map;

public final class HeadFactory {

    /**
     * Creates one PLAYER_HEAD using the supplied PlayerProfile.
     *
     * @param profile the profile whose skin should be used
     * @param playerName the name shown in the item display name
     * @return a player head ItemStack
     */
    public ItemStack createHead(PlayerProfile profile, String playerName) {
        ItemStack head = new ItemStack(Material.PLAYER_HEAD, 1);

        if (!(head.getItemMeta() instanceof SkullMeta skullMeta)) {
            throw new IllegalStateException("PLAYER_HEAD did not provide SkullMeta.");
        }

        skullMeta.setOwnerProfile(profile);
        skullMeta.setDisplayName(ChatColor.YELLOW + playerName + " の頭");
        head.setItemMeta(skullMeta);

        return head;
    }

    /**
     * Gives the item to the player. Any leftovers are dropped at the player's feet.
     */
    public void giveOrDrop(Player player, ItemStack item) {
        Map<Integer, ItemStack> leftovers = player.getInventory().addItem(item);

        for (ItemStack leftover : leftovers.values()) {
            player.getWorld().dropItemNaturally(player.getLocation(), leftover);
        }
    }
}
