package com.bluezence.stock.service;

import com.bluezence.stock.mapper.StockOpenMapper;
import com.bluezence.stock.utils.DateUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class StockOpenService {

    @Autowired
    private StockOpenMapper stockOpenMapper;

    public List<Integer> getOpenDays() {
        return stockOpenMapper.getOpenDays(DateUtil.getCurrentDateStr());
    }

    /**
     * 设置当前交易日
     */
    public void setOpenTradeDay() {
        DateUtil.tradeDays = getOpenDays();
    }

    /**
     * 获取当前交易日
     * @return int
     */
    public Integer getCurrentTradeDay() {
        // 如果当前交易日没有初始化，则初始化交易日列表
        if (DateUtil.tradeDays == null) {
            setOpenTradeDay();
        }
        return DateUtil.tradeDays.get(0);
    }

    /**
     * 获取上一交易日的日期
     * @return int
     */
    public Integer getPreviousTradeDay() {
        if (DateUtil.tradeDays == null) {
            setOpenTradeDay();
        }
        return DateUtil.tradeDays.get(1);
    }

    /**
     * 交易时间
     * @return
     */
    public boolean isTradeTime() {
        if (!DateUtil.betweenCalendar("9:25", "11:33") && !DateUtil.betweenCalendar("13:00", "15:5")) {
            return false;
        } else {
            return true;
        }
    }

}
