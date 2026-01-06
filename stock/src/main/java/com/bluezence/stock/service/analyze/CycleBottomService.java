package com.bluezence.stock.service.analyze;

import com.bluezence.stock.entity.StockChoose;
import com.bluezence.stock.entity.StockInfo;
import com.bluezence.stock.entity.StockKlineRemind;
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
public class CycleBottomService extends AnalyzeRemindService {
    @Autowired
    private StockInfoService stockInfoService;

    @Autowired
    private RemindService remindService;

    /**
     * 分析弧形底
     *
     * @param code code
     * @param day  day
     */
    public List<StockChoose> analyzeCycleBottom(String code, int day) {
        List<StockChoose> result = new ArrayList<>();
        List<StockInfo> all = stockInfoService.getStockInfos(code);
        int offset = 5;
        List<StockKlineRemind> reminds = remindService.getRemindFromRedis();
        all.forEach(stockInfo -> {
            List<StockKlineRemind> lines = getReminds(reminds, stockInfo.getCode(), day, offset);
            if (lines.size() >= offset + 1) {
                int limit_days = Math.min(lines.size(), day + offset);
                for (int i = 0; i < limit_days - offset; i++) {
                    // i是大阳线或中阳线
                    // i+1, i+2, i+3, i+4是小阴小阳线
                    // i+5 大阴线
                    if ((lines.get(i).getYangBig() || lines.get(i).getYangMiddle())
                            && (lines.get(i + 1).getYinSmall() || lines.get(i + 1).getYangSmall())
                            && lines.get(i).getPriceMin().compareTo(lines.get(i + 1).getPriceMax()) > 0
                            && (lines.get(i + 2).getYinSmall() || lines.get(i + 2).getYangSmall())
                            && (lines.get(i + 3).getYinSmall() || lines.get(i + 3).getYangSmall())
                            && (lines.get(i + 4).getYinSmall() || lines.get(i + 4).getYangSmall())
                            && (lines.get(i + 5).getYinBig() || lines.get(i + 5).getYinMiddle())
                    ) {
                        StockChoose temp = null;
                        temp = new StockChoose(lines.get(i).getCode(), stockInfo.getName(),
                                lines.get(i).getTradeDay(),
                                lines.get(i).getPriceClose(),
                                lines.get(i).getIncreasePercent(),
                                // (当前价-开盘价)*100/(当前价-涨跌)
                                lines.get(i).getPriceClose().subtract(lines.get(i).getPriceOpen()).multiply(BigDecimal.valueOf(100)).
                                        divide(lines.get(i).getPriceClose().subtract(lines.get(i).getIncreaseAmount()), 2, RoundingMode.HALF_UP),
                                lines.get(i).getIncreaseSpeed(), "圆底");
                        if (temp != null) {
                            setTrend(temp);
                            result.add(temp);
                        }
                    }

                }
            }
        });
        return result;
    }
}
