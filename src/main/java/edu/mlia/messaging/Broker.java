package edu.mlia.messaging;

import org.springframework.amqp.core.*;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
class Broker {
    static final String EXCHANGE = "tp31.events";

    @Bean
    DirectExchange exchange() { return new DirectExchange(EXCHANGE); }

    @Bean
    Queue registrations(@Value("${lab.messaging.queue}") String name) {
        return QueueBuilder.durable(name).deadLetterExchange("tp31.failed").build();
    }

    @Bean
    FanoutExchange failedExchange() {
        return new FanoutExchange("tp31.failed");
    }

    @Bean
    Queue failedRegistrations() { return QueueBuilder.durable("tp31.failed").build(); }

    @Bean
    Binding registrationsBinding(Queue registrations, DirectExchange exchange,
                                 @Value("${lab.messaging.routing-key}") String routingKey) {
        return BindingBuilder.bind(registrations).to(exchange).with(routingKey);
    }

    @Bean
    Binding failureBinding(Queue failedRegistrations, FanoutExchange failedExchange) {
        return BindingBuilder.bind(failedRegistrations).to(failedExchange);
    }

    @Bean
    Jackson2JsonMessageConverter jsonConverter() {
        return new Jackson2JsonMessageConverter("edu.mlia.messaging");
    }
}
