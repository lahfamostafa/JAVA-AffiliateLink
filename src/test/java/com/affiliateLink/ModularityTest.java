package com.affiliateLink;

import org.junit.jupiter.api.Test;
import org.springframework.modulith.core.ApplicationModules;

/**
 * Vérifie que l'ajout du module observability et des annotations Micrometer/OpenTelemetry
 * respecte l'architecture modulaire Spring Modulith.
 */
class ModularityTest {

    @Test
    void verifiesModularStructure() {
        ApplicationModules modules = ApplicationModules.of(AffiliateLinkApplication.class);
        modules.verify();
    }
}
