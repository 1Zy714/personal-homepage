package com.personal.config;

import org.springframework.amqp.core.Queue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {

    public static final String CONTACT_QUEUE = "contact.queue";

    @Bean
    public Queue contactQueue() {
        return new Queue(CONTACT_QUEUE, true);
    }
}