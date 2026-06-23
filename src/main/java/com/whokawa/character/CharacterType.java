package com.whokawa.character;

public enum CharacterType {
    CHIIKAWA("치이카와"),
    HACHIWARE("하치와레"),
    USAGI("우사기"),
    MOMONGA("모몽가"),
    KURIMANJU("쿠리만쥬");

    private final String displayName;

    CharacterType(String displayName) {
        this.displayName = displayName;
    }

    public String displayName() {
        return displayName;
    }
}
