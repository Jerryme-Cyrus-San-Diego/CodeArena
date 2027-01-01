package code.arena.submissions.infrastructure;

import code.arena.judging.messaging.JudgingMessagingConfiguration;
import code.arena.submissions.domain.JudgingOutboxEvent;
import code.arena.submissions.persistence.JudgingOutboxRepository;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.data.domain.Pageable;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class JudgingOutboxPublisherTests {

    @Test
    void marksOutboxPublishedOnlyAfterBrokerAcknowledgesAndRoutesMessage() {
        JudgingOutboxEvent event = newEvent();
        JudgingOutboxRepository repository = mock(JudgingOutboxRepository.class);
        RabbitTemplate rabbitTemplate = mock(RabbitTemplate.class);
        when(repository.lockPending(any(Pageable.class))).thenReturn(List.of(event));
        doAnswer(invocation -> {
            CorrelationData correlation = invocation.getArgument(3);
            correlation.getFuture().complete(new CorrelationData.Confirm(true, ""));
            return null;
        }).when(rabbitTemplate).send(
                eq(JudgingMessagingConfiguration.EXCHANGE),
                eq(JudgingMessagingConfiguration.JOB_ROUTING_KEY),
                any(Message.class),
                any(CorrelationData.class));

        publisher(repository, rabbitTemplate).publishPending();

        assertTrue(event.isPublished());
    }

    @Test
    void leavesOutboxPendingWhenBrokerRejectsMessage() {
        JudgingOutboxEvent event = newEvent();
        JudgingOutboxRepository repository = mock(JudgingOutboxRepository.class);
        RabbitTemplate rabbitTemplate = mock(RabbitTemplate.class);
        when(repository.lockPending(any(Pageable.class))).thenReturn(List.of(event));
        doAnswer(invocation -> {
            CorrelationData correlation = invocation.getArgument(3);
            correlation.getFuture().complete(new CorrelationData.Confirm(false, "rejected"));
            return null;
        }).when(rabbitTemplate).send(
                eq(JudgingMessagingConfiguration.EXCHANGE),
                eq(JudgingMessagingConfiguration.JOB_ROUTING_KEY),
                any(Message.class),
                any(CorrelationData.class));

        assertThrows(IllegalStateException.class, () -> publisher(repository, rabbitTemplate).publishPending());

        assertFalse(event.isPublished());
    }

    private static JudgingOutboxEvent newEvent() {
        return new JudgingOutboxEvent(
                UUID.randomUUID(),
                1,
                Instant.parse("2026-01-01T00:00:00Z"));
    }

    private static JudgingOutboxPublisher publisher(
            JudgingOutboxRepository repository,
            RabbitTemplate rabbitTemplate) {
        return new JudgingOutboxPublisher(
                repository,
                rabbitTemplate,
                Clock.fixed(Instant.parse("2026-01-01T00:01:00Z"), ZoneOffset.UTC));
    }
}
