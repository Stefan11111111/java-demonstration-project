package com.example.erp.profiling;

/** Stable observable result used to compare baseline and optimized profiling runs. */
public record ProfilingSummary(
    int products,
    int customers,
    int orders,
    int fulfilledOrders,
    long remainingStock,
    int externalChecks,
    String checksum) {}
