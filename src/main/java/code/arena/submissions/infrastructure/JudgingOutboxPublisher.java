package code.arena.submissions.infrastructure;

import code.arena.judging.messaging.JudgingMessagingConfiguration;
import code.arena.submissions.domain.JudgingOutboxEvent;
import code.arena.submissions.persistence.JudgingOutboxRepository;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageDeliveryMode;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.core.ReturnedMessage;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.context.annotation.Profile;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

@Component
@Profile("!judging-worker")
public class JudgingOutboxPublisher {
    private final JudgingOutboxRepository outboxRepository;
    private final RabbitTemplate rabbitTemplate;
    private final Clock clock;

    public JudgingOutboxPublisher(
            JudgingOutboxRepository outboxRepository,
            RabbitTemplate rabbitTemplate,
            Clock clock) {
        this.outboxRepository = outboxRepository;
        this.rabbitTemplate = rabbitTemplate;
        this.clock = clock;
    }

    @Scheduled(fixedDelayString = "${codearena.judging.outbox-poll-interval-ms:1000}")
    @Transactional
    public void publishPending() {
        List<JudgingOutboxEvent> pending = outboxRepository.lockPending(PageRequest.of(0, 50));
        for (JudgingOutboxEvent event : pending) {
            MessageProperties properties = new MessageProperties();
            properties.setContentType(MessageProperties.CONTENT_TYPE_TEXT_PLAIN);
            properties.setDeliveryMode(MessageDeliveryMode.PERSISTENT);
            properties.setMessageId(event.getSubmissionId() + ":" + event.getDispatchVersion());
            properties.setHeader("schemaVersion", 1);
            properties.setHeader("dispatchVersion", event.getDispatchVersion());
            Message message = new Message(
                    event.getSubmissionId().toString().getBytes(StandardCharsets.UTF_8),
                    properties);
            CorrelationData correlation = new CorrelationData(Objects.requireNonNull(properties.getMessageId()));
            rabbitTemplate.send(
                    JudgingMessagingConfiguration.EXCHANGE,
                    JudgingMessagingConfiguration.JOB_ROUTING_KEY,
                    message,
                    correlation);
            awaitBrokerConfirmation(correlation);
            event.markPublished(clock.instant());
        }
    }

    private static void awaitBrokerConfirmation(CorrelationData correlation) {
        try {
            CorrelationData.Confirm confirmation = correlation.getFuture().get(5, TimeUnit.SECONDS);
            if (!confirmation.ack()) {
                throw new IllegalStateException("RabbitMQ rejected judging message: " + confirmation.reason());
            }
            ReturnedMessage returned = correlation.getReturned();
            if (returned != null) {
                throw new IllegalStateException("RabbitMQ did not route judging message to a queue");
            }
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while awaiting RabbitMQ publish confirmation", exception);
        } catch (ExecutionException | TimeoutException exception) {
            throw new IllegalStateException("RabbitMQ did not confirm the judging message", exception);
        }
    }
}
