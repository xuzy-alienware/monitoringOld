package com.bluezence.stock.service.analyze;

import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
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
public class OneCrossThreeService extends AnalyzeRemindService {
    @Autowired
    private StockInfoService stockInfoService;

    @Autowired
    private RemindService remindService;

    @Autowired
    private StockTechnicalMapper stockTechnicalMapper;

    /**
     * 分析一阳穿三线
     *
     * @param code code
     * @param day  day
     */
    public List<StockChoose> analyzeOneCrossThree(String code, int day, Integer tradeDay) {
        List<StockChoose> result = new ArrayList<>();
        List<StockInfo> all = stockInfoService.getStockInfos(code);
        int offset = 0;
        List<StockKlineRemind> reminds = remindService.getRemindFromRedis();
        all.forEach(stockInfo -> {
            List<StockKlineRemind> lines = getReminds(reminds, stockInfo.getCode(), day, offset);
            if (lines.size() >= offset + 1) {
                int limit_days = Math.min(lines.size(), day + offset);
                for (int i = 0; i < limit_days - offset; i++) {
                    // 拿到当天的技术指标
                    StockKlineRemind line = lines.get(i);

                    if (tradeDay != null && !line.getTradeDay().equals(tradeDay)) {
                        continue;
                    }

                    StockTechnical tech =  stockTechnicalMapper.queryByCodeAndDay(stockInfo.getCode(),
                            line.getTradeDay());

                    // 存在5日 10日 20日均线
                    // 并且收为阳线
                    if (tech != null && tech.getAverage5() != null && tech.getAverage10() != null && tech.getAverage20() != null
                            && line.getPriceClose().compareTo(line.getPriceOpen()) > 0) {
                        double min = Math.min(Math.min(tech.getAverage5().doubleValue(),
                                tech.getAverage10().doubleValue()), tech.getAverage20().doubleValue());
                        double max = Math.max(Math.max(tech.getAverage5().doubleValue(),
                                tech.getAverage10().doubleValue()), tech.getAverage20().doubleValue());
                        if (line.getPriceOpen().doubleValue() <= min && line.getPriceClose().doubleValue() >= max) {
                            StockChoose temp = null;
                            temp = new StockChoose(lines.get(i).getCode(), stockInfo.getName(),
                                    lines.get(i).getTradeDay(),
                                    lines.get(i).getPriceClose(),
                                    lines.get(i).getIncreasePercent(),
                                    // (当前价-开盘价)*100/(当前价-涨跌)
                                    lines.get(i).getPriceClose().subtract(lines.get(i).getPriceOpen()).multiply(BigDecimal.valueOf(100)).
                                            divide(lines.get(i).getPriceClose().subtract(lines.get(i).getIncreaseAmount()), 2, RoundingMode.HALF_UP),
                                    lines.get(i).getIncreaseSpeed(), "一阳穿三线");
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

    public StringBuffer appendOneCrossThree(StringBuffer sb) {
        List<StockChoose> oneCrossThree = analyzeOneCrossThree(null, 1, null);
        if (CollectionUtils.isNotEmpty(oneCrossThree)) {
            oneCrossThree = appendFilter(oneCrossThree);
            if (oneCrossThree.size() > 0) {
                sb.append("★★一阳穿三线★★\r\n");
                oneCrossThree.forEach(item -> sb.append(item).append("\r\n"));
            }
            sb.append("\r\n");
        }
        return sb;
    }
}
