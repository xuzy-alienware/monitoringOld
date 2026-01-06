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
public class GoodFriendsService extends AnalyzeRemindService {
    @Autowired
    private StockInfoService stockInfoService;

    @Autowired
    private RemindService remindService;

    /**
     * 分析好友反攻
     *
     * @param code code
     * @param day  day
     */
    public List<StockChoose> analyzeGoodFriends(String code, int day) {
        List<StockChoose> result = new ArrayList<>();
        List<StockInfo> all = stockInfoService.getStockInfos(code);
        int offset = 3;
        List<StockKlineRemind> reminds = remindService.getRemindFromRedis();
        all.forEach(stockInfo -> {
            List<StockKlineRemind> lines = getReminds(reminds, stockInfo.getCode(), day, offset);
            if (lines.size() >= offset + 1) {
                int limit_days = Math.min(lines.size(), day + offset);
                for (int i = 0; i < limit_days - offset; i++) {
                    // 第一根大阴线
                    // 第二根中阳线或大阳线
                    // 第二根阳线的收盘价在第一根阴线附近
                    if ((lines.get(i + 1).getYinBig() || lines.get(i + 1).getYinMiddle())
                            && (lines.get(i).getYangBig() || lines.get(i).getYangMiddle())
                            && lines.get(i).getPriceClose().subtract(lines.get(i + 1).getPriceClose()).abs().divide(lines.get(i + 1).getPriceOpen().subtract(lines.get(i + 1).getPriceClose()), 3, RoundingMode.FLOOR).doubleValue() < 0.2
                        // 新增持续下跌校验
//                        && lines.get(i+1).getPriceMin().compareTo(lines.get(i+2).getPriceMin()) <= 0
//                        && lines.get(i+2).getPriceMin().compareTo(lines.get(i+3).getPriceMin()) <= 0
                    ) {
                        StockChoose temp = null;
                        temp = new StockChoose(lines.get(i).getCode(), stockInfo.getName(),
                                lines.get(i).getTradeDay(),
                                lines.get(i).getPriceClose(),
                                lines.get(i).getIncreasePercent(),
                                // (当前价-开盘价)*100/(当前价-涨跌)
                                lines.get(i).getPriceClose().subtract(lines.get(i).getPriceOpen()).multiply(BigDecimal.valueOf(100)).
                                        divide(lines.get(i).getPriceClose().subtract(lines.get(i).getIncreaseAmount()), 2, RoundingMode.HALF_UP),
                                lines.get(i).getIncreaseSpeed(), "好友反攻");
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

    public StringBuffer appendGoodFriends(StringBuffer sb) {
        List<StockChoose> goodFriends = analyzeGoodFriends(null, 1);
        if (CollectionUtils.isNotEmpty(goodFriends)) {
            goodFriends = appendFilter(goodFriends);
            if (goodFriends.size() > 0) {
                sb.append("★★好友反攻★★\r\n");
                goodFriends.forEach(item -> sb.append(item).append("\r\n"));
            }
            sb.append("\r\n");
        }
        return sb;
    }
}
