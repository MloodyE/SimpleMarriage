package pl.mloodye.marriage.shared.task;

import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitScheduler;

import java.util.concurrent.TimeUnit;

public class TaskDispatcher {

    public static void scheduleTask(JavaPlugin plugin, boolean async, Runnable runnable) {
        final BukkitScheduler bukkitScheduler = Bukkit.getScheduler();

        if (async) bukkitScheduler.runTaskAsynchronously(plugin, runnable);
        else bukkitScheduler.runTask(plugin, runnable);
    }

    public static void scheduleTaskLater(JavaPlugin plugin, boolean async, long delay, TimeUnit unit, Runnable runnable) {
        final BukkitScheduler bukkitScheduler = Bukkit.getScheduler();

        long delayTicks = toTicks(delay, unit);

        if (async) bukkitScheduler.runTaskLaterAsynchronously(plugin, runnable, delayTicks);
        else bukkitScheduler.runTaskLater(plugin, runnable, delayTicks);
    }
    public static void scheduleTaskLater(JavaPlugin plugin, boolean async, long delaInTicks, Runnable runnable) {
        final BukkitScheduler bukkitScheduler = Bukkit.getScheduler();

        if (async) bukkitScheduler.runTaskLaterAsynchronously(plugin, runnable, delaInTicks);
        else bukkitScheduler.runTaskLater(plugin, runnable, delaInTicks);
    }

    public static void scheduleTaskTimer(JavaPlugin plugin, boolean async, long delay, long period, TimeUnit unit, Runnable runnable) {
        final BukkitScheduler bukkitScheduler = Bukkit.getScheduler();

        long delayTicks = toTicks(delay, unit);
        long periodTicks = toTicks(period, unit);

        if (async) bukkitScheduler.runTaskTimerAsynchronously(plugin, runnable, delayTicks, periodTicks);
        else bukkitScheduler.runTaskTimer(plugin, runnable, delayTicks, periodTicks);
    }
    public static void scheduleTaskTimer(JavaPlugin plugin, boolean async, long delayInTicks, long periodInTicks, Runnable runnable) {
        final BukkitScheduler bukkitScheduler = Bukkit.getScheduler();

        if (async) bukkitScheduler.runTaskTimerAsynchronously(plugin, runnable, delayInTicks, periodInTicks);
        else bukkitScheduler.runTaskTimer(plugin, runnable, delayInTicks, periodInTicks);
    }

    private static long toTicks(long time, TimeUnit unit) {
        return switch (unit) {
            case SECONDS -> time * 20;
            case MINUTES -> time * 1200;
            case HOURS -> time * 72000;
            case DAYS -> time * 1728000;
            default -> throw new IllegalArgumentException("Unsupported TimeUnit: " + unit);
        };
    }

}