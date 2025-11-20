package dev.rodut11.arrowfix;

import org.bukkit.Bukkit;
import org.bukkit.entity.AbstractArrow;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import com.destroystokyo.paper.event.entity.EntityRemoveFromWorldEvent;
import org.bukkit.event.entity.ProjectileLaunchEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

public class ArrowTracker implements Listener {

    private final Map<UUID, UUID> arrowOwners = new HashMap<>();
    private final Map<UUID, Boolean> arrowMovingState = new HashMap<>();
    private final JavaPlugin plugin;

    public ArrowTracker(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onLaunch(ProjectileLaunchEvent e) {
        Projectile p = e.getEntity();

        if (!(p instanceof AbstractArrow arrow)) return;
        if (arrow.getShooter() == null) return;

        if (arrow.getShooter() instanceof Player shooter) {
            arrowOwners.put(arrow.getUniqueId(), shooter.getUniqueId());
            plugin.getLogger().info("Arrow launched: " + arrow.getUniqueId() +
                    " by " + shooter.getName() + " (" + shooter.getUniqueId() + ")");
        }
    }

    @EventHandler
    public void onEntityRemoveFromWorld(EntityRemoveFromWorldEvent e) {
        Entity entity = e.getEntity();
        
        
        if (!(entity instanceof AbstractArrow arrow)) return;

        UUID arrowId = arrow.getUniqueId();
        if (arrowOwners.containsKey(arrowId)) {
            // Only remove if arrow is picked up (has passenger) or dead
            if (arrow.isDead() || arrow.getPassengers().size() > 0) {
                arrowOwners.remove(arrowId);
                arrowMovingState.remove(arrowId);
                plugin.getLogger().info("Removed arrow from tracking: " + arrowId);
            }
        }
    }

    public void tick() {
        Iterator<Map.Entry<UUID, UUID>> it = arrowOwners.entrySet().iterator();

        while (it.hasNext()) {
            Map.Entry<UUID, UUID> entry = it.next();

            UUID arrowId = entry.getKey();
            UUID ownerId = entry.getValue();

            Entity owner = Bukkit.getEntity(ownerId);
            Entity arrowEntity = Bukkit.getEntity(arrowId);
            
            if (!(arrowEntity instanceof AbstractArrow arrow)) {
                // it.remove();
                // arrowMovingState.remove(arrowId);
                // plugin.getLogger().info("Removed " + arrowId +
                // " from " + owner + " (" + ownerId + ")");
                continue;
            }

            // Restore owner if missing
            if (arrow.getShooter() == null) {
                if (owner instanceof org.bukkit.projectiles.ProjectileSource shooter) {
                    arrow.setShooter(shooter);
                    plugin.getLogger().info("Restored owner for arrow " + arrowId +
                            " to " + owner.getName() + " (" + ownerId + ")");
                }
            }

            // Track movement silently
            boolean moving = arrow.getVelocity().lengthSquared() > 0;
            arrowMovingState.put(arrowId, moving);

        }
    }

    public void cleanup() {
        arrowOwners.clear();
        arrowMovingState.clear();
    }
}
