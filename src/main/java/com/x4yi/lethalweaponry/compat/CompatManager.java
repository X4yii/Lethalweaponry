package com.x4yi.lethalweaponry.compat;

import net.minecraftforge.fml.common.Loader;

public class CompatManager {
    public static IParasiteCompat parasites;

    public static void init() {
        if (Loader.isModLoaded("srparasites")) {
            parasites = new SRPCompatImpl();
        } else {
            parasites = new DummyCompatImpl();
        }
    }
}
