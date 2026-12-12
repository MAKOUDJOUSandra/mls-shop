package com.mlsshop.mls_shop_codefirst.demo;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;

/** Shows which instance of the probe each user receives. For the demonstration only. */
@RestController
@RequestMapping("/api/demo/lifetimes")
@ConditionalOnProperty(name = "app.lifetime-demo.enabled", havingValue = "true")
public class LifetimeDemoController {

    private final LifetimeConsumer consumerA;
    private final LifetimeConsumer consumerB;
    private final ObjectProvider<LifetimeProbe> probeProvider;
    private final String scope;

    public LifetimeDemoController(@Qualifier("consumerA") LifetimeConsumer consumerA,
                                  @Qualifier("consumerB") LifetimeConsumer consumerB,
                                  ObjectProvider<LifetimeProbe> probeProvider,
                                  @Value("${app.lifetime-demo.scope:singleton}") String scope) {
        this.consumerA = consumerA;
        this.consumerB = consumerB;
        this.probeProvider = probeProvider;
        this.scope = scope;
    }

    @GetMapping
    public LifetimeReport report() {
        List<LifetimeRow> rows = new ArrayList<>();
        rows.add(consumerA.use());
        rows.add(consumerB.use());
        // The container is asked for the probe twice: a prototype gives a new instance each time
        rows.add(row("asked to the container, 1st time", probeProvider.getObject()));
        rows.add(row("asked to the container, 2nd time", probeProvider.getObject()));
        return new LifetimeReport(scope, rows);
    }

    private LifetimeRow row(String user, LifetimeProbe probe) {
        return new LifetimeRow(user, probe.getId(), probe.touch(), probe.getCreatedAt());
    }
}