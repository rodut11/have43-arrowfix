package dev.rodut11.arrowfix;

import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

public class Main extends JavaPlugin {

    private ArrowTracker tracker;

    @Override
    public void onEnable() {
        tracker = new ArrowTracker(this);

        Bukkit.getScheduler().runTaskTimer(this, tracker::tick, 1, 10);
        Bukkit.getPluginManager().registerEvents(tracker, this);
    }

    @Override
    public void onDisable() {
        tracker.cleanup();
    }
}
