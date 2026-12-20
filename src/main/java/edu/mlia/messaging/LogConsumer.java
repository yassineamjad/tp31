package edu.mlia.messaging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("log")
class LogConsumer {
    private static final Logger log = LoggerFactory.getLogger(LogConsumer.class);

    @RabbitListener(queues = "${lab.messaging.queue}")
    public void receive(Registration event) {
        log.info("Inscription reçue : {}", event.id());
    }
}
