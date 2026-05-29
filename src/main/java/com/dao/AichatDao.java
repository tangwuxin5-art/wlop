package com.dao;

import com.entity.AichatEntity;
import com.baomidou.mybatisplus.mapper.BaseMapper;
import java.util.List;
import org.apache.ibatis.annotations.Param;
import com.entity.view.AichatView;
import com.baomidou.mybatisplus.mapper.Wrapper;

/**
 * AI对话 Dao
 */
public interface AichatDao extends BaseMapper<AichatEntity> {

    List<AichatView> selectListView(@Param("ew") Wrapper<AichatEntity> wrapper);

    AichatView selectView(@Param("ew") Wrapper<AichatEntity> wrapper);
}

