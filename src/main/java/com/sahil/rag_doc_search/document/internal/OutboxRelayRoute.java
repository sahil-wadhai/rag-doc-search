package com.sahil.rag_doc_search.document.internal;

import org.apache.camel.builder.RouteBuilder;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class OutboxRelayRoute extends RouteBuilder {

    @Override
    public void configure(){

        onException(Exception.class)
                .maximumRedeliveries(3)
                .redeliveryDelay(2000)
                .handled(false);

        from("sql: SELECT id, aggregate_id, type, payload " +
             "FROM outbox_event WHERE status='PENDING' " +
             "ORDER BY created_at LIMIT 50 FOR UPDATE SKIP LOCKED" +
             "?dataSource=#dataSource" +
             "&delay=1000" +
             "&transacted=true" +
             "&onConsume=UPDATE outbox_event SET status = 'PROCESSED' WHERE id = :#id")
             .routeId("outbox-relay")
             .transacted()
             .process(exchange -> {
                 Map<String, Object> row = exchange.getIn().getBody(Map.class);
                 exchange.getIn().setHeader("kafka.KEY", String.valueOf(row.get("aggregate_id")));
                 exchange.getIn().setHeader("eventId", String.valueOf(row.get("id")));
                 exchange.getIn().setHeader("eventType", String.valueOf(row.get("type")));
                 exchange.getIn().setBody((byte[])row.get("payload"));
             })
             .to("kafka:{{kafka.topics.document-created}}"
             + "?keySerializer=org.apache.kafka.common.serialization.StringSerializer"
             + "&valueSerializer=org.apache.kafka.common.serialization.ByteArraySerializer"
             + "&requestRequiredAcks=all"
             + "&enableIdempotence=true")
             .log("Published outbox event ${header.eventId}");
    }
}
