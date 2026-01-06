package com.bluezence.stock.service.analyze;

import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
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
public class YangMiddleService extends AnalyzeRemindService {
    @Autowired
    private StockInfoService stockInfoService;

    @Autowired
    private RemindService remindService;

    /**
     * 中阳线
     *
     * @param code code
     * @param day  day
     * @return List<StockChoose>
     */
    public List<StockChoose> analyzeYangMiddle(String code, int day, boolean isRealTime) {
        List<StockChoose> result = new ArrayList<>();
        List<StockInfo> all = stockInfoService.getStockInfos(code);
        int offset = 0;
        List<StockKlineRemind> reminds = remindService.getRemindFromRedis();
        all.forEach(stockInfo -> {
            List<StockKlineRemind> lines = getReminds(reminds, stockInfo.getCode(), day, offset);
            if (lines.size() >= offset + 1) {
                int limit_days = Math.min(lines.size(), day);
                for (int i = 0; i < limit_days; i++) {
                    // 第一根是中阴线或大阴线
                    if (lines.get(i).getYangMiddle()) {
                        StockChoose temp = null;
                        if (isRealTime) {
                            if (lines.get(i).getIncreaseSpeed().compareTo(BigDecimal.valueOf(1)) >= 0) {
                                temp = new StockChoose(lines.get(i).getCode(), stockInfo.getName(),
                                        lines.get(i).getTradeDay(),
                                        lines.get(i).getPriceClose(),
                                        lines.get(i).getIncreasePercent(),
                                        // (当前价-开盘价)*100/(当前价-涨跌)
                                        lines.get(i).getPriceClose().subtract(lines.get(i).getPriceOpen()).multiply(BigDecimal.valueOf(100)).
                                                divide(lines.get(i).getPriceClose().subtract(lines.get(i).getIncreaseAmount()), 2, RoundingMode.HALF_UP),
                                        lines.get(i).getIncreaseSpeed());
                            }
                        } else {
                            temp = new StockChoose(lines.get(i).getCode(), stockInfo.getName(),
                                    lines.get(i).getTradeDay(),
                                    lines.get(i).getPriceClose(),
                                    lines.get(i).getIncreasePercent(),
                                    // (当前价-开盘价)*100/(当前价-涨跌)
                                    lines.get(i).getPriceClose().subtract(lines.get(i).getPriceOpen()).multiply(BigDecimal.valueOf(100)).
                                            divide(lines.get(i).getPriceClose().subtract(lines.get(i).getIncreaseAmount()), 2, RoundingMode.HALF_UP),
                                    lines.get(i).getIncreaseSpeed());
                        }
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

    public StringBuffer appendYangMiddle(StringBuffer sb) {
        List<StockChoose> yangMiddle = analyzeYangMiddle(null, 1, true);
        if (CollectionUtils.isNotEmpty(yangMiddle)) {
            yangMiddle = appendFilter(yangMiddle);
            if (yangMiddle.size() > 0) {
                sb.append("★★中阳线★★\r\n");
                yangMiddle.forEach(item -> sb.append(item).append("\r\n"));
            }
            sb.append("\r\n");
        }
        return sb;
    }
}
