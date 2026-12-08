package atf.eventuate.publication;

import atf.eventuate.live.sql.LiveSqlWitness;
import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

/** Independent publication oracle over captured facts. It performs no HTTP, Kafka or SQL operation. */
final class LivePublicationFacts {
    private LivePublicationFacts() { }
    static boolean agrees(RunAudit.Invocation value, PublicationGate.ApplicationExpectation expected) {
        try {
            if (!value.profile().equals("LIVE_E2E") || !value.httpSource().equals("LIVE_HTTP")
                    || value.http().stream().anyMatch(http -> !http.source().equals("LIVE_HTTP"))
                    || value.customerPosts() != expected.customerPosts() || value.orderPosts() != 1
                    || value.readiness().size() != 1 || !value.readiness().getFirst().ready()
                    || !value.readiness().getFirst().source().equals("REAL_EVENTUATE_APPLICATION")
                    || value.cleanup().size() != 1 || !value.cleanup().getFirst().clean()
                    || value.cleanup().getFirst().deletedOrders() != 1
                    || value.cleanup().getFirst().deletedCustomers() != expected.customerPosts()
                    || value.sql().size() != 1 || value.kafka().size() != 1) return false;
            var sql = value.sql().getFirst();
            if (!sql.complete() || !sql.readOnly() || sql.orders().size() != 1 || sql.queries().size() != 2
                    || sql.reservations().size() != expected.reservations()) return false;
            var order = sql.orders().getFirst();
            var owned = value.cleanup().getFirst().ownership();
            if (owned == null || !owned.terminalObserved() || !owned.orderAttempted() || owned.orderId() != order.id()
                    || owned.customerId() != order.customerId() || owned.customerAttempted() != (expected.customerPosts() == 1)) return false;
            var posts = value.http().stream().filter(http -> http.method().equals("POST") && http.path().equals("/orders")).toList();
            if (posts.size() != 1 || (posts.getFirst().status() != 200 && posts.getFirst().status() != 201)
                    || identity(RunAudit.json().readTree(posts.getFirst().body()).path("orderId")) != order.id()) return false;
            var request = RunAudit.json().readTree(posts.getFirst().requestBody());
            if (identity(request.path("customerId")) != order.customerId() || !request.path("orderTotal").path("amount").isNumber()
                    || request.path("orderTotal").path("amount").decimalValue().compareTo(new BigDecimal("12.34")) != 0) return false;
            var customers = value.http().stream().filter(http -> http.method().equals("POST") && http.path().equals("/customers")).toList();
            if (customers.size() != expected.customerPosts()) return false;
            if (!customers.isEmpty() && ((customers.getFirst().status() != 200 && customers.getFirst().status() != 201)
                    || identity(RunAudit.json().readTree(customers.getFirst().body()).path("customerId")) != order.customerId())) return false;
            if (!customers.isEmpty() && !RunAudit.json().readTree(customers.getFirst().requestBody()).path("name").asText().equals(owned.marker())) return false;
            String code = expected.reason() == null ? null : expected.reason().equals("INSUFFICIENT_CREDIT") ? "0" : "1";
            if (order.id() != sql.orderId() || order.customerId() != sql.customerId() || !order.state().equals(expected.state())
                    || order.amount().compareTo(new BigDecimal("12.34")) != 0 || !Objects.equals(order.rejectionReason(), code)) return false;
            if (!sql.queries().get(0).template().equals(LiveSqlWitness.ORDER_QUERY)
                    || !sql.queries().get(0).parameters().equals(List.of(order.id()))
                    || !sql.queries().get(1).template().equals(LiveSqlWitness.RESERVATION_QUERY)
                    || !sql.queries().get(1).parameters().equals(List.of(order.customerId(), order.id()))) return false;
            if (sql.reservations().stream().anyMatch(row -> row.customerId() != order.customerId()
                    || row.orderId() != order.id() || row.amount().compareTo(new BigDecimal("12.34")) != 0)) return false;
            var responses = value.http().stream().filter(http -> http.method().equals("GET")
                    && http.path().equals("/orders/" + order.id()) && http.status() == 200).toList();
            if (responses.isEmpty()) return false;
            var terminal = RunAudit.json().readTree(responses.getLast().body());
            if (identity(terminal.path("orderId")) != order.id() || !terminal.path("orderState").isTextual()
                    || !terminal.path("orderState").textValue().equals(expected.state())) return false;
            var reason = terminal.get("rejectionReason");
            if (expected.reason() == null ? reason != null && !reason.isNull()
                    : reason == null || !reason.isTextual() || !reason.textValue().equals(expected.reason())) return false;
            var kafka = value.kafka().getFirst();
            if (!kafka.readyBeforeMutation() || kafka.baseline().size() < 2 || !kafka.groupId().startsWith("atf-j2-observer-")) return false;
            var events = kafka.events().stream().filter(event -> event.topic().endsWith(".Order")
                    && event.aggregateId().equals(Long.toString(order.id()))).toList();
            if (events.stream().map(atf.eventuate.live.kafka.KafkaEvidence.Event::messageId).distinct().count() != events.size()) return false;
            for (var event : events) if (kafka.baseline().stream().noneMatch(position -> position.topic().equals(event.topic())
                    && position.partition() == event.partition() && event.offset() >= position.offset())) return false;
            var created = events.stream().filter(event -> event.eventType().endsWith(".OrderCreatedEvent")).toList();
            String ending = expected.state().equals("APPROVED") ? ".OrderApprovedEvent" : ".OrderRejectedEvent";
            if (created.size() != 1 || events.stream().noneMatch(event -> event.eventType().endsWith(ending))) return false;
            var payload = RunAudit.json().readTree(created.getFirst().payload());
            if (identity(payload.path("orderDetails").path("customerId")) != order.customerId()) return false;
            String replyType = expected.reason() == null ? ".CustomerCreditReservedEvent"
                    : expected.reason().equals("INSUFFICIENT_CREDIT") ? ".CustomerCreditReservationFailedEvent" : ".CustomerValidationFailedEvent";
            var replies = kafka.events().stream().filter(event -> event.topic().endsWith(".Customer")
                    && event.aggregateId().equals(Long.toString(order.customerId())) && event.eventType().endsWith(replyType)
                    && replyOrder(event.payload(), order.id())).toList();
            return replies.size() == 1 && identity(RunAudit.json().readTree(replies.getFirst().payload()).path("orderId")) == order.id();
        } catch (Exception malformed) { return false; }
    }
    private static boolean replyOrder(String payload, long expected) {
        try { return identity(RunAudit.json().readTree(payload).path("orderId")) == expected; }
        catch (Exception foreignOrInvalid) { return false; }
    }
    private static long identity(com.fasterxml.jackson.databind.JsonNode node) {
        if (!node.isIntegralNumber() || !node.canConvertToLong() || node.longValue() <= 0)
            throw new IllegalArgumentException("Exact positive captured identity required");
        return node.longValue();
    }
}
