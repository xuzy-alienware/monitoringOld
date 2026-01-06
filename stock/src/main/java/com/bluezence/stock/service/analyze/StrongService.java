package com.bluezence.stock.service.analyze;

import com.bluezence.stock.entity.*;
import com.bluezence.stock.mapper.StockTechnicalMapper;
import com.bluezence.stock.mapper.StockWinnerListMapper;
import com.bluezence.stock.service.AnalyzeRemindService;
import com.bluezence.stock.service.RemindService;
import com.bluezence.stock.service.StockInfoService;
import com.bluezence.stock.service.StockOpenService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class StrongService extends AnalyzeRemindService {
    @Autowired
    private StockInfoService stockInfoService;

    @Autowired
    private RemindService remindService;

    @Autowired
    private StockTechnicalMapper stockTechnicalMapper;

    @Autowired
    private StockOpenService stockOpenService;

    @Autowired
    private StockWinnerListMapper stockWinnerListMapper;

    /**
     * 转强势
     * 至少5根K线
     *
     * @param code code
     * @param day  day
     * @return List<AnalyzeResult>
     */
    public List<StockChoose> analyzeStrong(String code, int day, Integer tradeDay) {
        List<StockChoose> result = new ArrayList<>();
        List<StockInfo> all = stockInfoService.getStockInfos(code);
        int offset = 4;
        List<StockKlineRemind> reminds = remindService.getRemindFromRedis();
        all.forEach(stockInfo -> {
            List<StockKlineRemind> lines = getReminds(reminds, stockInfo.getCode(), day, offset);
            if (lines.size() >= offset + 1) {
                int limit_days = Math.min(lines.size(), day + offset);
                for (int i = 0; i < limit_days - offset; i++) {
                    // 四根K线
                    // 第四根的K线收盘价比第三根收盘价高
                    // 第三根的K线最低价比第二根最低价高
                    // 第二根的K线收盘价比第一根收盘价高
                    // 必须都是阳线
//                    StockKlineRemind line5 = lines.get(i + 5);
//                    StockKlineRemind line4 = lines.get(i + 4);
                    StockKlineRemind line3 = lines.get(i + 3);
                    StockKlineRemind line2 = lines.get(i + 2);
                    StockKlineRemind line1 = lines.get(i + 1);
                    StockKlineRemind line0 = lines.get(i);
                    if (tradeDay != null && !tradeDay.equals(line0.getTradeDay())) {
                        continue;
                    }
                    // 每天收盘价比前一天高
                    if (
                        // 最近3根K线必须是阳线，最近三根K线的收盘价、开盘价中取最大值，一个比一个大
                            line0.getPriceClose().compareTo(line0.getPriceOpen()) > 0
                                    && line1.getPriceClose().compareTo(line1.getPriceOpen()) > 0
                                    && line2.getPriceClose().compareTo(line2.getPriceOpen()) > 0
//                                    && (line0.getYangBig() || line0.getYangMiddle())
                                    // 上影线、下影线不能超过实体的1/3
                                    && line0.getPriceMax().subtract(line0.getPriceClose()).compareTo(line0.getPriceClose().subtract(line0.getPriceOpen()).multiply(BigDecimal.valueOf(0.04))) < 0
                                    && line0.getPriceOpen().subtract(line0.getPriceMin()).compareTo(line0.getPriceClose().subtract(line0.getPriceOpen()).multiply(BigDecimal.valueOf(0.04))) < 0
                                    // 换手率不能超多20
                                    && line0.getTurnoverRate().doubleValue() < 25.0
//                            && Math.max(line0.getPriceClose().doubleValue(), line0.getPriceOpen().doubleValue()) > Math.max(line1.getPriceClose().doubleValue(), line1.getPriceOpen().doubleValue())
//                            && Math.max(line1.getPriceClose().doubleValue(), line1.getPriceOpen().doubleValue()) > Math.max(line2.getPriceClose().doubleValue(), line2.getPriceOpen().doubleValue())
//                            && line1.getPriceClose().compareTo(line1.getPriceOpen()) > 0
//                            && line2.getPriceClose().compareTo(line2.getPriceOpen()) > 0
//                            && line0.getPriceClose().compareTo(line1.getPriceClose()) > 0
//                            && line1.getPriceClose().compareTo(line2.getPriceClose()) > 0

//                            && line0.getPriceClose().subtract(line0.getPriceOpen()).compareTo(line1.getPriceClose().subtract(line1.getPriceOpen())) > 0
//                            && line1.getPriceClose().subtract(line1.getPriceOpen()).compareTo(line2.getPriceClose().subtract(line2.getPriceOpen())) > 0
                        // 每天都是阳线 除去每天连扳
//                            && line0.getPriceClose().compareTo(line0.getPriceOpen()) > 0
//                            && line1.getPriceClose().compareTo(line1.getPriceOpen()) > 0
//                            && line2.getPriceClose().compareTo(line2.getPriceOpen()) > 0
//                            && line3.getPriceClose().compareTo(line3.getPriceOpen()) > 0
//                    if (Math.min(line3.getPriceOpen().doubleValue(), line3.getPriceClose().doubleValue()) > Math.min(line2.getPriceOpen().doubleValue(), line2.getPriceClose().doubleValue())
//                            && Math.min(line2.getPriceOpen().doubleValue(), line2.getPriceClose().doubleValue()) > Math.min(line1.getPriceOpen().doubleValue(), line1.getPriceClose().doubleValue())
//                            && Math.min(line1.getPriceOpen().doubleValue(), line1.getPriceClose().doubleValue()) > Math.min(line0.getPriceOpen().doubleValue(), line0.getPriceClose().doubleValue())
//                            && line0.getPriceClose().compareTo(line0.getPriceOpen()) > 0
                    ) {
                        // 比较boll线趋势
                        // 分别获取4天的boll线
//                        StockTechnical tech5 = stockTechnicalMapper.queryByCodeAndDay(line5.getCode(),
//                                line5.getTradeDay());
//                        StockTechnical tech4 = stockTechnicalMapper.queryByCodeAndDay(line4.getCode(),
//                                line4.getTradeDay());
                        StockTechnical tech3 = stockTechnicalMapper.queryByCodeAndDay(line3.getCode(),
                                line3.getTradeDay());
                        StockTechnical tech2 = stockTechnicalMapper.queryByCodeAndDay(line2.getCode(),
                                line2.getTradeDay());
                        StockTechnical tech1 = stockTechnicalMapper.queryByCodeAndDay(line1.getCode(),
                                line1.getTradeDay());
                        StockTechnical tech0 = stockTechnicalMapper.queryByCodeAndDay(line0.getCode(),
                                line0.getTradeDay());
                        // boll线上下轨有值
                        if (//tech5 != null && tech4 != null &&
                                tech3 != null &&
                                        tech2 != null && tech1 != null && tech0 != null
//                                && tech5.getUpBoll() != null && tech5.getAverage20() != null && tech5.getLowBoll() != null
//                                && tech4.getUpBoll() != null && tech4.getAverage20() != null && tech4.getLowBoll() != null
                                        && tech3.getUpBoll() != null && tech3.getAverage20() != null && tech3.getLowBoll() != null
                                        && tech2.getUpBoll() != null && tech2.getAverage20() != null && tech2.getLowBoll() != null
                                        && tech1.getUpBoll() != null && tech1.getAverage20() != null && tech1.getLowBoll() != null
                                        && tech0.getUpBoll() != null && tech0.getAverage20() != null && tech0.getLowBoll() != null
                                        // 上轨
                                        && tech0.getUpBoll().compareTo(tech1.getUpBoll()) > 0
                                        && tech1.getUpBoll().compareTo(tech2.getUpBoll()) > 0
                                        && tech2.getUpBoll().compareTo(tech3.getUpBoll()) < 0
//                                && tech3.getUpBoll().compareTo(tech4.getUpBoll()) <= 0
                                        // 中轨
                                        && tech0.getAverage20().compareTo(tech1.getAverage20()) > 0
//                                && tech1.getAverage20().compareTo(tech2.getAverage20()) > 0
//                                && tech2.getAverage20().compareTo(tech3.getAverage20()) > 0
//                                && tech3.getAverage20().compareTo(tech4.getAverage20()) > 0
                                        // 下轨
                                        && tech0.getLowBoll().compareTo(tech1.getLowBoll()) < 0
//                                && tech1.getLowBoll().compareTo(tech2.getLowBoll()) < 0
//                                && tech2.getLowBoll().compareTo(tech3.getLowBoll()) < 0
                                        // 当天收盘价没有超过上轨
//                                && line0.getPriceMax().compareTo(tech0.getUpBoll()) < 0
                                        // 太窄的忽略
                                        && tech0.getUpBoll().subtract(tech0.getAverage20()).compareTo(line0.getPriceClose().multiply(BigDecimal.valueOf(0.05))) > 0
                                        // 收盘价大于20日均线，但不能超过上轨
//                                && line0.getPriceClose().compareTo(tech0.getUpBoll()) < 0
                                        && line0.getPriceClose().compareTo(tech0.getAverage20()) > 0
                            // 最高价不能超过上轨5%
//                                && line0.getPriceMax().subtract(tech0.getUpBoll()).compareTo(line0.getPriceClose().multiply(BigDecimal.valueOf(0.01))) > 0
//                                && line0.getPriceMax().subtract(tech0.getUpBoll()).compareTo(line0.getPriceClose().multiply(BigDecimal.valueOf(0.05))) < 0

                            //前几天最低价都在20日均线下
//                                && (line1.getPriceMin().compareTo(tech1.getAverage20()) < 0 && line2.getPriceMin().compareTo(tech2.getAverage20()) < 0
//                                && line3.getPriceMin().compareTo(tech3.getAverage20()) < 0
//                                && line4.getPriceMin().compareTo(tech4.getAverage20()) < 0
//                                && line5.getPriceMin().compareTo(tech5.getAverage20()) < 0
//                                )
                            // 上轨越来越陡
//                                && tech0.getUpBoll().subtract(tech1.getUpBoll()).compareTo(tech1.getUpBoll().subtract(tech2.getUpBoll())) > 0
//                                && tech0.getAverage20().subtract(tech1.getAverage20()).compareTo(tech1.getAverage20().subtract(tech2.getAverage20())) > 0

                        ) {
                            // 排除4个交易日内有龙虎榜的票
                            List<Integer> openDays =
                                    stockOpenService.getOpenDays()
                                            .stream()
                                            .filter(openDay -> openDay.compareTo(line0.getTradeDay()) <= 0)
                                            .sorted(Comparator.reverseOrder()).limit(5)
                                            .collect(Collectors.toList());
                            Integer max = openDays.get(0);
                            Integer min = openDays.get(openDays.size() - 1);
                            List<StockWinnerList> list = stockWinnerListMapper.queryByCodeAndDays(line0.getCode(), min,
                                    max);
//                            if (list.size() > 0) {
//                                continue;
//                            }
                            if (list != null && list.stream().anyMatch(item -> item.getOperatedeptName().startsWith(
                                    "东方财富"))) {
                                continue;
                            }

                            StockChoose temp = null;
                            temp = new StockChoose(lines.get(i).getCode(), stockInfo.getName(),
                                    lines.get(i).getTradeDay(),
                                    lines.get(i).getPriceClose(),
                                    lines.get(i).getIncreasePercent(),
                                    // (当前价-开盘价)*100/(当前价-涨跌)
                                    lines.get(i).getPriceClose().subtract(lines.get(i).getPriceOpen()).multiply(BigDecimal.valueOf(100)).
                                            divide(lines.get(i).getPriceClose().subtract(lines.get(i).getIncreaseAmount()), 2, RoundingMode.HALF_UP),
                                    lines.get(i).getIncreaseSpeed(), "强势上涨的票");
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
}
