package atf.eventuate.live.kafka;

import atf.eventuate.live.LiveLab;
import java.util.List;

/** A terminal order event alone cannot establish that the independently observed customer reply was captured. */
public final class KafkaCorrelation {
    private KafkaCorrelation() { }
    public static boolean complete(List<KafkaEvidence.Event> events, LiveLab.Correlation expected) {
        boolean created = false, terminal = false, customer = false;
        for (var event : events) {
            if (event.topic().endsWith(".Order") && event.aggregateId().equals(Long.toString(expected.order()))) {
                created |= event.eventType().endsWith(".OrderCreatedEvent");
                terminal |= event.eventType().endsWith("." + expected.terminalEvent());
            }
            if (event.topic().endsWith(".Customer") && event.aggregateId().equals(Long.toString(expected.customer()))
                    && event.eventType().endsWith("." + expected.customerEvent())) {
                try {
                    var order = atf.core.json.JsonDocuments.read(event.payload()).path("orderId");
                    customer |= order.isIntegralNumber() && order.canConvertToLong() && order.longValue() == expected.order();
                } catch (java.io.IOException invalid) { throw new IllegalArgumentException("Invalid captured customer event", invalid); }
            }
        }
        return created && terminal && customer;
    }
}
