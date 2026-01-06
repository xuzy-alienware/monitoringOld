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
public class ThreeRedSoldiersService extends AnalyzeRemindService {
    @Autowired
    private StockInfoService stockInfoService;

    @Autowired
    private RemindService remindService;

    /**
     * 红三兵
     *
     * @param code code
     * @param day  day
     */
    public List<StockChoose> analyzeThreeRedSoldiers(String code, int day) {
        List<StockChoose> result = new ArrayList<>();
        List<StockInfo> all = stockInfoService.getStockInfos(code);
        int offset = 2;
        List<StockKlineRemind> reminds = remindService.getRemindFromRedis();
        all.forEach(stockInfo -> {
            List<StockKlineRemind> lines = getReminds(reminds, stockInfo.getCode(), day, offset);
            if (lines.size() >= offset + 1) {
                int limit_days = Math.min(lines.size(), day + offset);
                // 三根阳线
                for (int i = 0; i < limit_days - offset; i++) {
                    if (lines.get(i).getPriceClose().compareTo(lines.get(i).getPriceOpen()) > 0
                            && lines.get(i + 1).getPriceClose().compareTo(lines.get(i + 1).getPriceOpen()) > 0
                            && lines.get(i + 2).getPriceClose().compareTo(lines.get(i + 2).getPriceOpen()) > 0
                            && lines.get(i + 1).getPriceClose().compareTo(lines.get(i + 2).getPriceClose()) > 0
                            && lines.get(i + 1).getPriceOpen().compareTo(lines.get(i + 2).getPriceClose()) < 0
                            && lines.get(i + 1).getPriceOpen().compareTo(lines.get(i + 2).getPriceOpen()) > 0
                            && lines.get(i).getPriceClose().compareTo(lines.get(i + 1).getPriceClose()) > 0
                            && lines.get(i).getPriceOpen().compareTo(lines.get(i + 1).getPriceClose()) < 0
                            && lines.get(i).getPriceOpen().compareTo(lines.get(i + 1).getPriceOpen()) > 0
                            // 没跟阳线没有上影线或上影线很小
                            && lines.get(i).getPriceMax().subtract(lines.get(i).getPriceClose()).divide(lines.get(i).getPriceClose().subtract(lines.get(i).getPriceOpen()), 2, RoundingMode.FLOOR).doubleValue() <= 0.25
                            && lines.get(i + 1).getPriceMax().subtract(lines.get(i + 1).getPriceClose()).divide(lines.get(i + 1).getPriceClose().subtract(lines.get(i + 1).getPriceOpen()), 2, RoundingMode.FLOOR).doubleValue() <= 0.25
                            && lines.get(i + 2).getPriceMax().subtract(lines.get(i + 2).getPriceClose()).divide(lines.get(i + 2).getPriceClose().subtract(lines.get(i + 2).getPriceOpen()), 2, RoundingMode.FLOOR).doubleValue() <= 0.25
                    ) {
                        StockChoose temp = null;
                        temp = new StockChoose(lines.get(i).getCode(), stockInfo.getName(),
                                lines.get(i).getTradeDay(),
                                lines.get(i).getPriceClose(),
                                lines.get(i).getIncreasePercent(),
                                // (当前价-开盘价)*100/(当前价-涨跌)
                                lines.get(i).getPriceClose().subtract(lines.get(i).getPriceOpen()).multiply(BigDecimal.valueOf(100)).
                                        divide(lines.get(i).getPriceClose().subtract(lines.get(i).getIncreaseAmount()), 2, RoundingMode.HALF_UP),
                                lines.get(i).getIncreaseSpeed());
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
