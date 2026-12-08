package atf.eventuate.tests.e2e.support;

import atf.eventuate.evidence.EventuateEvidence;
import atf.eventuate.live.*;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Proxy;

/** An explicit real-client fault probe stays outside the production factory and normal E2E selection. */
public final class LiveExecutions {
    private LiveExecutions() { }
    public static LiveOrderScenario.Result execute(LiveOrderScenario.Case selected, EventuateEvidence evidence) throws Exception {
        var settings = LiveSettings.load();
        String fault = System.getProperty("atf.eventuate.live.failure", "none");
        if (fault.equals("none")) return new LiveOrderScenario(settings).execute(selected, evidence);
        if (!fault.equals("after-witness")) throw new IllegalArgumentException("Unknown explicit LIVE failure probe");
        var primary = new IllegalStateException("CONTROLLED_REAL_LAB_FAILURE_AFTER_SQL_WITNESS");
        return new LiveOrderScenario(settings, (config, sink) -> {
            LiveLab real = new LiveLabSession(config, sink);
            return (LiveLab) Proxy.newProxyInstance(LiveLab.class.getClassLoader(), new Class<?>[]{LiveLab.class}, (proxy, method, args) -> {
                if (method.getName().equals("source")) return "REAL_APPLICATION_CONTROLLED_FAILURE";
                Object result;
                try { result = method.invoke(real, args); }
                catch (InvocationTargetException failure) { throw failure.getCause(); }
                if (method.getName().equals("sql")) throw primary;
                return result;
            });
        }).execute(selected, evidence);
    }
}
