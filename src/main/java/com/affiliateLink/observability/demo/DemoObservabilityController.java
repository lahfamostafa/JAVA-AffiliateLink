package com.affiliateLink.observability.demo;

import java.util.Map;

import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Contrôleur de démonstration actif uniquement lorsque le profil "demo" est activé.
 *
 * <p>Pourquoi le protéger par Spring Security :
 * Il reste soumis à la règle .anyRequest().authenticated() de SecurityConfig afin de ne pas
 * exposer d'endpoint de simulation non authentifié et de démontrer le tracing sur une requête JWT.</p>
 */
@RestController
@RequestMapping("/api/demo")
@Profile("demo")
public class DemoObservabilityController {

    private final DemoObservabilityService demoObservabilityService;

    public DemoObservabilityController(DemoObservabilityService demoObservabilityService) {
        this.demoObservabilityService = demoObservabilityService;
    }

    @GetMapping("/slow")
    public Map<String, Object> slow(@RequestParam(required = false) Long delayMs) {
        return demoObservabilityService.simulateSlowOperation(delayMs);
    }

    @GetMapping("/fast")
    public Map<String, Object> fast() {
        return demoObservabilityService.simulateFastOperation();
    }
}
