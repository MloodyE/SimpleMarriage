package pl.mloodye.marriage.shared.util;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;

public class LocationUtils {

    public static boolean compareLocations(Location locationOne, Location locationTwo) {
        return locationOne.getWorld() == locationTwo.getWorld() && locationOne.getBlockX() == locationTwo.getBlockX() && locationOne.getBlockY() == locationTwo.getBlockY() && locationOne.getBlockZ() == locationTwo.getBlockZ();
    }

    public static String serialize(Location location) {
        if (location == null) return "";

        return String.join(";", location.getWorld() == null ? "null" : location.getWorld().getName(), Double.toString(location.getX()), Double.toString(location.getY()), Double.toString(location.getZ()), Float.toString(location.getYaw()), Float.toString(location.getPitch()));
    }
    public static Location deserialize(String stringLocation) {
        if (stringLocation.isEmpty()) return null;

        final String[] split = stringLocation.split(";");

        final World world = Bukkit.getWorld(split[0]);
        final double x = Double.parseDouble(split[1]);
        final double y = Double.parseDouble(split[2]);
        final double z = Double.parseDouble(split[3]);

        final float yaw = Float.parseFloat(split[4]);
        final float pitch = Float.parseFloat(split[5]);

        return new Location(world, x, y, z, yaw, pitch);
    }

}
