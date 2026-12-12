package com.mlsshop.mls_shop_codefirst.demo;

import java.util.List;

/** The answer of the demo endpoint. */
public record LifetimeReport(String configuredScope, List<LifetimeRow> rows) {
}