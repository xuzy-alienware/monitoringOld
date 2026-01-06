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
public class MorningStarService extends AnalyzeRemindService {
    @Autowired
    private StockInfoService stockInfoService;

    @Autowired
    private RemindService remindService;

    @Autowired
    private StockTechnicalMapper stockTechnicalMapper;

    /**
     * 分析早晨之星
     *
     * @param code code
     * @param day  day
     */
    public List<StockChoose> analyzeMorningStar(String code, int day, boolean isValidLowBoll) {
        List<StockChoose> result = new ArrayList<>();
        List<StockInfo> all = stockInfoService.getStockInfos(code);
        int offset = 4;
        List<StockKlineRemind> reminds = remindService.getRemindFromRedis();
        all.forEach(stockInfo -> {
            List<StockKlineRemind> lines = getReminds(reminds, stockInfo.getCode(), day, offset);
            if (lines.size() >= offset + 1) {
                int limit_days = Math.min(lines.size(), day + offset);
                for (int i = 0; i < limit_days - offset; i++) {
                    // 第一根中阴线或大阴线
                    if ((lines.get(i + 2).getYinMiddle() || lines.get(i + 2).getYinBig())
                            // 第二根小阴线或小阳线
                            && (lines.get(i + 1).getYinSmall() || lines.get(i + 1).getYangSmall())
                            // 第三根阳线
                            // 第三根收盘价高于第一根的中线
                            // 第三根阳线比第一根的一半长
                            && lines.get(i).getPriceClose().compareTo(lines.get(i).getPriceOpen()) > 0
                            && lines.get(i).getPriceClose().compareTo(lines.get(i + 2).getPriceClose().add(lines.get(i + 2).getPriceOpen()).divide(BigDecimal.valueOf(2))) > 0
                            && lines.get(i).getPriceClose().subtract(lines.get(i).getPriceOpen()).divide(lines.get(i).getPriceClose().subtract(lines.get(i).getIncreaseAmount()), 4, RoundingMode.HALF_UP)
                            .compareTo(lines.get(i + 2).getPriceOpen().subtract(lines.get(i + 2).getPriceClose()).divide(lines.get(i + 2).getPriceClose().subtract(lines.get(i + 2).getIncreaseAmount()), 4, RoundingMode.HALF_UP).multiply(BigDecimal.valueOf(0.6))) >= 0
                        // 新增持续下跌校验
//                            && lines.get(i+1).getPriceMin().compareTo(lines.get(i+2).getPriceMin()) <= 0
//                            && lines.get(i+2).getPriceMin().compareTo(lines.get(i+3).getPriceMin()) <= 0
//                            && lines.get(i+3).getPriceMin().compareTo(lines.get(i+4).getPriceMin()) <= 0
                    ) {
                        StockChoose temp = null;
                        // 需要校验低于boll线
                        if (isValidLowBoll) {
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
                                    // 最高价不能突破上轨
                                    && tech0.getUpBoll().compareTo(lines.get(i).getPriceMax()) > 0
                            ) {
                                temp = new StockChoose(lines.get(i).getCode(), stockInfo.getName(),
                                        lines.get(i).getTradeDay(),
                                        lines.get(i).getPriceClose(),
                                        lines.get(i).getIncreasePercent(),
                                        // (当前价-开盘价)*100/(当前价-涨跌)
                                        lines.get(i).getPriceClose().subtract(lines.get(i).getPriceOpen()).multiply(BigDecimal.valueOf(100)).
                                                divide(lines.get(i).getPriceClose().subtract(lines.get(i).getIncreaseAmount()), 2, RoundingMode.HALF_UP),
                                        lines.get(i).getIncreaseSpeed(), "早晨之星");
                            }
                        } else {
                            temp = new StockChoose(lines.get(i).getCode(), stockInfo.getName(),
                                    lines.get(i).getTradeDay(),
                                    lines.get(i).getPriceClose(),
                                    lines.get(i).getIncreasePercent(),
                                    // (当前价-开盘价)*100/(当前价-涨跌)
                                    lines.get(i).getPriceClose().subtract(lines.get(i).getPriceOpen()).multiply(BigDecimal.valueOf(100)).
                                            divide(lines.get(i).getPriceClose().subtract(lines.get(i).getIncreaseAmount()), 2, RoundingMode.HALF_UP),
                                    lines.get(i).getIncreaseSpeed(), "早晨之星");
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

    public StringBuffer appendMorningStar(StringBuffer sb) {
        List<StockChoose> morningStar = analyzeMorningStar(null, 1, false);
        if (CollectionUtils.isNotEmpty(morningStar)) {
            morningStar = appendFilter(morningStar);
            if (morningStar.size() > 0) {
                sb.append("★★早晨之星★★\r\n");
                morningStar.forEach(item -> sb.append(item).append("\r\n"));
            }
            sb.append("\r\n");
        }
        return sb;
    }
}
