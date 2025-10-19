package fr.mrmicky.infinitejump;

import org.bukkit.GameMode;
import org.bukkit.World;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class JumpManager {
    private final InfiniteJump plugin;
    private volatile IJConfig cfg;
    private final Map<UUID, Integer> jumps = new HashMap<>(256);
    private final Set<UUID> enabledPlayers = new HashSet<>(256);

    public JumpManager(InfiniteJump plugin, IJConfig cfg) {
        this.plugin = plugin;
        this.cfg = cfg;
    }

    public void updateConfig(IJConfig cfg) {
        this.cfg = cfg;
    }

    public int getMaxJump(Player p) {
        if (p.hasPermission("infinitejump.infinite")) return Integer.MAX_VALUE;
        for (int i = 10; i >= 3; i--) if (p.hasPermission("infinitejump." + i)) return i;
        return 1;
    }

    public void enable(Player p) {
        UUID u = p.getUniqueId();
        enabledPlayers.add(u);
        if (shouldActive(p)) jumps.put(u, getMaxJump(p));
    }

    public void disable(Player p) {
        enabledPlayers.remove(p.getUniqueId());
        disableAuto(p);
    }

    public void disableAuto(Player p) {
        jumps.remove(p.getUniqueId());
        if (p.getGameMode() == GameMode.SURVIVAL || p.getGameMode() == GameMode.ADVENTURE) p.setAllowFlight(false);
    }

    public boolean isActive(Player p) {
        return jumps.containsKey(p.getUniqueId());
    }

    public boolean shouldActive(Player p) {
        return (p.getGameMode() == GameMode.SURVIVAL || p.getGameMode() == GameMode.ADVENTURE) && isWhitelistWorld(p.getWorld());
    }

    private boolean isWhitelistWorld(World w) {
        IJConfig c = cfg;
        if (!c.worldsWhitelist) return true;
        return c.worldsLower.contains(w.getName().toLowerCase());
    }

    public Map<UUID, Integer> getJumps() {
        return jumps;
    }

    public Set<UUID> getEnabledPlayers() {
        return enabledPlayers;
    }

    public IJConfig cfg() {
        return cfg;
    }
}
