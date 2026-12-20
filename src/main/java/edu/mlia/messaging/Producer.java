package edu.mlia.messaging;

import jakarta.validation.Valid;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@Profile("producer")
class Producer {
    private final RabbitTemplate rabbit;
    private final String routingKey;

    Producer(RabbitTemplate rabbit, @Value("${lab.messaging.routing-key}") String routingKey) {
        this.rabbit = rabbit;
        this.routingKey = routingKey;
    }

    @PostMapping("/registrations")
    @ResponseStatus(HttpStatus.ACCEPTED)
    Registration create(@Valid @RequestBody Registration.Input input) {
        Registration event = new Registration(UUID.randomUUID(), input.name(), input.email());
        CorrelationData correlation = new CorrelationData(event.id().toString());
        try {
            rabbit.convertAndSend(Broker.EXCHANGE, routingKey, event, correlation);
            var confirmation = correlation.getFuture().get(5, TimeUnit.SECONDS);
            if (!confirmation.isAck() || correlation.getReturned() != null) {
                throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Le message n’a pas été routé.");
            }
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Publication interrompue.", interrupted);
        } catch (java.util.concurrent.ExecutionException | java.util.concurrent.TimeoutException
                 | org.springframework.amqp.AmqpException failure) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Le broker n’a pas confirmé la publication.", failure);
        }
        return event;
    }
}
