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
public class PersistentService extends AnalyzeRemindService {
    @Autowired
    private StockInfoService stockInfoService;

    @Autowired
    private RemindService remindService;

    @Autowired
    private StockTechnicalMapper stockTechnicalMapper;

    /**
     * 自定义测试
     *
     * @param code code
     * @param day  day
     * @return List<AnalyzeResult>
     */
    public List<StockChoose> analyzePersistent(String code, int day) {
        List<StockChoose> result = new ArrayList<>();
        List<StockInfo> all = stockInfoService.getStockInfos(code);
        int offset = 2;
        List<StockKlineRemind> reminds = remindService.getRemindFromRedis();
        all.forEach(stockInfo -> {
            List<StockKlineRemind> lines = getReminds(reminds, stockInfo.getCode(), day, offset);
            if (lines.size() >= offset + 1) {
                int limit_days = Math.min(lines.size(), day + offset);
                for (int i = 0; i < limit_days - offset; i++) {
                    // 三根阳线
                    // 每一根都比前一根收盘价更高
                    if (lines.get(i + 2).getPriceClose().compareTo(lines.get(i + 2).getPriceOpen()) > 0
                            && lines.get(i + 1).getPriceClose().compareTo(lines.get(i + 1).getPriceOpen()) > 0
                            && lines.get(i).getPriceClose().compareTo(lines.get(i).getPriceOpen()) > 0
                            && lines.get(i + 1).getPriceClose().compareTo(lines.get(i + 2).getPriceClose()) > 0
                            && lines.get(i).getPriceClose().compareTo(lines.get(i + 1).getPriceClose()) > 0
                            && lines.get(i + 1).getPriceClose().subtract(lines.get(i + 1).getPriceOpen()).compareTo(lines.get(i + 2).getPriceClose().subtract(lines.get(i + 2).getPriceOpen())) > 0
                            && lines.get(i).getPriceClose().subtract(lines.get(i).getPriceOpen()).compareTo(lines.get(i + 1).getPriceClose().subtract(lines.get(i + 1).getPriceOpen())) > 0
                    ) {
                        StockTechnical tech0 = stockTechnicalMapper.queryByCodeAndDay(stockInfo.getCode(),
                                lines.get(i).getTradeDay());
                        StockTechnical tech1 = stockTechnicalMapper.queryByCodeAndDay(stockInfo.getCode(),
                                lines.get(i + 1).getTradeDay());
                        StockTechnical tech2 = stockTechnicalMapper.queryByCodeAndDay(stockInfo.getCode(),
                                lines.get(i + 2).getTradeDay());

                        // 硬性条件 收盘价不能高于上轨，但是要高于中轨
                        // 上轨向上 且 中轨向上 且 macd底部反转
                        // dea向上
//                        if (tech0 != null && tech1 != null && tech2 != null
//                            && tech0.getMacd() != null && tech1.getMacd() != null&& tech2.getMacd() != null
//                            && tech0.getDea() != null && tech1.getDea() != null&& tech2.getDea() != null
//                            && tech0.getAverage20() != null && tech1.getAverage20() != null&& tech2.getAverage20() != null
//                            && lines.get(i).getPriceClose().compareTo(tech0.getUpBoll()) < 0
//                            && lines.get(i).getPriceClose().compareTo(tech0.getAverage20()) > 0
//                                && (tech0.getUpBoll().compareTo(tech1.getUpBoll()) > 0
//                                && tech0.getAverage20().compareTo(tech1.getAverage20()) > 0)
//                                && (tech0.getMacd().compareTo(tech1.getMacd()) > 0 && tech1.getMacd().compareTo(tech2.getMacd()) > 0)
//                                && tech0.getDea().compareTo(tech1.getDea()) > 0
////                                && (tech0.getUpBoll().subtract(tech1.getUpBoll()).compareTo(tech1.getUpBoll().subtract(tech2.getUpBoll())) > 0)
////                                && tech0.getUpBoll().subtract(lines.get(i).getPriceClose()).multiply(BigDecimal.valueOf(100))
////                                .divide(lines.get(i).getPriceClose(), 3, RoundingMode.FLOOR).doubleValue() > 3
//                        ) {
                        StockChoose temp = null;
                        temp = new StockChoose(lines.get(i).getCode(), stockInfo.getName(),
                                lines.get(i).getTradeDay(),
                                lines.get(i).getPriceClose(),
                                lines.get(i).getIncreasePercent(),
                                // (当前价-开盘价)*100/(当前价-涨跌)
                                lines.get(i).getPriceClose().subtract(lines.get(i).getPriceOpen()).multiply(BigDecimal.valueOf(100)).
                                        divide(lines.get(i).getPriceClose().subtract(lines.get(i).getIncreaseAmount()), 2, RoundingMode.HALF_UP),
                                lines.get(i).getIncreaseSpeed(), "持续上涨");
//                        }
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

    /**
     * 持续上涨股
     *
     * @param sb sb
     * @return StringBuffer
     */
    public StringBuffer appendPersistent(StringBuffer sb) {
        List<StockChoose> persistent = analyzePersistent(null, 1);
        if (CollectionUtils.isNotEmpty(persistent)) {
            persistent = appendFilter(persistent);
            if (persistent.size() > 0) {
//                sb.append("★★持续上涨★★\r\n");
                persistent.forEach(item -> sb.append(item.getCode()).append(" ").append(item.getName()).append(" ").append(item.getPriceClose()).append("\r"
                        + "\n"));
            }
            sb.append("\r\n");
        }
        return sb;
    }
}
