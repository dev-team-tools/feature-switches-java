package com.dev.team.tools.feature.switches;

import com.dev.team.tools.feature.switches.builder.FeatureSwitchContextBuilder;

import java.util.Set;

public record FeatureSwitchContext(String userId,
                                   String userName,
                                   Set<ContextValue> context) {

    public static FeatureSwitchContextBuilder builder(String userId, String userName) {
        return new FeatureSwitchContextBuilder(userId, userName);
    }
}
