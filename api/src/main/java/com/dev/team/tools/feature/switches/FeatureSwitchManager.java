package com.dev.team.tools.feature.switches;

import java.util.Optional;
import java.util.Set;

public interface FeatureSwitchManager {

    Set<FeatureSwitch> getSwitches();

    Set<FeatureSwitch> getSwitches(final FeatureSwitchContext context);

    Optional<FeatureSwitch> getSwitch(final String name);

    Optional<FeatureSwitch> getSwitch(final String name, final FeatureSwitchContext context);

}
