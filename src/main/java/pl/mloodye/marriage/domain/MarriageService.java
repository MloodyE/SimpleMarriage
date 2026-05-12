package pl.mloodye.marriage.domain;

import lombok.RequiredArgsConstructor;

import java.util.UUID;

@RequiredArgsConstructor
public class MarriageService {

    private final MarriageStorage marriageStorage;
    private final MarriageRepository marriageRepository;

    public Marriage create(UUID partnerOne, UUID partnerTwo) {
        final Marriage marriage = new Marriage(partnerOne, partnerTwo);

        this.marriageStorage.add(marriage);
        this.marriageRepository.save(marriage, true);
        return marriage;
    }

    public void delete(Marriage marriage) {
        Marriage findedMarriage = marriageStorage.get(marriage.getPartnerOne());
        if (findedMarriage == null) {
            findedMarriage = marriageStorage.get(marriage.getPartnerTwo());
        }

        if (findedMarriage == null) return;

        this.marriageStorage.remove(findedMarriage);
        this.marriageRepository.delete(findedMarriage);
    }

}
