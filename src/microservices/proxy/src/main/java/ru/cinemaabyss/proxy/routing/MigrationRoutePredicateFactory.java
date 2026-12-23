package ru.cinemaabyss.proxy.routing;

import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.handler.predicate.AbstractRoutePredicateFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import ru.cinemaabyss.proxy.config.MigrationProperties;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Predicate;

@Slf4j
@Component
public class MigrationRoutePredicateFactory
        extends AbstractRoutePredicateFactory<MigrationRoutePredicateFactory.Config> {

    private final MigrationProperties migrationProperties;

    public MigrationRoutePredicateFactory(MigrationProperties migrationProperties) {
        super(Config.class);
        this.migrationProperties = migrationProperties;
    }

    @Override
    public List<String> shortcutFieldOrder() {
        return List.of("value");
    }

    @Override
    public Predicate<ServerWebExchange> apply(Config config) {
        return this::routeToMoviesService;
    }

    private boolean routeToMoviesService(ServerWebExchange exchange) {
        String override = exchange.getRequest().getHeaders().getFirst("X-Migrate");
        boolean migrate;
        if ("true".equalsIgnoreCase(override)) {
            migrate = true;
        } else if ("false".equalsIgnoreCase(override)) {
            migrate = false;
        } else if (!migrationProperties.isGradualMigration()) {
            migrate = true;
        } else {
            int percent = Math.clamp(migrationProperties.getMoviesMigrationPercent(), 0, 100);
            migrate = ThreadLocalRandom.current().nextInt(100) < percent;
        }
        String target = migrate ? "movies-service" : "movies-monolith";
        log.info("Migration decision: gradual={}, moviesPercent={}% -> route to {}",
                migrationProperties.isGradualMigration(), migrationProperties.getMoviesMigrationPercent(), target);
        return migrate;
    }

    @Data
    public static class Config {
        private String value = "movies";
    }
}