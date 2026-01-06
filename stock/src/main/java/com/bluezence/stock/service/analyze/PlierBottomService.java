package com.bluezence.stock.service.analyze;

import com.bluezence.stock.entity.StockChoose;
import com.bluezence.stock.entity.StockInfo;
import com.bluezence.stock.entity.StockKlineRemind;
import com.bluezence.stock.entity.StockTechnical;
import com.bluezence.stock.mapper.StockTechnicalMapper;
import com.bluezence.stock.service.AnalyzeRemindService;
import com.bluezence.stock.service.RemindService;
import com.bluezence.stock.service.StockInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

@Service
public class PlierBottomService extends AnalyzeRemindService {
    @Autowired
    private StockInfoService stockInfoService;

    @Autowired
    private RemindService remindService;

    @Autowired
    private StockTechnicalMapper stockTechnicalMapper;

    /**
     * 分析钳子底
     *
     * @param code code
     * @param day  day
     */
    public List<StockChoose> analyzePlierBottom(String code, int day) {
        List<StockChoose> result = new ArrayList<>();
        List<StockInfo> all = stockInfoService.getStockInfos(code);
        int offset = 2;
        List<StockKlineRemind> reminds = remindService.getRemindFromRedis();
        all.forEach(stockInfo -> {
            List<StockKlineRemind> lines = getReminds(reminds, stockInfo.getCode(), day, offset);
            if (lines.size() >= offset + 1) {
                int limit_days = Math.min(lines.size(), day + offset);
                for (int i = 0; i < limit_days - offset; i++) {
                    // n+1的最低价小于n+2的最低价，n的最低价等于n+1的最低价
                    if (lines.get(i).getPriceMin().equals(lines.get(i + 1).getPriceMin())
                            && lines.get(i + 1).getPriceMin().compareTo(lines.get(i + 2).getPriceMin()) < 0
                            && lines.get(i).getPriceClose().compareTo(lines.get(i).getPriceOpen()) > 0
                            && lines.get(i+1).getPriceClose().compareTo(lines.get(i+1).getPriceOpen()) > 0
                    ) {
                        // 三根阴线至少有一个的最低点在boll线下轨下方
                        StockTechnical tech0 = stockTechnicalMapper.queryByCodeAndDay(stockInfo.getCode(),
                                lines.get(i).getTradeDay());
                        StockTechnical tech1 = stockTechnicalMapper.queryByCodeAndDay(stockInfo.getCode(),
                                lines.get(i + 1).getTradeDay());
                        if (tech0 != null && tech1 != null &&
                                tech0.getLowBoll() != null && tech1.getLowBoll() != null &&
                                (lines.get(i).getPriceMin().compareTo(tech0.getLowBoll()) < 0
                                        || lines.get(i + 1).getPriceMin().compareTo(tech1.getLowBoll()) < 0)
                                // 排除上轨、下轨都向下的垃圾
                                // && (tech0.getUpBoll().compareTo(tech1.getUpBoll()) > 0 || tech0.getLowBoll()
                                // .compareTo(tech1.getLowBoll()) > 0)
                                // 区间不能太小
                                && tech0.getAverage20().subtract(tech0.getLowBoll())
                                .compareTo(lines.get(0).getPriceClose().multiply(BigDecimal.valueOf(0.02))) > 0
                        ) {
                            StockChoose temp = null;
                            temp = new StockChoose(lines.get(i).getCode(), stockInfo.getName(),
                                    lines.get(i).getTradeDay(),
                                    lines.get(i).getPriceClose(),
                                    lines.get(i).getIncreasePercent(),
                                    // (当前价-开盘价)*100/(当前价-涨跌)
                                    lines.get(i).getPriceClose().subtract(lines.get(i).getPriceOpen()).multiply(BigDecimal.valueOf(100)).
                                            divide(lines.get(i).getPriceClose().subtract(lines.get(i).getIncreaseAmount()), 2, RoundingMode.HALF_UP),
                                    lines.get(i).getIncreaseSpeed(), "平底");
                            if (temp != null) {
                                setTrend(temp);
                                result.add(temp);
                            }
                        }

                    }
                }
            }
        });
        return result;
    }
}
