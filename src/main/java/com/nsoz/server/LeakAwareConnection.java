package com.nsoz.server;
import java.lang.reflect.*;
import java.sql.Connection;
import java.util.concurrent.*;

public class LeakAwareConnection implements InvocationHandler {
    private final Connection connection;
    private volatile boolean closed = false;
    private final Exception creationStackTrace;

    public static Connection wrap(Connection connection) {
        return (Connection) Proxy.newProxyInstance(
                connection.getClass().getClassLoader(),
                new Class[]{Connection.class},
                new LeakAwareConnection(connection)
        );
    }

    private LeakAwareConnection(Connection connection) {
        this.connection = connection;
        this.creationStackTrace = new Exception("Connection created here (possible leak location)");
        scheduleLeakCheck();
    }

    private void scheduleLeakCheck() {
        ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
        scheduler.schedule(() -> {
            if (!closed) {
                System.err.println("Detected a connection leak:");
                creationStackTrace.printStackTrace();
            }
            scheduler.shutdown();
        }, 20, TimeUnit.SECONDS);
    }

    @Override
    public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
        if ("close".equals(method.getName())) {
            closed = true;
        }
        return method.invoke(connection, args);
    }
}
