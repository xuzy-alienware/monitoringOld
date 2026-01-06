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
public class RiseTwoStarService extends AnalyzeRemindService {
    @Autowired
    private StockInfoService stockInfoService;

    @Autowired
    private RemindService remindService;

    /**
     * 上涨二颗星
     *
     * @param code code
     * @param day  day
     * @return List<AnalyzeResult>
     */
    public List<StockChoose> analyzeRiseTwoStar(String code, int day) {
        List<StockChoose> result = new ArrayList<>();
        List<StockInfo> all = stockInfoService.getStockInfos(code);
        int offset = 2;
        List<StockKlineRemind> reminds = remindService.getRemindFromRedis();
        all.forEach(stockInfo -> {
            List<StockKlineRemind> lines = getReminds(reminds, stockInfo.getCode(), day, offset);
            if (lines.size() >= offset + 1) {
                int limit_days = Math.min(lines.size(), day + offset);
                for (int i = 0; i < limit_days - offset; i++) {
                    // 第一根为大阳线
                    // 第二根和第三根是小阴线或小阳线(十字星包含在小阳线)
                    // 第二根第三根在第一根上方
                    if ((lines.get(i + 2).getYangBig() || lines.get(i + 2).getYangMiddle())
                            && (lines.get(i + 1).getYangSmall() || lines.get(i + 1).getYinSmall())
                            && (lines.get(i).getYangSmall() || lines.get(i).getYinSmall())
                            // 第二根和第三根的开盘价或收盘价取小 在第一根阳线的10%以上
                            && lines.get(i + 1).getPriceClose().min(lines.get(i + 1).getPriceOpen()).compareTo(lines.get(i + 2).getPriceClose().multiply(BigDecimal.valueOf(0.8)).add(lines.get(i + 2).getPriceOpen().multiply(BigDecimal.valueOf(0.2)))) >= 0
                            && lines.get(i).getPriceClose().min(lines.get(i).getPriceOpen()).compareTo(lines.get(i + 2).getPriceClose().multiply(BigDecimal.valueOf(0.8)).add(lines.get(i + 2).getPriceOpen().multiply(BigDecimal.valueOf(0.2)))) >= 0
                            // 第二根和第三根的开盘价或收盘价取大 在第一根阳线以上10%以内
                            && lines.get(i + 1).getPriceClose().max(lines.get(i + 1).getPriceOpen()).compareTo(lines.get(i + 2).getPriceClose().multiply(BigDecimal.valueOf(1.2)).subtract(lines.get(i + 2).getPriceOpen().multiply(BigDecimal.valueOf(0.2)))) <= 0
                            && lines.get(i).getPriceClose().max(lines.get(i).getPriceOpen()).compareTo(lines.get(i + 2).getPriceClose().multiply(BigDecimal.valueOf(1.2)).subtract(lines.get(i + 2).getPriceOpen().multiply(BigDecimal.valueOf(0.2)))) <= 0
                            // 新增成交量逐渐减小
                            && lines.get(i + 2).getTradeVolume().compareTo(lines.get(i + 1).getTradeVolume()) > 0
                            && lines.get(i + 1).getTradeVolume().compareTo(lines.get(i).getTradeVolume()) > 0
                    ) {
                        StockChoose temp = null;
                        temp = new StockChoose(lines.get(i).getCode(), stockInfo.getName(),
                                lines.get(i).getTradeDay(),
                                lines.get(i).getPriceClose(),
                                lines.get(i).getIncreasePercent(),
                                // (当前价-开盘价)*100/(当前价-涨跌)
                                lines.get(i).getPriceClose().subtract(lines.get(i).getPriceOpen()).multiply(BigDecimal.valueOf(100)).
                                        divide(lines.get(i).getPriceClose().subtract(lines.get(i).getIncreaseAmount()), 2, RoundingMode.HALF_UP),
                                lines.get(i).getIncreaseSpeed(), "上涨二颗星");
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

    public StringBuffer appendRiseTwoStar(StringBuffer sb) {
        List<StockChoose> riseTwoStar = analyzeRiseTwoStar(null, 1);
        if (CollectionUtils.isNotEmpty(riseTwoStar)) {
            riseTwoStar = appendFilter(riseTwoStar);
            if (riseTwoStar.size() > 0) {
                sb.append("★★上涨二颗星★★\r\n");
                riseTwoStar.forEach(item -> sb.append(item).append("\r\n"));
            }
            sb.append("\r\n");
        }
        return sb;
    }
}
