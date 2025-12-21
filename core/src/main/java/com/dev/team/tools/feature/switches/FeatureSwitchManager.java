package com.dev.team.tools.feature.switches;

import java.util.Optional;
import java.util.Set;

public interface FeatureSwitchManager {

    /**
     * Returns a set of switches associated with the configured secret and environment. The values of the switches will be based on the
     * configuration set in Dev-Team-Tools. Without Context, it'll be the defauilt value.
     * @return A Set of feature switches available with default values
     */
    Set<FeatureSwitch> getSwitches();

    /**
     * Returns a set of switches associated with the configured secret and environment. The values of each switch will be determined based on the supplied
     * context.
     * @param context the supplied context that will be used to evaluate the switch.
     * @return A Set of feature switches which values are determined from the given context
     */
    Set<FeatureSwitch> getSwitches(final FeatureSwitchContext context);
    
    Optional<FeatureSwitch> getSwitch(final String name);

    Optional<FeatureSwitch> getSwitch(final String name, final FeatureSwitchContext context);

}
