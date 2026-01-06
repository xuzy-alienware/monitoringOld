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
public class LowSideYangService extends AnalyzeRemindService {
    @Autowired
    private StockInfoService stockInfoService;

    @Autowired
    private RemindService remindService;

    @Autowired
    private StockTechnicalMapper stockTechnicalMapper;

    /**
     * 分析低位并排阳线
     *
     * @param code code
     * @param day  day
     */
    public List<StockChoose> analyzeLowSideYang(String code, int day) {
        List<StockChoose> result = new ArrayList<>();
        List<StockInfo> all = stockInfoService.getStockInfos(code);
        int offset = 2;
        List<StockKlineRemind> reminds = remindService.getRemindFromRedis();
        all.forEach(stockInfo -> {
            List<StockKlineRemind> lines = getReminds(reminds, stockInfo.getCode(), day, offset);
            if (lines.size() >= offset + 1) {
                int limit_days = Math.min(lines.size(), day + offset);
                for (int i = 0; i < limit_days - offset; i++) {
                    //第三根阳线
                    if (lines.get(i).getPriceClose().compareTo(lines.get(i).getPriceOpen()) > 0
                            // 第二根阳线
                            && lines.get(i + 1).getPriceClose().compareTo(lines.get(i + 1).getPriceOpen()) > 0
                            //第三根和第二根并排
                            && ((lines.get(i).getPriceOpen().add(lines.get(i).getPriceClose()).divide(BigDecimal.valueOf(2), 2, RoundingMode.FLOOR).compareTo(lines.get(i + 1).getPriceOpen()) == 1
                            && lines.get(i).getPriceOpen().add(lines.get(i).getPriceClose()).divide(BigDecimal.valueOf(2), 2, RoundingMode.FLOOR).compareTo(lines.get(i + 1).getPriceClose()) == -1)
                            || (lines.get(i + 1).getPriceOpen().add(lines.get(i + 1).getPriceClose()).divide(BigDecimal.valueOf(2), 2, RoundingMode.FLOOR).compareTo(lines.get(i).getPriceOpen()) == 1
                            && lines.get(i + 1).getPriceOpen().add(lines.get(i + 1).getPriceClose()).divide(BigDecimal.valueOf(2), 2, RoundingMode.FLOOR).compareTo(lines.get(i).getPriceClose()) == -1))
                            // 第一根是大阴线或中阴线
                            // 第一根的最低价比第二根和第三根的最高价高（向下跳空）
                            && (lines.get(i + 2).getYinMiddle() || lines.get(i + 2).getYinBig())
                            && lines.get(i + 2).getPriceMin().compareTo(lines.get(i).getPriceMax().max(lines.get(i + 1).getPriceMax())) > 0
                    ) {
                        // 三根阴线至少有一个的最低点在boll线下轨下方
                        StockTechnical tech0 = stockTechnicalMapper.queryByCodeAndDay(stockInfo.getCode(),
                                lines.get(i).getTradeDay());
                        StockTechnical tech1 = stockTechnicalMapper.queryByCodeAndDay(stockInfo.getCode(),
                                lines.get(i + 1).getTradeDay());
                        StockTechnical tech2 = stockTechnicalMapper.queryByCodeAndDay(stockInfo.getCode(),
                                lines.get(i + 2).getTradeDay());
                        if (tech0 != null && tech1 != null && tech2 != null &&
                                tech0.getLowBoll() != null && tech1.getLowBoll() != null && tech2.getLowBoll() != null &&
                                (lines.get(i).getPriceMin().compareTo(tech0.getLowBoll()) < 0
                                        || lines.get(i + 1).getPriceMin().compareTo(tech1.getLowBoll()) < 0
                                        || lines.get(i + 2).getPriceMin().compareTo(tech2.getLowBoll()) < 0)
                                // 排除上轨、下轨都向下的垃圾
                                // && (tech0.getUpBoll().compareTo(tech1.getUpBoll()) > 0 || tech0.getLowBoll()
                                // .compareTo(tech1.getLowBoll()) > 0)
                                // 区间不能太小
                                && tech0.getAverage20().subtract(tech0.getLowBoll())
                                .compareTo(lines.get(0).getPriceClose().multiply(BigDecimal.valueOf(0.02))) > 0
                        ) {
                            StockChoose temp = null;
                            temp = new StockChoose(lines.get(i).getCode(), stockInfo.getName(),
                                    lines.get(i).getTradeDay(),
                                    lines.get(i).getPriceClose(),
                                    lines.get(i).getIncreasePercent(),
                                    // (当前价-开盘价)*100/(当前价-涨跌)
                                    lines.get(i).getPriceClose().subtract(lines.get(i).getPriceOpen()).multiply(BigDecimal.valueOf(100)).
                                            divide(lines.get(i).getPriceClose().subtract(lines.get(i).getIncreaseAmount()), 2, RoundingMode.HALF_UP),
                                    lines.get(i).getIncreaseSpeed(), "低位并排阳线");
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

    public StringBuffer appendLowSideYang(StringBuffer sb) {
        List<StockChoose> risingSun = analyzeLowSideYang(null, 1);
        if (CollectionUtils.isNotEmpty(risingSun)) {
            risingSun = appendFilter(risingSun);
            if (risingSun.size() > 0) {
                sb.append("★★低位并排阳线★★\r\n");
                risingSun.forEach(item -> sb.append(item).append("\r\n"));
            }
            sb.append("\r\n");
        }
        return sb;
    }
}
