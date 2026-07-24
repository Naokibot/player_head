package com.sagakenichi.playerheadslite;

import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

public final class PlayerHeadsLitePlugin extends JavaPlugin {

    private HeadFactory headFactory;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        this.headFactory = new HeadFactory();

        PHeadCommand pHeadCommand = new PHeadCommand(this, headFactory);
        PluginCommand command = getCommand("phead");
        if (command == null) {
            throw new IllegalStateException("Command 'phead' is missing from plugin.yml");
        }

        command.setExecutor(pHeadCommand);
        command.setTabCompleter(pHeadCommand);

        getServer().getPluginManager().registerEvents(
                new PlayerDeathListener(this, headFactory),
                this
        );

        getLogger().info("PlayerHeadsLite has been enabled.");
    }

    public HeadFactory getHeadFactory() {
        return headFactory;
    }
}
