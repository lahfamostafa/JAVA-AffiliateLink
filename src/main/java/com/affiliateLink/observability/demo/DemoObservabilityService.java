package com.affiliateLink.observability.demo;

import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import io.micrometer.observation.Observation;
import io.micrometer.observation.ObservationRegistry;
import io.micrometer.tracing.Span;
import io.micrometer.tracing.Tracer;

/**
 * Service isolé dans le profil "demo" (@Profile("demo")).
 *
 * <p>Pourquoi cette classe existe :
 * Elle permet de reproduire en démonstration locale une opération lente (3 secondes par défaut)
 * et une opération rapide sans modifier ni polluer le code métier réel de l'application.
 * Dès que le profil "demo" est désactivé, ce bean n'est même pas créé par Spring.</p>
 */
@Service
@Profile("demo")
public class DemoObservabilityService {

    private static final Logger log = LoggerFactory.getLogger(DemoObservabilityService.class);

    private final ObservationRegistry observationRegistry;
    private final ObjectProvider<Tracer> tracerProvider;
    private final long defaultSlowDelayMs;

    public DemoObservabilityService(
            ObservationRegistry observationRegistry,
            ObjectProvider<Tracer> tracerProvider,
            @Value("${app.demo.slow-delay-ms:3000}") long defaultSlowDelayMs) {
        this.observationRegistry = observationRegistry;
        this.tracerProvider = tracerProvider;
        this.defaultSlowDelayMs = defaultSlowDelayMs;
    }

    /**
     * Simule un goulot d'étranglement dans un span enfant OpenTelemetry nommé "demo.slow.operation"
     * afin de montrer visuellement dans Jaeger quelle étape consomme les 3 secondes, puis de
     * corréler cette trace avec la ligne de log JSON grâce au traceId.
     */
    public Map<String, Object> simulateSlowOperation(Long customDelayMs) {
        long delayMs = (customDelayMs != null && customDelayMs > 0)
                ? Math.min(customDelayMs, 10_000L)
                : defaultSlowDelayMs;

        return Observation.createNotStarted("demo.slow.operation", observationRegistry)
                .lowCardinalityKeyValue("simulation.type", "slow-io")
                .observe(() -> {
                    String traceId = currentTraceId();
                    log.warn("Début simulation requête lente: delayMs={}, traceId={}", delayMs, traceId);

                    try {
                        Thread.sleep(delayMs);
                    } catch (InterruptedException ex) {
                        Thread.currentThread().interrupt();
                        throw new IllegalStateException("Simulation lente interrompue.", ex);
                    }

                    log.info("Fin simulation requête lente: delayMs={}, traceId={}", delayMs, traceId);
                    return Map.of(
                            "status", "COMPLETED",
                            "mode", "demo-slow",
                            "delayMs", delayMs,
                            "traceId", traceId,
                            "message", "Opération lente simulée avec succès ; recherchez ce traceId dans Jaeger."
                    );
                });
    }

    /**
     * Opération rapide de référence pour comparer la latence et les spans avec /api/demo/slow.
     */
    public Map<String, Object> simulateFastOperation() {
        return Observation.createNotStarted("demo.fast.operation", observationRegistry)
                .lowCardinalityKeyValue("simulation.type", "fast")
                .observe(() -> {
                    String traceId = currentTraceId();
                    log.info("Exécution opération rapide de référence: traceId={}", traceId);
                    return Map.of(
                            "status", "COMPLETED",
                            "mode", "demo-fast",
                            "delayMs", 0,
                            "traceId", traceId
                    );
                });
    }

    private String currentTraceId() {
        Tracer tracer = tracerProvider.getIfAvailable();
        if (tracer == null) {
            return "unavailable";
        }
        Span currentSpan = tracer.currentSpan();
        return currentSpan != null ? currentSpan.context().traceId() : "none";
    }
}
