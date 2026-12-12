package com.mlsshop.mls_shop_codefirst.demo;

/** Something that receives the probe by injection (like a service). */
public class LifetimeConsumer {

    private final String name;
    private final LifetimeProbe probe;

    public LifetimeConsumer(String name, LifetimeProbe probe) {
        this.name = name;
        this.probe = probe;
    }

    /** Uses the probe and tells which instance it is. */
    public LifetimeRow use() {
        int calls = probe.touch();
        return new LifetimeRow(name, probe.getId(), calls, probe.getCreatedAt());
    }
}