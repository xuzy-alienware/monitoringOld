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
public class RedBlackRedService extends AnalyzeRemindService {
    @Autowired
    private StockInfoService stockInfoService;

    @Autowired
    private RemindService remindService;

    /**
     * 两红夹一黑
     *
     * @param code code
     * @param day  day
     * @return List<AnalyzeResult>
     */
    public List<StockChoose> analyzeRedBlackRed(String code, int day) {
        List<StockChoose> result = new ArrayList<>();
        List<StockInfo> all = stockInfoService.getStockInfos(code);
        int offset = 2;
        List<StockKlineRemind> reminds = remindService.getRemindFromRedis();
        all.forEach(stockInfo -> {
            List<StockKlineRemind> lines = getReminds(reminds, stockInfo.getCode(), day, offset);
            if (lines.size() >= offset + 1) {
                int limit_days = Math.min(lines.size(), day + offset);
                for (int i = 0; i < limit_days - offset; i++) {
                    // 第一根为大中阳线
                    // 第二根为大中阴线
                    // 第三根大中阳线
                    // 第二根的收盘价比第一根和第三根的开盘价高
                    // 第二根的开盘价比第一根和第三根的收盘价低
                    if ((lines.get(i + 2).getYangBig() || lines.get(i + 2).getYangMiddle())
                            && (lines.get(i + 1).getYinBig() || lines.get(i + 1).getYinMiddle())
                            && (lines.get(i).getYangBig() || lines.get(i).getYangMiddle())
                            && lines.get(i + 1).getPriceClose().compareTo(lines.get(i + 2).getPriceOpen()) > 0
                            && lines.get(i + 1).getPriceClose().compareTo(lines.get(i).getPriceOpen()) > 0
                            && lines.get(i + 1).getPriceOpen().compareTo(lines.get(i + 2).getPriceClose()) < 0
                            && lines.get(i + 1).getPriceOpen().compareTo(lines.get(i).getPriceClose()) < 0
                    ) {
                        StockChoose temp = null;
                        temp = new StockChoose(lines.get(i).getCode(), stockInfo.getName(),
                                lines.get(i).getTradeDay(),
                                lines.get(i).getPriceClose(),
                                lines.get(i).getIncreasePercent(),
                                // (当前价-开盘价)*100/(当前价-涨跌)
                                lines.get(i).getPriceClose().subtract(lines.get(i).getPriceOpen()).multiply(BigDecimal.valueOf(100)).
                                        divide(lines.get(i).getPriceClose().subtract(lines.get(i).getIncreaseAmount()), 2, RoundingMode.HALF_UP),
                                lines.get(i).getIncreaseSpeed(), "两红夹一黑");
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
