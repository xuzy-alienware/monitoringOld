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
public class DeHammerLineService extends AnalyzeRemindService {
    @Autowired
    private StockInfoService stockInfoService;

    @Autowired
    private RemindService remindService;

    /**
     * 分析倒锤头线
     *
     * @param code code
     * @param day  day
     */
    public List<StockChoose> analyzeDeHammerLine(String code, int day) {
        List<StockChoose> result = new ArrayList<>();
        List<StockInfo> all = stockInfoService.getStockInfos(code);
        int offset = 1;
        List<StockKlineRemind> reminds = remindService.getRemindFromRedis();
        all.forEach(stockInfo -> {
            List<StockKlineRemind> lines = getReminds(reminds, stockInfo.getCode(), day, offset);
            if (lines.size() >= offset + 1) {
                int limit_days = Math.min(lines.size(), day + offset);
                for (int i = 0; i < limit_days - offset; i++) {
                    // 下跌行情（第一根为中阴线或大阴线）
                    if ((lines.get(i + 1).getYinMiddle() || lines.get(i + 1).getYinBig())
                            // 倒锤头线没有下影线
                            && lines.get(i).getPriceMin().compareTo(lines.get(i).getPriceClose().min(lines.get(i).getPriceOpen())) == 0
                            // 倒锤头线是小阴线或小阳线
                            && (lines.get(i).getYangSmall() || lines.get(i).getYinSmall())
                            // 上影线分两种情况
                            // 1：开盘价与收盘价不等，上影线大于实体的4倍
                            // 或
                            // 2：开盘价与收盘价相等，当天振幅大于3%
                            && ((!lines.get(i).getPriceClose().equals(lines.get(i).getPriceOpen()) && lines.get(i).getPriceMax().subtract(lines.get(i).getPriceClose().max(lines.get(i).getPriceOpen()))
                            .divide(lines.get(i).getPriceClose().subtract(lines.get(i).getPriceOpen()).abs(), 2,
                                    RoundingMode.FLOOR)
                            .doubleValue() > 4) ||
                            (lines.get(i).getPriceClose().equals(lines.get(i).getPriceOpen()) && lines.get(i).getIndecreasePercent().compareTo(BigDecimal.valueOf(3)) >= 0)
                    )
                            // 锤头线实体在阴线下方
                            && lines.get(i).getPriceClose().max(lines.get(i).getPriceOpen()).compareTo(lines.get(i + 1).getPriceClose()) < 0
                    ) {
                        StockChoose temp = null;
                        temp = new StockChoose(lines.get(i).getCode(), stockInfo.getName(),
                                lines.get(i).getTradeDay(),
                                lines.get(i).getPriceClose(),
                                lines.get(i).getIncreasePercent(),
                                // (当前价-开盘价)*100/(当前价-涨跌)
                                lines.get(i).getPriceClose().subtract(lines.get(i).getPriceOpen()).multiply(BigDecimal.valueOf(100)).
                                        divide(lines.get(i).getPriceClose().subtract(lines.get(i).getIncreaseAmount()), 2, RoundingMode.HALF_UP),
                                lines.get(i).getIncreaseSpeed(), "倒锤头线");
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

    public StringBuffer appendDeHammerLine(StringBuffer sb) {
        List<StockChoose> deHammerLine = analyzeDeHammerLine(null, 1);
        if (CollectionUtils.isNotEmpty(deHammerLine)) {
            deHammerLine = appendFilter(deHammerLine);
            if (deHammerLine.size() > 0) {
                sb.append("★★倒锤头线★★\r\n");
                deHammerLine.forEach(item -> sb.append(item).append("\r\n"));
            }
            sb.append("\r\n");
        }
        return sb;
    }
}
