package com.dev.team.tools.feature.switches.builder;

import com.dev.team.tools.feature.switches.ContextValue;
import com.dev.team.tools.feature.switches.FeatureSwitchContext;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

public class FeatureSwitchContextBuilder {

    private final String userId;
    private final String userName;
    private final Set<ContextValue> contextValues;


    public FeatureSwitchContextBuilder(String userId, String userName) {
        this.userId = userId;
        this.userName = userName;
        this.contextValues = new HashSet<>();
    }

    public static FeatureSwitchContextBuilder builder(final String userId,
                                                      final String userName) {
        return new FeatureSwitchContextBuilder(userId, userName);
    }

    public FeatureSwitchContextBuilder addContextValue(final ContextValue contextValue) {
        this.contextValues.add(contextValue);
        return this;
    }

    public FeatureSwitchContextBuilder addContextValues(final Collection<ContextValue> contextValues) {
        this.contextValues.addAll(contextValues);
        return this;
    }

    public FeatureSwitchContext build() {
        return new FeatureSwitchContext(this.userId, this.userName, this.contextValues);
    }
}
