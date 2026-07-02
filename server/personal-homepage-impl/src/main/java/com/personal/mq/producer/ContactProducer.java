package com.personal.mq.producer;

import com.personal.config.RabbitConfig;
import com.personal.dto.ContactDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Component
public class ContactProducer {

    private static final Logger log = LoggerFactory.getLogger(ContactProducer.class);

    private final RabbitTemplate rabbitTemplate;

    public ContactProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void sendContactMessage(ContactDTO contactDTO) {
        try {
            rabbitTemplate.convertAndSend(RabbitConfig.CONTACT_QUEUE, contactDTO);
            log.info("留言消息已发送到队列: {}", contactDTO.getEmail());
        } catch (Exception e) {
            log.error("留言消息发送失败: {}", e.getMessage());
        }
    }
}
