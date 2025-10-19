package fr.mrmicky.infinitejump;

import org.bukkit.plugin.java.JavaPlugin;

import java.util.Objects;

public final class InfiniteJump extends JavaPlugin {
    private JumpManager jumpManager;
    private IJConfig cached;

    public void onEnable() {
        saveDefaultConfig();
        cached = new IJConfig(this);
        jumpManager = new JumpManager(this, cached);
        Objects.requireNonNull(getCommand("infinitejump")).setExecutor(new CommandInfiniteJump(this));
        getServer().getPluginManager().registerEvents(new JumpListener(this), this);
    }

    public void onDisable() {
        if (jumpManager != null) getServer().getOnlinePlayers().forEach(jumpManager::disable);
    }

    public void reloadPluginConfig() {
        reloadConfig();
        cached = new IJConfig(this);
        if (jumpManager != null) jumpManager.updateConfig(cached);
    }

    public JumpManager getJumpManager() {
        return jumpManager;
    }

    public IJConfig cfg() {
        return cached;
    }
}
