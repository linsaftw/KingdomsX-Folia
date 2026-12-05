package org.kingdoms.platform.folia;

import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.concurrent.CompletableFuture;
import java.util.function.BooleanSupplier;

public final class FoliaUtil {
    private FoliaUtil() {}

    public static boolean isFoliaSupported() {
        // https://docs.papermc.io/paper/dev/folia-support/#checking-for-folia
        try {
            Class.forName("io.papermc.paper.threadedregions.RegionizedServer");
            return true;
        } catch (ClassNotFoundException e) {
            return false;
        }
    }

    public static CompletableFuture<Boolean> teleport(Entity entity, Entity location) {
        return entity.teleportAsync(location.getLocation());
    }

    public static CompletableFuture<Boolean> teleport(Entity entity, Location location) {
        return entity.teleportAsync(location);
    }

    /**
     * Repeats {@code step} every {@code period} ticks on the entity's own thread: the entity scheduler on Folia,
     * the global Bukkit scheduler elsewhere. Returning {@code true} from {@code step} cancels the repetition.
     * BukkitRunnable/Bukkit.getScheduler() throw UnsupportedOperationException on Folia, so never use them directly.
     */
    public static void runRepeatingOnEntity(Plugin plugin, Entity entity, long delay, long period, BooleanSupplier step) {
        if (isFoliaSupported()) {
            entity.getScheduler().runAtFixedRate(plugin, task -> {
                if (step.getAsBoolean()) task.cancel();
            }, null, Math.max(1L, delay), period);
        } else {
            new BukkitRunnable() {
                @Override
                public void run() {
                    if (step.getAsBoolean()) cancel();
                }
            }.runTaskTimer(plugin, delay, period);
        }
    }
}
