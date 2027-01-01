package code.arena.judging.messaging;

import code.arena.judging.api.dto.JudgingJob;
import code.arena.judging.application.JudgingService;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

@Component
@Profile("judging-worker")
public class JudgingJobListener {
    private final JudgingService judgingService;

    public JudgingJobListener(JudgingService judgingService) {
        this.judgingService = judgingService;
    }

    @RabbitListener(queues = JudgingMessagingConfiguration.JOB_QUEUE)
    public void receive(Message message) {
        Object schemaVersion = message.getMessageProperties().getHeaders().get("schemaVersion");
        Object dispatchVersion = message.getMessageProperties().getHeaders().get("dispatchVersion");
        if (!(schemaVersion instanceof Number schema) || schema.intValue() != 1
                || !(dispatchVersion instanceof Number dispatch)) {
            throw new AmqpRejectAndDontRequeueException("Invalid judging job headers");
        }
        try {
            UUID submissionId = UUID.fromString(new String(message.getBody(), StandardCharsets.UTF_8));
            judgingService.handleJob(new JudgingJob(1, submissionId, dispatch.intValue()));
        } catch (IllegalArgumentException exception) {
            throw new AmqpRejectAndDontRequeueException("Invalid judging job submission identifier", exception);
        }
    }
}
