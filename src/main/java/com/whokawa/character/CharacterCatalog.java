package com.whokawa.character;

import java.util.List;
import java.util.Map;

public final class CharacterCatalog {

    private CharacterCatalog() {
    }

    public static List<CharacterProfile> all() {
        return List.of(
                new CharacterProfile(CharacterType.CHIIKAWA, "작지만 용감한 생존 본능의 소유자", "🐹"),
                new CharacterProfile(CharacterType.HACHIWARE, "불행하지만 끝까지 버티는 타입", "🐱"),
                new CharacterProfile(CharacterType.USAGI, "예측 불가능한 광기와 행동력", "🐰"),
                new CharacterProfile(CharacterType.MOMONGA, "평화주의 미식가", "🦫"),
                new CharacterProfile(CharacterType.KURIMANJU, "말수 적고 관찰력이 뛰어남", "🥟")
        );
    }

    public record CharacterProfile(CharacterType type, String tagline, String emoji) {
    }

    public static Map<String, Integer> emptyScores() {
        return Map.of(
                "CHIIKAWA", 0,
                "HACHIWARE", 0,
                "USAGI", 0,
                "MOMONGA", 0,
                "KURIMANJU", 0
        );
    }
}
