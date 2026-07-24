package com.sagakenichi.playerheadslite;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.profile.PlayerProfile;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public final class PHeadCommand implements CommandExecutor, TabCompleter {

    private static final String PERMISSION = "playerheads.use";

    private final PlayerHeadsLitePlugin plugin;
    private final HeadFactory headFactory;

    public PHeadCommand(PlayerHeadsLitePlugin plugin, HeadFactory headFactory) {
        this.plugin = plugin;
        this.headFactory = headFactory;
    }

    @Override
    public boolean onCommand(
            CommandSender sender,
            Command command,
            String label,
            String[] args
    ) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("[PlayerHeadsLite] このコマンドはゲーム内のプレイヤーのみ実行できます。");
            return true;
        }

        if (!player.hasPermission(PERMISSION)) {
            player.sendMessage(ChatColor.RED + "このコマンドを実行する権限がありません。");
            return true;
        }

        if (args.length != 1) {
            player.sendMessage(ChatColor.YELLOW + "使い方: /phead <プレイヤー名>");
            return true;
        }

        String targetName = args[0].trim();
        if (!isValidPlayerName(targetName)) {
            player.sendMessage(ChatColor.RED + "プレイヤー名は1～16文字の英数字または_で指定してください。");
            return true;
        }

        /*
         * If the target is online, its PlayerProfile is already available and
         * normally contains the current skin information, so no external lookup
         * is needed.
         */
        Player onlineTarget = Bukkit.getPlayerExact(targetName);
        if (onlineTarget != null) {
            giveHead(player, onlineTarget.getPlayerProfile(), onlineTarget.getName());
            return true;
        }

        /*
         * For an offline player name, create a profile and update it asynchronously.
         * PlayerProfile#update may perform an outgoing lookup, so it must not be
         * synchronously waited on from the server thread.
         */
        PlayerProfile initialProfile = Bukkit.createPlayerProfile(targetName);

        player.sendMessage(
                ChatColor.GRAY + targetName + " のスキン情報を取得しています..."
        );

        initialProfile.update().whenComplete((updatedProfile, throwable) ->
                Bukkit.getScheduler().runTask(plugin, () -> {
                    if (!player.isOnline()) {
                        return;
                    }

                    /*
                     * If the remote profile update failed, fall back to the
                     * name-only profile. SkullMeta accepts a profile containing
                     * a name and the server may still resolve it later.
                     */
                    PlayerProfile profileToUse = throwable == null && updatedProfile != null
                            ? updatedProfile
                            : initialProfile;

                    try {
                        giveHead(player, profileToUse, targetName);

                        if (throwable != null) {
                            plugin.getLogger().warning(
                                    "Could not fully update PlayerProfile for "
                                            + targetName + ": " + throwable.getMessage()
                            );
                            player.sendMessage(
                                    ChatColor.YELLOW
                                            + "スキン情報の完全な取得には失敗しましたが、名前情報を使って頭を作成しました。"
                            );
                        }
                    } catch (RuntimeException exception) {
                        plugin.getLogger().warning(
                                "Failed to create head for "
                                        + targetName + ": " + exception.getMessage()
                        );
                        player.sendMessage(
                                ChatColor.RED + "プレイヤーの頭を作成できませんでした。"
                        );
                    }
                })
        );

        return true;
    }

    private void giveHead(Player receiver, PlayerProfile profile, String displayName) {
        ItemStack head = headFactory.createHead(profile, displayName);
        headFactory.giveOrDrop(receiver, head);

        receiver.sendMessage(
                ChatColor.GREEN + displayName + " の頭を受け取りました。"
        );
    }

    private boolean isValidPlayerName(String name) {
        return name.matches("[A-Za-z0-9_]{1,16}");
    }

    @Override
    public List<String> onTabComplete(
            CommandSender sender,
            Command command,
            String alias,
            String[] args
    ) {
        if (!(sender instanceof Player player) || !player.hasPermission(PERMISSION)) {
            return Collections.emptyList();
        }

        if (args.length != 1) {
            return Collections.emptyList();
        }

        String prefix = args[0].toLowerCase(Locale.ROOT);
        List<String> matches = new ArrayList<>();

        for (Player online : Bukkit.getOnlinePlayers()) {
            if (online.getName().toLowerCase(Locale.ROOT).startsWith(prefix)) {
                matches.add(online.getName());
            }
        }

        return matches;
    }
}
