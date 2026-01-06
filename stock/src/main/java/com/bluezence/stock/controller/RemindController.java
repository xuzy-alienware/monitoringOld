package com.bluezence.stock.controller;

import com.bluezence.stock.service.RemindSendService;
import com.bluezence.stock.service.RemindService;
import com.bluezence.stock.service.StockChooseService;
import org.apache.ibatis.annotations.Param;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/remind")
public class RemindController {

    @Autowired
    private RemindService remindService;

    @Autowired
    private StockChooseService stockChooseService;

    @Autowired
    private RemindSendService remindSendService;

    @RequestMapping("/index")
    public String index() {
        return "index";
    }

    @RequestMapping("/choose")
    @ResponseBody
    public List<Map<String, Object>> getChoose(@Param("days") int days) {
        return stockChooseService.getChooseByDays(days);
    }

    @RequestMapping("/hsb")
    @ResponseBody
    public String remind() {
        // 先采集最新股价
        remindService.remind();
        return "OK";
    }

    /**
     * 发送保存到阿里云查询
     * @return ok
     */
    @RequestMapping("/saveRemind")
    @ResponseBody
    public String saveRemind() {
        // 先采集最新股价
        remindSendService.sendRemind(1);
        return "OK";
    }
}
