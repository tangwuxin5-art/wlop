package com.service;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.service.IService;
import com.utils.PageUtils;
import com.entity.AichatEntity;
import java.util.Map;

/**
 * AI对话服务
 */
public interface AichatService extends IService<AichatEntity> {
    PageUtils queryPage(Map<String, Object> params);
}

