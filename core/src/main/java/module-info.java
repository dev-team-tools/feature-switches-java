module feature.switches.core {
    requires com.fasterxml.jackson.core;
    requires com.fasterxml.jackson.databind;
    requires java.net.http;

    exports com.dev.team.tools.feature.switches.builder;
    exports com.dev.team.tools.feature.switches;
    exports com.dev.team.tools.feature.switches.impl;
}