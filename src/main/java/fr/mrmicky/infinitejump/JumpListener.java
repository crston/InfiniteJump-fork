package fr.mrmicky.infinitejump;

import fr.mrmicky.infinitejump.event.JumpStartEvent;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.*;
import org.bukkit.util.Vector;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class JumpListener implements Listener {
    private final InfiniteJump plugin;
    private final JumpManager jm;
    private final Map<UUID, Boolean> wasOnGround = new HashMap<>(256);
    private final Vector tmp = new Vector();

    public JumpListener(InfiniteJump plugin) {
        this.plugin = plugin;
        this.jm = plugin.getJumpManager();
        Bukkit.getOnlinePlayers().forEach(this::handleJoin);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPlayerMove(PlayerMoveEvent e) {
        Player p = e.getPlayer();
        if (p.getGameMode() == GameMode.CREATIVE) return;
        if (!jm.isActive(p)) return;
        UUID uuid = p.getUniqueId();
        boolean prevGround = wasOnGround.getOrDefault(uuid, true);
        boolean currGround = p.isOnGround();
        if (!prevGround && currGround) {
            p.setAllowFlight(false);
            p.setFlying(false);
            Bukkit.getScheduler().runTask(plugin, () -> {
                if (jm.isActive(p)) {
                    jm.getJumps().put(uuid, jm.getMaxJump(p));
                    if (p.getGameMode() == GameMode.SURVIVAL || p.getGameMode() == GameMode.ADVENTURE) {
                        p.setAllowFlight(true);
                        p.setFlying(false);
                    }
                }
            });
        }
        wasOnGround.put(uuid, currGround);
    }

    @EventHandler(ignoreCancelled = true)
    public void onPlayerToggleFlight(PlayerToggleFlightEvent e) {
        Player p = e.getPlayer();
        if (p.getGameMode() == GameMode.CREATIVE) return;
        if (!jm.isActive(p)) {
            e.setCancelled(true);
            p.setAllowFlight(false);
            p.setFlying(false);
            return;
        }
        UUID uuid = p.getUniqueId();
        int jumpsLeft = jm.getJumps().getOrDefault(uuid, 0);
        if (jumpsLeft <= 0 || !p.getAllowFlight()) {
            e.setCancelled(true);
            p.setAllowFlight(false);
            p.setFlying(false);
            return;
        }
        e.setCancelled(true);
        p.setAllowFlight(false);
        p.setFlying(false);
        IJConfig c = jm.cfg();
        double h = c.velocity;
        double v = c.velocityUp;
        Vector dir = p.getLocation().getDirection();
        tmp.setX(dir.getX()).setY(0).setZ(dir.getZ()).normalize().multiply(h).setY(v);
        p.setVelocity(tmp);
        int newJumps = jumpsLeft - 1;
        jm.getJumps().put(uuid, newJumps);
        if (newJumps > 0) {
            Bukkit.getScheduler().runTask(plugin, () -> {
                if (jm.isActive(p) && (p.getGameMode() == GameMode.SURVIVAL || p.getGameMode() == GameMode.ADVENTURE)) p.setAllowFlight(true);
            });
        }
        Bukkit.getPluginManager().callEvent(new JumpStartEvent(p));
        if (c.soundEnable) {
            Sound s = c.sound;
            p.getWorld().playSound(p.getLocation(), s, c.soundVolume, c.soundPitch);
        }
        if (c.particlesEnable) {
            Particle par = c.particle;
            int amt = c.particleAmount;
            for (Player t : Bukkit.getOnlinePlayers()) {
                if (t.getWorld() == p.getWorld() && t.getLocation().distanceSquared(p.getLocation()) <= 65536 && (p == null || t.canSee(p))) {
                    t.spawnParticle(par, p.getLocation(), amt);
                }
            }
        }
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent e) {
        handleJoin(e.getPlayer());
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent e) {
        jm.disable(e.getPlayer());
        wasOnGround.remove(e.getPlayer().getUniqueId());
    }

    @EventHandler
    public void onPlayerChangedWorld(PlayerChangedWorldEvent e) {
        reloadPlayer(e.getPlayer());
    }

    @EventHandler
    public void onPlayerGameModeChange(PlayerGameModeChangeEvent e) {
        reloadPlayer(e.getPlayer());
    }

    @EventHandler
    public void onPlayerRespawn(PlayerRespawnEvent e) {
        Player p = e.getPlayer();
        Bukkit.getScheduler().runTask(plugin, () -> reloadPlayer(p));
    }

    private void handleJoin(Player p) {
        if (p.getGameMode() == GameMode.CREATIVE) {
            p.setAllowFlight(true);
            wasOnGround.remove(p.getUniqueId());
            return;
        }
        IJConfig c = jm.cfg();
        if (c.enableOnJoin && p.hasPermission("infinitejump.use") && (p.getGameMode() == GameMode.SURVIVAL || p.getGameMode() == GameMode.ADVENTURE)) {
            jm.enable(p);
            if (p.isOnGround()) {
                p.setAllowFlight(true);
                p.setFlying(false);
            }
        }
    }

    private void reloadPlayer(Player p) {
        if (p.getGameMode() == GameMode.CREATIVE) {
            p.setAllowFlight(true);
            wasOnGround.remove(p.getUniqueId());
            return;
        }
        UUID uuid = p.getUniqueId();
        if (jm.getEnabledPlayers().contains(uuid)) {
            jm.disableAuto(p);
            if (p.hasPermission("infinitejump.use") && (p.getGameMode() == GameMode.SURVIVAL || p.getGameMode() == GameMode.ADVENTURE)) {
                jm.enable(p);
                if (p.isOnGround()) {
                    p.setAllowFlight(true);
                    p.setFlying(false);
                }
            }
        }
        wasOnGround.remove(uuid);
    }
}
