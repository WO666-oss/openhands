package com.sjz.sjzgame.search;

import java.util.Set;

public record SearchProfile(float speedMultiplier, Set<String> seenKeys) {
    public static SearchProfile firstOpen() {
        return new SearchProfile(1.0F, Set.of());
    }
}
