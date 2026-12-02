package com.microsoft.gctoolkit.integration.shared;

import com.microsoft.gctoolkit.aggregator.Aggregation;
import com.microsoft.gctoolkit.vertx.internal.util.concurrent.StartingGun;

public abstract class SharedAggregation extends Aggregation {

    public StartingGun testonly;

    public double getRuntimeDuration() { return super.estimatedRuntime(); }

}
