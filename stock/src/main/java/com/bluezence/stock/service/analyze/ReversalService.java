package com.bluezence.stock.service.analyze;

import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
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
public class ReversalService extends AnalyzeRemindService {
    @Autowired
    private StockInfoService stockInfoService;

    @Autowired
    private RemindService remindService;

    @Autowired
    private StockOpenService stockOpenService;

    @Autowired
    private StockTechnicalMapper stockTechnicalMapper;

    @Autowired
    private StockWinnerListMapper stockWinnerListMapper;

    /**
     * 趋势股反转
     *
     * @param code code
     * @param day  day
     * @return List<AnalyzeResult>
     */
    public List<StockChoose> analyzeReversal(String code, int day, Integer tradeDay, boolean isU) {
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
                    // 第一根的K线最低价比第二根最低价高
                    // 第二根的K线最低价比第三根最低价高
                    // 第四根的K线收盘价比第三根收盘价高
                    // 第四根是阳线
                    StockKlineRemind line3 = lines.get(i + 3);
                    StockKlineRemind line2 = lines.get(i + 2);
                    StockKlineRemind line1 = lines.get(i + 1);
                    StockKlineRemind line0 = lines.get(i);
                    if (tradeDay != null && !tradeDay.equals(line0.getTradeDay())) {
                        continue;
                    }
                    if (line3.getPriceMin().compareTo(line2.getPriceMin()) > 0
                            && line2.getPriceMin().compareTo(line1.getPriceMin()) > 0
                            && line0.getPriceClose().compareTo(line1.getPriceClose()) > 0
                            && line0.getPriceClose().compareTo(line0.getPriceOpen()) > 0
//                    if (Math.min(line3.getPriceOpen().doubleValue(), line3.getPriceClose().doubleValue()) > Math.min(line2.getPriceOpen().doubleValue(), line2.getPriceClose().doubleValue())
//                            && Math.min(line2.getPriceOpen().doubleValue(), line2.getPriceClose().doubleValue()) > Math.min(line1.getPriceOpen().doubleValue(), line1.getPriceClose().doubleValue())
//                            && Math.min(line1.getPriceOpen().doubleValue(), line1.getPriceClose().doubleValue()) > Math.min(line0.getPriceOpen().doubleValue(), line0.getPriceClose().doubleValue())
//                            && line0.getPriceClose().compareTo(line0.getPriceOpen()) > 0
                    ) {
                        // 比较boll线趋势
                        // 分别获取4天的boll线
                        StockTechnical tech3 = stockTechnicalMapper.queryByCodeAndDay(line3.getCode(),
                                line3.getTradeDay());
                        StockTechnical tech2 = stockTechnicalMapper.queryByCodeAndDay(line2.getCode(),
                                line2.getTradeDay());
                        StockTechnical tech1 = stockTechnicalMapper.queryByCodeAndDay(line1.getCode(),
                                line1.getTradeDay());
                        StockTechnical tech0 = stockTechnicalMapper.queryByCodeAndDay(line0.getCode(),
                                line0.getTradeDay());
                        // boll线上下轨有值
                        if (tech3 != null && tech2 != null && tech1 != null && tech0 != null &&
                                tech3.getUpBoll() != null && tech3.getAverage20() != null && tech3.getLowBoll() != null
                                && tech2.getUpBoll() != null && tech2.getAverage20() != null && tech2.getLowBoll() != null
                                && tech1.getUpBoll() != null && tech1.getAverage20() != null && tech1.getLowBoll() != null
                                && tech0.getUpBoll() != null && tech0.getAverage20() != null && tech0.getLowBoll() != null
                                // 上轨
                                && tech2.getUpBoll().compareTo(tech3.getUpBoll()) > 0
                                && tech1.getUpBoll().compareTo(tech2.getUpBoll()) > 0
                                && tech0.getUpBoll().compareTo(tech1.getUpBoll()) > 0
                                // 中轨
                                && tech2.getAverage20().compareTo(tech3.getAverage20()) > 0
                                && tech1.getAverage20().compareTo(tech2.getAverage20()) > 0
                                && tech0.getAverage20().compareTo(tech1.getAverage20()) > 0
                                // 下跪
                                && tech2.getLowBoll().compareTo(tech3.getLowBoll()) > 0
                                && tech1.getLowBoll().compareTo(tech2.getLowBoll()) > 0
                                && tech0.getLowBoll().compareTo(tech1.getLowBoll()) > 0
                                // 阳线太短的废弃
//                                && line0.getPriceClose().subtract(line0.getPriceOpen()).divide(line1.getPriceClose(),
//                                4, RoundingMode.HALF_UP).compareTo(BigDecimal.valueOf(0.004)) >= 0
                                // 前一天是阴线 或者 是小阳线的十字星
                                && (line1.getPriceClose().compareTo(line1.getPriceOpen()) <= 0 ||
                                (line1.getPriceClose().compareTo(line1.getPriceOpen()) >= 0
                                        && line1.getPriceClose().subtract(line1.getPriceOpen()).divide(line2.getPriceClose(), 4, RoundingMode.HALF_UP)
                                        .compareTo(BigDecimal.valueOf(0.025)) <=0)
                        )
                                // macd
//                                && tech0.getMacd().compareTo(tech1.getMacd()) > 0
                                // boll线收窄的废弃
                                // && tech0.getUpBoll().subtract(tech0.getAverage20()).compareTo(tech1.getUpBoll()
                                // .subtract(tech1.getAverage20())) >= 0
                                // 最新的收盘价大于中轨
                                && line0.getPriceClose().compareTo(tech0.getAverage20()) > 0
                                // 上一天的收盘价也要大于中轨
                                && Math.max(line1.getPriceOpen().doubleValue(), line1.getPriceClose().doubleValue()) >= tech1.getAverage20().doubleValue()
                        ) {
                            // 优选
                            if (isU) {
                                // 当天的量比昨天大 或者 macd比昨天大
                                if (tech0.getMacd().compareTo(tech1.getMacd()) <= 0 || line0.getTradeVolume() <= line1.getTradeVolume()) {
                                    continue;
                                }
                            }
                            // 排除涨幅小于1的
//                            if (line0.getIncreasePercent().compareTo(BigDecimal.valueOf(1)) < 0) {
//                                continue;
//                            }

                            // boll线太窄的抛弃
                            if (tech0.getUpBoll().subtract(tech0.getLowBoll()).divide(line1.getPriceClose(), 4,
                                    RoundingMode.HALF_UP).compareTo(BigDecimal.valueOf(0.25)) < 0) {
                                continue;
                            }

                            // 排除5个交易日内有东方财富买入的票
                            List<Integer> openDays =
                                    stockOpenService.getOpenDays()
                                            .stream()
                                            .filter(openDay -> openDay.compareTo(line0.getTradeDay()) <= 0)
                                            .sorted(Comparator.reverseOrder()).limit(6)
                                            .collect(Collectors.toList());
                            Integer max = openDays.get(0);
                            Integer min = openDays.get(openDays.size() - 1);
                            List<StockWinnerList> list = stockWinnerListMapper.queryByCodeAndDays(line0.getCode(), min,
                                    max);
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
                                    lines.get(i).getIncreaseSpeed(), "趋势股调整完成反转");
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

    /**
     * 趋势调整完成预测
     * @param sb sb
     * @return  StringBuffer
     */
    public StringBuffer appendReversal(StringBuffer sb, boolean isU) {
        List<StockChoose> reversal = analyzeReversal(null, 2, null, isU);
        reversal.sort(Comparator.comparing(StockChoose::getTradeDay));
        if (CollectionUtils.isNotEmpty(reversal)) {
            reversal = appendFilter(reversal);
            if (reversal.size() > 0) {
                sb.append("★★趋势调整完成预测").append(isU ? "(优选)" : "").append("★★\r\n");
                reversal.forEach(item -> sb.append(item).append("\r\n"));
            }
            sb.append("\r\n");
        }
        return sb;
    }
}
