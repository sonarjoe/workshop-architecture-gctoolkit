// Copyright (c) Microsoft Corporation.
// Licensed under the MIT License.

/**
 * Contains a vertx based implementation of GCToolKit. The vertx implementation is an internal module.
 * @provides com.microsoft.gctoolkit.jvm.JavaVirtualMachine
 */
module com.microsoft.gctoolkit.vertx {
    requires com.microsoft.gctoolkit.api;
    requires io.vertx.core;
    requires java.logging;

    // A qualified export grants the JVM's permission. It says nothing about whether the
    // architecture allows the dependency.
    exports com.microsoft.gctoolkit.vertx.internal.util.concurrent to
            com.microsoft.gctoolkit.integration;
    provides com.microsoft.gctoolkit.message.DataSourceChannel with com.microsoft.gctoolkit.vertx.VertxDataSourceChannel;
    provides com.microsoft.gctoolkit.message.JVMEventChannel with com.microsoft.gctoolkit.vertx.VertxJVMEventChannel;


}
