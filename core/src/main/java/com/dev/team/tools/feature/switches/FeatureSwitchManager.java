package com.dev.team.tools.feature.switches;

import com.dev.team.tools.feature.switches.exception.FeatureSwitchManagerException;

import java.util.Optional;
import java.util.Set;

public interface FeatureSwitchManager {

    /**
     * Returns a set of switches associated with the configured secret and environment. The values of the switches will be based on the
     * configuration set in Dev-Team-Tools. Without Context, it'll be the default value as defined in Dev-Team-Tools
     * @return A Set of feature switches available with default values as defined in Dev-Team-Tools
     * @throws FeatureSwitchManagerException when an unexpected http response or body occurs
     */
    Set<FeatureSwitch> getSwitches() throws FeatureSwitchManagerException;

    /**
     * Returns a set of switches associated with the configured secret and environment. The values of each switch will be determined based on the supplied
     * context.
     * @param context the supplied context that will be used to evaluate the switch
     * @return A Set of feature switches which values are determined from the given context
     * @throws FeatureSwitchManagerException when an unexpected http response or body occurs
     */
    Set<FeatureSwitch> getSwitches(final FeatureSwitchContext context) throws FeatureSwitchManagerException;

    /**
     * Returns an Optional containing the FeatureSwitch found by the given name. The value of this switch will be the default defined in Dev-Team-Tools
     * @param name the name of the feature switch to get the value of
     * @return an Optional value. If no feature switch can be found, the Optional will be empty. If there is a feature switch for the name,
     * it will return an object which contains the derived value of the switch based on the defaults defined in Dev-Team-Tools
     * @throws FeatureSwitchManagerException when an unexpected http response or body occurs
     */
    Optional<FeatureSwitch> getSwitch(final String name) throws FeatureSwitchManagerException;

    /**
     * Returns an Optional containing the FeatureSWitch found by the given name. It's value will change depending on the provided context and the configuration within Dev-Team-Tools.
     * @param name the name of the feature switch to get the value of
     * @param context the supplied context that will be used to evaluate the switch
     * @return an Optional value. If no feature switch can be found, the Optional will be empty. If there is a feature switch for the name,
     * it will return an object which contains the derived value of the switch based on the given context and the configuration within Dev-Team-Tools
     * @throws FeatureSwitchManagerException when an unexpected http response or body occurs
     */
    Optional<FeatureSwitch> getSwitch(final String name, final FeatureSwitchContext context) throws FeatureSwitchManagerException;

}
