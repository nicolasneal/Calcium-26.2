package net.nicolas.calcium.core.util;

import net.minecraft.util.StringRepresentable;

public enum LoggedFluid implements StringRepresentable {

    NONE("none"),
    LAVA("lava"),
    ECTOPLASM("ectoplasm");

    private final String name;

    LoggedFluid(String name) {
        this.name = name;
    }

    @Override public String getSerializedName() {
        return this.name;
    }

}