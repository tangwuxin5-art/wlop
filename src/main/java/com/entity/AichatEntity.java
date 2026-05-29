package com.entity;

import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableName;
import com.baomidou.mybatisplus.enums.IdType;
import lombok.Data;
import java.io.Serializable;
import java.util.Date;

/**
 * AI对话记录
 */
@Data
@TableName("aichat")
public class AichatEntity implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userid;

    private String username;

    private String question;

    private String answer;

    private Date asktime;

    private String type;
}
