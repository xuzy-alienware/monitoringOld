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
public class DawnService extends AnalyzeRemindService {
    @Autowired
    private StockInfoService stockInfoService;

    @Autowired
    private RemindService remindService;

    @Autowired
    private StockTechnicalMapper stockTechnicalMapper;

    /**
     * 分析曙光初现
     *
     * @param code code
     * @param day  day
     */
    public List<StockChoose> analyzeDawn(String code, int day, boolean isValidLowBoll) {
        List<StockChoose> result = new ArrayList<>();
        List<StockInfo> all = stockInfoService.getStockInfos(code);
        int offset = 3;
        List<StockKlineRemind> reminds = remindService.getRemindFromRedis();
        all.forEach(stockInfo -> {
            List<StockKlineRemind> lines = getReminds(reminds, stockInfo.getCode(), day, offset);
            if (lines.size() >= offset + 1) {
                int limit_days = Math.min(lines.size(), day + offset);
                for (int i = 0; i < limit_days - offset; i++) {
                    // 第一根大阴线或中阴线
                    // 第二根大阳线或中阳线
                    // 第二根开盘价低于第一根收盘价，第二根收盘价低于第一根开盘价
                    // 第二根阳线的收盘价在第一根阴线附近
                    if ((lines.get(i + 1).getYinBig() || lines.get(i + 1).getYinMiddle())
                            && (lines.get(i).getYangBig() || lines.get(i).getYangMiddle())
                            && lines.get(i).getPriceOpen().compareTo(lines.get(i + 1).getPriceClose()) < 0
                            && lines.get(i).getPriceClose().compareTo(lines.get(i + 1).getPriceOpen()) < 0
                            // 第二根开盘价在第一根三分之一以下，收盘价在第一根三分之一以上
                            && lines.get(i + 1).getPriceClose().subtract(lines.get(i).getPriceOpen()).divide(lines.get(i + 1).getPriceOpen().subtract(lines.get(i + 1).getPriceClose()), 2, RoundingMode.FLOOR).doubleValue() >= 0.2
                            && lines.get(i).getPriceClose().subtract(lines.get(i + 1).getPriceClose()).divide(lines.get(i + 1).getPriceOpen().subtract(lines.get(i + 1).getPriceClose()), 2, RoundingMode.FLOOR).doubleValue() >= 0.5
                        // 新增持续下跌校验
//                            && lines.get(i+1).getPriceMin().compareTo(lines.get(i+2).getPriceMin()) <= 0
//                            && lines.get(i+2).getPriceMin().compareTo(lines.get(i+3).getPriceMin()) <= 0
                    ) {
                        StockChoose temp = null;
                        if (isValidLowBoll) {
                            // 三根阴线至少有一个的最低点在boll线下轨下方
                            StockTechnical tech0 = stockTechnicalMapper.queryByCodeAndDay(stockInfo.getCode(),
                                    lines.get(i).getTradeDay());
                            StockTechnical tech1 = stockTechnicalMapper.queryByCodeAndDay(stockInfo.getCode(),
                                    lines.get(i + 1).getTradeDay());
                            if (tech0 != null && tech1 != null &&
                                    tech0.getLowBoll() != null && tech1.getLowBoll() != null &&
                                    (lines.get(i).getPriceMin().compareTo(tech0.getLowBoll()) < 0
                                            || lines.get(i + 1).getPriceMin().compareTo(tech1.getLowBoll()) < 0)
                                    // 排除上轨、下轨都向下的垃圾
                                    // && (tech0.getUpBoll().compareTo(tech1.getUpBoll()) > 0 || tech0.getLowBoll()
                                    // .compareTo(tech1.getLowBoll()) > 0)
                                    // 区间不能太小
                                    && tech0.getAverage20().subtract(tech0.getLowBoll())
                                    .compareTo(lines.get(0).getPriceClose().multiply(BigDecimal.valueOf(0.02))) > 0
                            ) {
                                temp = new StockChoose(lines.get(i).getCode(), stockInfo.getName(),
                                        lines.get(i).getTradeDay(),
                                        lines.get(i).getPriceClose(),
                                        lines.get(i).getIncreasePercent(),
                                        // (当前价-开盘价)*100/(当前价-涨跌)
                                        lines.get(i).getPriceClose().subtract(lines.get(i).getPriceOpen()).multiply(BigDecimal.valueOf(100)).
                                                divide(lines.get(i).getPriceClose().subtract(lines.get(i).getIncreaseAmount()), 2, RoundingMode.HALF_UP),
                                        lines.get(i).getIncreaseSpeed(), "曙光初现");
                            }
                        } else {
                            temp = new StockChoose(lines.get(i).getCode(), stockInfo.getName(),
                                    lines.get(i).getTradeDay(),
                                    lines.get(i).getPriceClose(),
                                    lines.get(i).getIncreasePercent(),
                                    // (当前价-开盘价)*100/(当前价-涨跌)
                                    lines.get(i).getPriceClose().subtract(lines.get(i).getPriceOpen()).multiply(BigDecimal.valueOf(100)).
                                            divide(lines.get(i).getPriceClose().subtract(lines.get(i).getIncreaseAmount()), 2, RoundingMode.HALF_UP),
                                    lines.get(i).getIncreaseSpeed(), "曙光初现");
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

    public StringBuffer appendDawn(StringBuffer sb) {
        List<StockChoose> dawn = analyzeDawn(null, 1, false);
        if (CollectionUtils.isNotEmpty(dawn)) {
            dawn = appendFilter(dawn);
            if (dawn.size() > 0) {
                sb.append("★★曙光初现★★\r\n");
                dawn.forEach(item -> sb.append(item).append("\r\n"));
            }
            sb.append("\r\n");
        }
        return sb;
    }
}
