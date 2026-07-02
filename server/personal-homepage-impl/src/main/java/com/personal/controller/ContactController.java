package com.personal.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.personal.common.Result;
import com.personal.dto.ContactDTO;
import com.personal.entity.Contact;
import com.personal.mq.producer.ContactProducer;
import com.personal.service.ContactService;
import jakarta.validation.Valid;
import org.springframework.beans.BeanUtils;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/contact")
public class ContactController {

    private final ContactService contactService;
    private final ContactProducer contactProducer;

    public ContactController(ContactService contactService, ContactProducer contactProducer) {
        this.contactService = contactService;
        this.contactProducer = contactProducer;
    }

    @PostMapping
    public Result<Void> submit(@Valid @RequestBody ContactDTO dto) {
        // 保存到数据库
        Contact contact = new Contact();
        BeanUtils.copyProperties(dto, contact);
        contactService.save(contact);

        // 异步发送消息到 RabbitMQ
        contactProducer.sendContactMessage(dto);

        return Result.success();
    }

    @GetMapping
    public Result<Page<Contact>> list(@RequestParam(defaultValue = "1") int page,
                                      @RequestParam(defaultValue = "10") int size) {
        Page<Contact> p = new Page<>(page, size);
        contactService.page(p, new LambdaQueryWrapper<Contact>()
                .orderByDesc(Contact::getCreatedAt));
        return Result.success(p);
    }
}