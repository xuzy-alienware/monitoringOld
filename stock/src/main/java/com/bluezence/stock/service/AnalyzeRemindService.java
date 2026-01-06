package com.bluezence.stock.service;

import com.bluezence.stock.entity.StockChoose;
import com.bluezence.stock.entity.StockKlineRemind;
import com.bluezence.stock.entity.StockTechnical;
import com.bluezence.stock.enums.TrendEnums;
import com.bluezence.stock.mapper.StockDivideDetailMapper;
import com.bluezence.stock.mapper.StockKlineRemindMapper;
import com.bluezence.stock.mapper.StockTechnicalMapper;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.stream.Collectors;

public class AnalyzeRemindService {

    @Autowired
    private StockOpenService stockOpenService;

    @Autowired
    private StockKlineRemindMapper stockKlineRemindMapper;

    @Autowired
    private StockTechnicalMapper stockTechnicalMapper;

    /**
     * @param reminds reminds
     * @param code    code
     * @param day     多少天
     * @param offset  需要向前偏查询多少天
     * @return List<StockKlineRemind>
     */
    protected List<StockKlineRemind> getReminds(List<StockKlineRemind> reminds, String code, int day, int offset) {
        // 今日列表
        reminds = reminds.stream().filter(remind -> remind.getCode().equals(code)).collect(Collectors.toList());
        if (reminds.size() > 0 && day + offset > 1) {
            List<StockKlineRemind> lines_before = stockKlineRemindMapper.selectRemindByCodeAndLimitDays(code,
                    day + offset - 1, stockOpenService.getCurrentTradeDay());
            reminds.addAll(lines_before);
        }
        return reminds;
    }

    /**
     * 过滤出沪深、排除退市ST
     *
     * @param results results
     * @return StockChoose
     */
    protected List<StockChoose> appendFilter(List<StockChoose> results) {
        return results.stream().filter(item ->
                (item.getCode().startsWith("00") || item.getCode().startsWith("60") || item.getCode().startsWith("30")) && !item.getName().contains("退")
                        && !item.getName().contains("ST")
                        && stockOpenService.getCurrentTradeDay().equals(item.getTradeDay())
        ).collect(Collectors.toList()
        );
    }

    /**
     * 趋势分析
     *
     * @param temp
     */
    protected void setTrend(StockChoose temp) {
        List<StockTechnical> techs = stockTechnicalMapper.selectRemindByCodeAndLimitDays(temp.getCode(), 3,
                temp.getTradeDay());
        StockTechnical tech0 = techs.get(0);
        StockTechnical tech1 = techs.get(1);
        StockTechnical tech2 = techs.get(2);

        // macd1 > macd2
        if (tech1.getMacd().compareTo(tech2.getMacd()) >= 0) {
            if (tech0.getMacd().compareTo(tech1.getMacd()) <= 0) {
                temp.setTrend(TrendEnums.TOP.getTrend());
            } else {
                if (tech0.getMacd().subtract(tech1.getMacd()).compareTo(tech1.getMacd().subtract(tech2.getMacd())) < 0) {
                    temp.setTrend(TrendEnums.UP_SLOW.getTrend());
                } else {
                    temp.setTrend(TrendEnums.UP_QUICK.getTrend());
                }
            }
        } else {
            if (tech0.getMacd().compareTo(tech1.getMacd()) >= 0) {
                temp.setTrend(TrendEnums.BOTTOM.getTrend());
            } else {
                if (tech0.getMacd().subtract(tech1.getMacd()).compareTo(tech1.getMacd().subtract(tech2.getMacd())) < 0) {
                    temp.setTrend(TrendEnums.DOWN_QUICK.getTrend());
                } else {
                    temp.setTrend(TrendEnums.DOWN_SLOW.getTrend());
                }
            }
        }
    }

}
