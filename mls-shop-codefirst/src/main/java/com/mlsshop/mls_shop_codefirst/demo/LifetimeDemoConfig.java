package com.mlsshop.mls_shop_codefirst.demo;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Scope;
import org.springframework.context.annotation.ScopedProxyMode;
import org.springframework.web.context.WebApplicationContext;

/**
 * Lifetime demo. The property app.lifetime-demo.scope chooses the lifetime of the bean "probe":
 * singleton, request or prototype. The whole demo is off unless app.lifetime-demo.enabled=true.
 */
@Configuration
@ConditionalOnProperty(name = "app.lifetime-demo.enabled", havingValue = "true")
public class LifetimeDemoConfig {

    // Singleton: ONE instance for the whole application (the default of Spring)
    @Bean("probe")
    @ConditionalOnProperty(name = "app.lifetime-demo.scope", havingValue = "singleton", matchIfMissing = true)
    @Scope("singleton")
    LifetimeProbe singletonProbe() {
        return new LifetimeProbe("singleton");
    }

    // Request: ONE instance per HTTP request. It is injected into singletons, so Spring injects a
    // "proxy" that finds the instance of the current request each time it is used.
    @Bean("probe")
    @ConditionalOnProperty(name = "app.lifetime-demo.scope", havingValue = "request")
    @Scope(value = WebApplicationContext.SCOPE_REQUEST, proxyMode = ScopedProxyMode.TARGET_CLASS)
    LifetimeProbe requestProbe() {
        return new LifetimeProbe("request");
    }

    // Prototype: a NEW instance each time the container is asked for it
    @Bean("probe")
    @ConditionalOnProperty(name = "app.lifetime-demo.scope", havingValue = "prototype")
    @Scope("prototype")
    LifetimeProbe prototypeProbe() {
        return new LifetimeProbe("prototype");
    }

    // Two consumers, like two services: each one receives the probe by its constructor
    @Bean
    LifetimeConsumer consumerA(LifetimeProbe probe) {
        return new LifetimeConsumer("consumer A (injected once)", probe);
    }

    @Bean
    LifetimeConsumer consumerB(LifetimeProbe probe) {
        return new LifetimeConsumer("consumer B (injected once)", probe);
    }
}