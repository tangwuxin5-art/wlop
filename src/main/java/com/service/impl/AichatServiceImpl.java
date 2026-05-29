package com.service.impl;

import org.springframework.stereotype.Service;
import java.util.Map;
import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.plugins.Page;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.utils.PageUtils;
import com.utils.Query;

import com.dao.AichatDao;
import com.entity.AichatEntity;
import com.service.AichatService;

@Service("aichatService")
public class AichatServiceImpl extends ServiceImpl<AichatDao, AichatEntity> implements AichatService {

    @Override
    public PageUtils queryPage(Map<String, Object> params) {
        Page<AichatEntity> page = this.selectPage(
                new Query<AichatEntity>(params).getPage(),
                new EntityWrapper<AichatEntity>()
        );
        return new PageUtils(page);
    }
}
