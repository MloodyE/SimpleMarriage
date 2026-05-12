package pl.mloodye.marriage.domain;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class MarriageStorage {

    private final Map<UUID, Marriage> marriageByPartner = new ConcurrentHashMap<>();

    public void add(Marriage marriage) {
        this.marriageByPartner.put(marriage.getPartnerOne(), marriage);
        this.marriageByPartner.put(marriage.getPartnerTwo(), marriage);
    }

    public void remove(Marriage marriage) {
        this.marriageByPartner.remove(marriage.getPartnerOne());
        this.marriageByPartner.remove(marriage.getPartnerTwo());
    }

    public Marriage get(UUID partnerUniqueId) {
        return this.marriageByPartner.get(partnerUniqueId);
    }

    public boolean contains(UUID partnerUniqueId) {
        return this.marriageByPartner.containsKey(partnerUniqueId);
    }

    public Map<UUID, Marriage> getMarriageMap() {
        return marriageByPartner;
    }

}
