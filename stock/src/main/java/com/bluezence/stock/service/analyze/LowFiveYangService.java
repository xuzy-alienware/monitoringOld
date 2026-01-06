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
public class LowFiveYangService extends AnalyzeRemindService {
    @Autowired
    private StockInfoService stockInfoService;

    @Autowired
    private RemindService remindService;

    /**
     * 抵挡五阳线
     *
     * @param code code
     * @param day  day
     */
    public List<StockChoose> analyzeLowFiveYang(String code, int day) {
        List<StockChoose> result = new ArrayList<>();
        List<StockInfo> all = stockInfoService.getStockInfos(code);
        int offset = 5;
        List<StockKlineRemind> reminds = remindService.getRemindFromRedis();
        all.forEach(stockInfo -> {
            List<StockKlineRemind> lines = getReminds(reminds, stockInfo.getCode(), day, offset);
            if (lines.size() >= offset + 1) {
                int limit_days = Math.min(lines.size(), day + offset);
                for (int i = 0; i < limit_days - offset; i++) {
                    // 五连阳股价区间为第一根阴线收盘价的实体三分之一上下
                    if (lines.get(i + 5).getPriceClose().compareTo(lines.get(i + 5).getPriceOpen()) >= 0) {
                        continue;
                    }
                    BigDecimal big =
                            lines.get(i + 5).getPriceClose().add(lines.get(i + 5).getPriceOpen().subtract(lines.get(i + 5).getPriceClose()).divide(BigDecimal.valueOf(2), 2, RoundingMode.FLOOR));
                    BigDecimal small =
                            lines.get(i + 5).getPriceClose().subtract(lines.get(i + 5).getPriceOpen().subtract(lines.get(i + 5).getPriceClose()).divide(BigDecimal.valueOf(2), 2, RoundingMode.FLOOR));
                    //第6根小阳线
                    if (lines.get(i).getYangSmall()
                            // 第5根小阳线
                            && lines.get(i + 1).getYangSmall()
                            // 第4根小阳线
                            && lines.get(i + 2).getYangSmall()
                            // 第3根小阳线
                            && lines.get(i + 3).getYangSmall()
                            // 第2根小阳线
                            && lines.get(i + 4).getYangSmall()
                            && lines.get(i).getPriceClose().compareTo(big) <= 0 && lines.get(i).getPriceOpen().compareTo(small) >= 0
                            && lines.get(i + 1).getPriceClose().compareTo(big) <= 0 && lines.get(i + 1).getPriceOpen().compareTo(small) >= 0
                            && lines.get(i + 2).getPriceClose().compareTo(big) <= 0 && lines.get(i + 2).getPriceOpen().compareTo(small) >= 0
                            && lines.get(i + 3).getPriceClose().compareTo(big) <= 0 && lines.get(i + 3).getPriceOpen().compareTo(small) >= 0
                            && lines.get(i + 4).getPriceClose().compareTo(big) <= 0 && lines.get(i + 4).getPriceOpen().compareTo(small) >= 0
                    ) {
                        StockChoose temp = null;
                        temp = new StockChoose(lines.get(i).getCode(), stockInfo.getName(),
                                lines.get(i).getTradeDay(),
                                lines.get(i).getPriceClose(),
                                lines.get(i).getIncreasePercent(),
                                // (当前价-开盘价)*100/(当前价-涨跌)
                                lines.get(i).getPriceClose().subtract(lines.get(i).getPriceOpen()).multiply(BigDecimal.valueOf(100)).
                                        divide(lines.get(i).getPriceClose().subtract(lines.get(i).getIncreaseAmount()), 2, RoundingMode.HALF_UP),
                                lines.get(i).getIncreaseSpeed(), "低位五阳线");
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
