package com.personal.mq.consumer;

import com.personal.dto.ContactDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class ContactConsumer {

    private static final Logger log = LoggerFactory.getLogger(ContactConsumer.class);

    @RabbitListener(queues = "contact.queue")
    public void handleContactMessage(ContactDTO contactDTO) {
        log.info("收到新的留言消息 - 来自: {}, 邮箱: {}, 内容: {}",
                contactDTO.getName(),
                contactDTO.getEmail(),
                contactDTO.getMessage());

        // TODO: 异步处理 - 发送邮件通知管理员
        // TODO: 异步处理 - 记录日志到文件或数据库
    }
}