package com.controller;

import com.annotation.IgnoreAuth;
import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.entity.AichatEntity;
import com.service.AichatService;
import com.utils.AliyunQwenUtil;
import com.utils.PageUtils;
import com.utils.R;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.Date;
import java.util.Map;

/**
 * AI对话
 * 后端接口
 */
@RestController
@RequestMapping("/aichat")
public class AichatController {

    @Autowired
    private AichatService aichatService;

    @Autowired
    private AliyunQwenUtil aliyunQwenUtil;

    /**
     * 智能对话（核心接口）
     * @param params 包含question字段
     * @param request HTTP请求
     * @return AI回答
     */
    @RequestMapping("/chat")
    public R chat(@RequestBody Map<String, Object> params, HttpServletRequest request) {
        String question = (String) params.get("question");

        if (question == null || question.trim().isEmpty()) {
            return R.error("请输入您的问题");
        }

        // 获取当前用户信息
        Long userid = null;
        String username = "游客";
        Object userIdObj = request.getSession().getAttribute("userId");
        Object userNameObj = request.getSession().getAttribute("username");

        if (userIdObj != null) {
            userid = Long.valueOf(userIdObj.toString());
        }
        if (userNameObj != null) {
            username = userNameObj.toString();
        }

        // 调用阿里云AI获取回答
        String answer = aliyunQwenUtil.chat(question);

        // 保存对话记录
        AichatEntity chatRecord = new AichatEntity();
        chatRecord.setUserid(userid);
        chatRecord.setUsername(username);
        chatRecord.setQuestion(question);
        chatRecord.setAnswer(answer);
        chatRecord.setAsktime(new Date());
        chatRecord.setType("text");
        aichatService.insert(chatRecord);

        return R.ok().put("data", answer);
    }

    /**
     * 对话历史记录
     */
    @RequestMapping("/history")
    public R history(@RequestParam Map<String, Object> params, HttpServletRequest request) {
        Object userIdObj = request.getSession().getAttribute("userId");

        if (userIdObj == null) {
            return R.error("请先登录");
        }

        Long userid = Long.valueOf(userIdObj.toString());
        EntityWrapper<AichatEntity> ew = new EntityWrapper<>();
        ew.eq("userid", userid);
        ew.orderBy("asktime", false);

        PageUtils page = aichatService.queryPage(params);
        return R.ok().put("data", page);
    }

    /**
     * 删除对话记录
     */
    @RequestMapping("/delete")
    public R delete(@RequestBody Long[] ids) {
        aichatService.deleteBatchIds(java.util.Arrays.asList(ids));
        return R.ok();
    }
}

