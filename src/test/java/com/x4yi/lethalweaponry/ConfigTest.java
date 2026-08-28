package com.x4yi.lethalweaponry;
import com.x4yi.lethalweaponry.client.gui.ConfigSection;
import com.x4yi.lethalweaponry.config.ChainBladeConfig;
import com.x4yi.lethalweaponry.config.WarHammerConfig;
import com.x4yi.lethalweaponry.config.KatanaConfig;
import com.x4yi.lethalweaponry.config.ScytheConfig;
public class ConfigTest {
    public static void main(String[] args) {
        WarHammerConfig.load();
        KatanaConfig.load();
        ScytheConfig.load();
        ChainBladeConfig.load();
        ConfigSection.buildSections();
        for (ConfigSection.SubSection sub : ConfigSection.getSubSections(ConfigSection.Section.ITEMS)) {
            System.out.println(sub.getId());
        }
    }
}