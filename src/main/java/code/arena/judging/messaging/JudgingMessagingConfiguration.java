package code.arena.judging.messaging;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.amqp.rabbit.annotation.EnableRabbit;
import org.springframework.scheduling.annotation.EnableScheduling;

@Configuration
@EnableRabbit
@EnableScheduling
public class JudgingMessagingConfiguration {
    public static final String EXCHANGE = "codearena.judging";
    public static final String JOB_QUEUE = "codearena.judging.jobs";
    public static final String JOB_ROUTING_KEY = "judging.submit";
    public static final String DEAD_LETTER_EXCHANGE = "codearena.judging.dead";
    public static final String DEAD_LETTER_QUEUE = "codearena.judging.dead.jobs";
    public static final String DEAD_LETTER_ROUTING_KEY = "judging.dead";

    @Bean
    DirectExchange judgingExchange() {
        return new DirectExchange(EXCHANGE, true, false);
    }

    @Bean
    Queue judgingQueue() {
        return QueueBuilder.durable(JOB_QUEUE)
                .deadLetterExchange(DEAD_LETTER_EXCHANGE)
                .deadLetterRoutingKey(DEAD_LETTER_ROUTING_KEY)
                .build();
    }

    @Bean
    Binding judgingBinding(Queue judgingQueue, DirectExchange judgingExchange) {
        return BindingBuilder.bind(judgingQueue).to(judgingExchange).with(JOB_ROUTING_KEY);
    }

    @Bean
    DirectExchange judgingDeadLetterExchange() {
        return new DirectExchange(DEAD_LETTER_EXCHANGE, true, false);
    }

    @Bean
    Queue judgingDeadLetterQueue() {
        return QueueBuilder.durable(DEAD_LETTER_QUEUE).build();
    }

    @Bean
    Binding judgingDeadLetterBinding(Queue judgingDeadLetterQueue, DirectExchange judgingDeadLetterExchange) {
        return BindingBuilder.bind(judgingDeadLetterQueue)
                .to(judgingDeadLetterExchange)
                .with(DEAD_LETTER_ROUTING_KEY);
    }
}
