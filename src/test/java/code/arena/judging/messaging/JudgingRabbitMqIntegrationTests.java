package code.arena.judging.messaging;

import code.arena.judging.api.dto.JudgingJob;
import code.arena.judging.application.JudgingService;
import code.arena.submissions.domain.JudgingOutboxEvent;
import code.arena.submissions.infrastructure.JudgingOutboxPublisher;
import code.arena.submissions.persistence.JudgingOutboxRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.rabbit.connection.CachingConnectionFactory;
import org.springframework.amqp.rabbit.connection.CachingConnectionFactory.ConfirmType;
import org.springframework.amqp.rabbit.core.RabbitAdmin;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.data.domain.Pageable;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;
import org.testcontainers.containers.wait.strategy.Wait;

import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@Testcontainers(disabledWithoutDocker = true)
class JudgingRabbitMqIntegrationTests {
    private static final String USERNAME = "codearena-test";
    private static final String PASSWORD = "codearena-test-password";

    @Container
    private static final GenericContainer<?> RABBITMQ =
            new GenericContainer<>(DockerImageName.parse("rabbitmq:4.0.5-management-alpine"))
                    .withEnv("RABBITMQ_DEFAULT_USER", USERNAME)
                    .withEnv("RABBITMQ_DEFAULT_PASS", PASSWORD)
                    .withExposedPorts(5672)
                    .waitingFor(Wait.forLogMessage(".*Server startup complete.*\\n", 1)
                            .withStartupTimeout(Duration.ofMinutes(2)));

    private CachingConnectionFactory connectionFactory;
    private RabbitAdmin rabbitAdmin;
    private RabbitTemplate rabbitTemplate;
    private Binding judgingBinding;

    @BeforeEach
    void startBrokerClientAndDeclareTopology() {
        connectionFactory = new CachingConnectionFactory(RABBITMQ.getHost(), RABBITMQ.getMappedPort(5672));
        connectionFactory.setUsername(USERNAME);
        connectionFactory.setPassword(PASSWORD);
        connectionFactory.setPublisherConfirmType(ConfirmType.CORRELATED);
        connectionFactory.setPublisherReturns(true);
        rabbitAdmin = new RabbitAdmin(connectionFactory);
        rabbitAdmin.declareExchange(
                new DirectExchange(JudgingMessagingConfiguration.EXCHANGE, true, false));
        rabbitAdmin.declareExchange(
                new DirectExchange(JudgingMessagingConfiguration.DEAD_LETTER_EXCHANGE, true, false));
        Queue deadLetterQueue = QueueBuilder.durable(JudgingMessagingConfiguration.DEAD_LETTER_QUEUE).build();
        Queue judgingQueue = QueueBuilder.durable(JudgingMessagingConfiguration.JOB_QUEUE)
                .deadLetterExchange(JudgingMessagingConfiguration.DEAD_LETTER_EXCHANGE)
                .deadLetterRoutingKey(JudgingMessagingConfiguration.DEAD_LETTER_ROUTING_KEY)
                .build();
        rabbitAdmin.declareQueue(deadLetterQueue);
        rabbitAdmin.declareQueue(judgingQueue);
        judgingBinding = BindingBuilder.bind(judgingQueue)
                .to(new DirectExchange(JudgingMessagingConfiguration.EXCHANGE, true, false))
                .with(JudgingMessagingConfiguration.JOB_ROUTING_KEY);
        rabbitAdmin.declareBinding(judgingBinding);
        rabbitAdmin.declareBinding(BindingBuilder.bind(deadLetterQueue)
                .to(new DirectExchange(JudgingMessagingConfiguration.DEAD_LETTER_EXCHANGE, true, false))
                .with(JudgingMessagingConfiguration.DEAD_LETTER_ROUTING_KEY));

        rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setMandatory(true);
        rabbitTemplate.execute(channel -> {
            channel.queuePurge(JudgingMessagingConfiguration.JOB_QUEUE);
            channel.queuePurge(JudgingMessagingConfiguration.DEAD_LETTER_QUEUE);
            return null;
        });
    }

    @AfterEach
    void closeBrokerClient() {
        if (connectionFactory != null) {
            connectionFactory.destroy();
        }
    }

    @Test
    void publishesConfirmedOutboxMessageAndWorkerListenerDecodesIt() {
        UUID submissionId = UUID.randomUUID();
        JudgingOutboxEvent event = new JudgingOutboxEvent(submissionId, 3, Instant.now());
        JudgingOutboxRepository outboxRepository = mock(JudgingOutboxRepository.class);
        when(outboxRepository.lockPending(any(Pageable.class))).thenReturn(List.of(event));
        JudgingOutboxPublisher publisher = new JudgingOutboxPublisher(
                outboxRepository,
                rabbitTemplate,
                Clock.fixed(Instant.parse("2026-01-01T00:01:00Z"), ZoneOffset.UTC));

        publisher.publishPending();
        Message message = rabbitTemplate.receive(JudgingMessagingConfiguration.JOB_QUEUE, 5_000L);

        assertTrue(event.isPublished());
        assertNotNull(message);
        assertEquals(submissionId.toString(), new String(message.getBody(), StandardCharsets.UTF_8));
        assertEquals(submissionId + ":3", message.getMessageProperties().getMessageId());
        assertEquals(1, ((Number) message.getMessageProperties().getHeaders().get("schemaVersion")).intValue());
        assertEquals(3, ((Number) message.getMessageProperties().getHeaders().get("dispatchVersion")).intValue());

        JudgingService judgingService = mock(JudgingService.class);
        new JudgingJobListener(judgingService).receive(message);
        verify(judgingService).handleJob(new JudgingJob(1, submissionId, 3));
    }

    @Test
    void leavesOutboxPendingWhenBrokerCannotRouteMessage() {
        rabbitAdmin.removeBinding(judgingBinding);
        JudgingOutboxEvent event = new JudgingOutboxEvent(UUID.randomUUID(), 1, Instant.now());
        JudgingOutboxRepository outboxRepository = mock(JudgingOutboxRepository.class);
        when(outboxRepository.lockPending(any(Pageable.class))).thenReturn(List.of(event));
        JudgingOutboxPublisher publisher = new JudgingOutboxPublisher(
                outboxRepository,
                rabbitTemplate,
                Clock.systemUTC());

        assertThrows(IllegalStateException.class, publisher::publishPending);

        assertFalse(event.isPublished());
        Number messageCount = rabbitTemplate.execute(
                channel -> channel.messageCount(JudgingMessagingConfiguration.JOB_QUEUE));
        assertEquals(0L, messageCount.longValue());
    }
}
