package pl.mloodye.marriage.playerdata;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class PlayerDataCache {

    private final List<ProposalEntry> pendingProposals = new ArrayList<>();
    private Instant divorceConfirmationExpiresAt;

    private record ProposalEntry(UUID targetUniqueId, Instant expiresAt) {}

    public void addProposal(UUID targetUniqueId, Duration duration) {
        this.pendingProposals.add(new ProposalEntry(targetUniqueId, Instant.now().plus(duration)));
    }
    public boolean hasActiveProposalTo(UUID targetUniqueId) {
        this.pendingProposals.removeIf(entry -> Instant.now().isAfter(entry.expiresAt()));
        return this.pendingProposals.stream().anyMatch(entry -> entry.targetUniqueId().equals(targetUniqueId));
    }
    public void removeProposal(UUID targetUniqueId) {
        this.pendingProposals.removeIf(entry -> entry.targetUniqueId().equals(targetUniqueId));
    }

    public void addDivorceConfirmation(Duration duration) {
        this.divorceConfirmationExpiresAt = Instant.now().plus(duration);
    }
    public boolean hasActiveDivorceConfirmation() {
        if (this.divorceConfirmationExpiresAt == null) return false;
        if (Instant.now().isAfter(this.divorceConfirmationExpiresAt)) {
            this.divorceConfirmationExpiresAt = null;
            return false;
        }
        return true;
    }
    public void clearDivorceConfirmation() {
        this.divorceConfirmationExpiresAt = null;
    }

}
