package fr.mrmicky.infinitejump;

import org.bukkit.Particle;
import org.bukkit.Sound;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

public final class IJConfig {
    public final boolean enableOnJoin;
    public final boolean worldsWhitelist;
    public final Set<String> worldsLower;
    public final double velocity;
    public final double velocityUp;
    public final boolean soundEnable;
    public final Sound sound;
    public final float soundVolume;
    public final float soundPitch;
    public final boolean particlesEnable;
    public final Particle particle;
    public final int particleAmount;
    public final String msgActivated;
    public final String msgDisabled;

    public IJConfig(InfiniteJump plugin) {
        boolean onJoin = plugin.getConfig().getBoolean("EnableOnJoin");
        boolean wl = plugin.getConfig().getBoolean("WorldsWhitelist");
        Set<String> wlSet = new HashSet<>();
        for (String s : plugin.getConfig().getStringList("Worlds")) wlSet.add(s.toLowerCase());
        double vel = plugin.getConfig().getDouble("Velocity");
        double velUp = plugin.getConfig().getDouble("VelocityUp");
        boolean sndEn = plugin.getConfig().getBoolean("Sound.Enable");
        Sound snd;
        try {
            snd = Sound.valueOf(plugin.getConfig().getString("Sound.Sound"));
        } catch (Exception e) {
            snd = Sound.ENTITY_BAT_TAKEOFF;
        }
        float vol = (float) plugin.getConfig().getDouble("Sound.Volume");
        float pit = (float) plugin.getConfig().getDouble("Sound.Pitch");
        boolean partEn = plugin.getConfig().getBoolean("Particles.Enable");
        Particle par;
        try {
            par = Particle.valueOf(plugin.getConfig().getString("Particles.Particle"));
        } catch (Exception e) {
            par = Particle.CRIT_MAGIC;
        }
        int amt = plugin.getConfig().getInt("Particles.Amount");
        String act = plugin.getConfig().getString("Messages.Activated", "&aInfinite Jump activated");
        String dis = plugin.getConfig().getString("Messages.Disabled", "&cInfinite Jump disabled");
        enableOnJoin = onJoin;
        worldsWhitelist = wl;
        worldsLower = Collections.unmodifiableSet(wlSet);
        velocity = vel;
        velocityUp = velUp;
        soundEnable = sndEn;
        sound = snd;
        soundVolume = vol;
        soundPitch = pit;
        particlesEnable = partEn;
        particle = par;
        particleAmount = amt;
        msgActivated = act;
        msgDisabled = dis;
    }
}
