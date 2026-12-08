package atf.eventuate.tests.unit.live.kafka;

import atf.eventuate.live.LiveLab;
import atf.eventuate.live.kafka.*;
import atf.testkit.AtfUnitTest;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

@AtfUnitTest
class KafkaCorrelationContractTest {
    private static final LiveLab.Correlation EXPECTED = new LiveLab.Correlation(42, 7, "OrderApprovedEvent", "CustomerCreditReservedEvent");
    private static final KafkaEvidence.Event CREATED = event("Order", "42", "OrderCreatedEvent", "{}");
    private static final KafkaEvidence.Event TERMINAL = event("Order", "42", "OrderApprovedEvent", "{}");
    @Test void orderTerminalAloneCannotCloseTheIndependentCustomerObservation() {
        assertFalse(KafkaCorrelation.complete(List.of(CREATED, TERMINAL), EXPECTED));
        for (String id : List.of("43", "42.0", "\"42\"", "9223372036854775808"))
            assertFalse(KafkaCorrelation.complete(List.of(CREATED, TERMINAL,
                    event("Customer", "7", "CustomerCreditReservedEvent", "{\"orderId\":" + id + "}")), EXPECTED));
        assertFalse(KafkaCorrelation.complete(List.of(CREATED, TERMINAL,
                event("Customer", "8", "CustomerCreditReservedEvent", "{\"orderId\":42}")), EXPECTED));
    }
    @Test void exactCustomerAndOrderReplyCompletesTheCapturedChain() {
        assertTrue(KafkaCorrelation.complete(List.of(CREATED, TERMINAL,
                event("Customer", "7", "CustomerCreditReservedEvent", "{\"orderId\":42}")), EXPECTED));
    }
    private static KafkaEvidence.Event event(String aggregate, String id, String type, String payload) {
        return new KafkaEvidence.Event("domain." + aggregate, 0, 1, id, type, id, "domain." + type, payload);
    }
}
