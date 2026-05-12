package pl.mloodye.marriage.configuration.view;

import eu.okaeri.configs.OkaeriConfig;
import lombok.Getter;

@Getter
public class InvSeeViewConfiguration extends OkaeriConfig {

    private MainSection mainSection = new MainSection();
    @Getter public class MainSection extends OkaeriConfig {
        private String viewTitle = "Partner's Inventory";

    }


}
