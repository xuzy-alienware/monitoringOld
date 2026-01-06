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
public class ThreeYinOverRedService extends AnalyzeRemindService {
    @Autowired
    private StockInfoService stockInfoService;

    @Autowired
    private RemindService remindService;

    /**
     * 分析三阴不破阳
     *
     * @param code code
     * @param day  day
     * @return List<AnalyzeResult>
     */
    public List<StockChoose> analyzeThreeYinOverRed(String code, int day) {
        List<StockChoose> result = new ArrayList<>();
        List<StockInfo> all = stockInfoService.getStockInfos(code);
        int offset = 3;
        List<StockKlineRemind> reminds = remindService.getRemindFromRedis();
        all.forEach(stockInfo -> {
            List<StockKlineRemind> lines = getReminds(reminds, stockInfo.getCode(), day, offset);
            if (lines.size() >= offset + 1) {
                int limit_days = Math.min(lines.size(), day + offset);
                for (int i = 0; i < limit_days - offset; i++) {
                    // 第一根为大中阳线
                    // 第二三四根都为阴线且一天比一天低
                    // 成交量一天比一天低
                    if ((lines.get(i + 3).getYangBig() || lines.get(i + 3).getYangMiddle())
                            && lines.get(i + 2).getPriceClose().compareTo(lines.get(i + 2).getPriceOpen()) < 0
                            && lines.get(i + 1).getPriceClose().compareTo(lines.get(i + 1).getPriceOpen()) < 0
                            && lines.get(i).getPriceClose().compareTo(lines.get(i).getPriceOpen()) < 0
                            && lines.get(i + 1).getPriceClose().compareTo(lines.get(i + 2).getPriceClose()) < 0
                            && lines.get(i).getPriceClose().compareTo(lines.get(i + 1).getPriceClose()) < 0
                            && lines.get(i).getPriceClose().compareTo(lines.get(i + 3).getPriceOpen()) > 0
                            // 成交量比较
                            && lines.get(i + 3).getTradeVolume().compareTo(lines.get(i + 2).getTradeVolume()) > 0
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
                                lines.get(i).getIncreaseSpeed(), "三阴不破阳");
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

    public StringBuffer appendThreeYinOverRed(StringBuffer sb) {
        List<StockChoose> threeYinOverRed = analyzeThreeYinOverRed(null, 1);
        if (CollectionUtils.isNotEmpty(threeYinOverRed)) {
            threeYinOverRed = appendFilter(threeYinOverRed);
            if (threeYinOverRed.size() > 0) {
                sb.append("★★三阴不破阳★★\r\n");
                threeYinOverRed.forEach(item -> sb.append(item).append("\r\n"));
            }
            sb.append("\r\n");
        }
        return sb;
    }
}
