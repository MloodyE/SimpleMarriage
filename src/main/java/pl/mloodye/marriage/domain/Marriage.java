package pl.mloodye.marriage.domain;

import lombok.Getter;
import lombok.Setter;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import pl.mloodye.marriage.shared.util.LocationUtils;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.util.UUID;

@Getter @Setter
public class Marriage {

    private final UUID partnerOne, partnerTwo;
    private final Instant timeOfCreation;

    private Location homeLocation;

    public Marriage(UUID partnerOne, UUID partnerTwo) {
        this.partnerOne = partnerOne;
        this.partnerTwo = partnerTwo;
        this.timeOfCreation = Instant.now();
    }

    public Marriage(ResultSet resultSet) throws SQLException {
        this.partnerOne = UUID.fromString(resultSet.getString("partnerOne"));
        this.partnerTwo = UUID.fromString(resultSet.getString("partnerTwo"));
        this.timeOfCreation = Instant.ofEpochMilli(resultSet.getLong("timeOfCreation"));

        this.homeLocation = LocationUtils.deserialize(resultSet.getString("homeLocation"));
    }

    public UUID getPartnerUniqueId(UUID requestedBy) {
        if (requestedBy.toString().equalsIgnoreCase(this.partnerOne.toString())) return this.partnerTwo;
        else return this.partnerOne;
    }
    public Player getPartner(Player requestedBy) {
        if (requestedBy.getUniqueId().toString().equalsIgnoreCase(this.partnerOne.toString())) return Bukkit.getPlayer(this.partnerTwo);
        else return Bukkit.getPlayer(this.partnerOne);
    }

    public boolean hasHome() {
        return this.homeLocation != null;
    }

}
