package com.personal.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("contact")
public class Contact {
    @TableId(type = IdType.AUTO)
    private Long id;

    private String name;

    private String email;

    private String message;

    private Integer isRead; // 0-unread, 1-read

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
}