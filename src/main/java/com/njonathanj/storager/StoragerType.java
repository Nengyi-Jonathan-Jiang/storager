package com.njonathanj.storager;

public enum StoragerType {
    CHEST("chest"),
    BARREL("barrel"),
    MINI_BARREL("mini_barrel");

    public final String suffix;
    StoragerType(String suffix) {
        this.suffix = suffix;
    }
}
