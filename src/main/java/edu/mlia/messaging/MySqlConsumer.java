package edu.mlia.messaging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

@Component
@Profile("mysql")
class MySqlConsumer {
    private static final Logger log = LoggerFactory.getLogger(MySqlConsumer.class);
    private final JdbcClient jdbc;

    MySqlConsumer(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @RabbitListener(queues = "${lab.messaging.queue}")
    public void receive(Registration event) {
        jdbc.sql("""
                insert into registrations (id, name, email) values (:id, :name, :email)
                on duplicate key update id = id
                """)
                .param("id", event.id().toString())
                .param("name", event.name())
                .param("email", event.email()).update();
        log.info("Inscription enregistrée : {}", event.id());
    }
}
