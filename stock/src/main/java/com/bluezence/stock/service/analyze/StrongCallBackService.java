package com.bluezence.stock.service.analyze;

import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.bluezence.stock.entity.*;
import com.bluezence.stock.enums.CallBackEnums;
import com.bluezence.stock.mapper.StockExtremeMapper;
import com.bluezence.stock.mapper.StockKlineRemindMapper;
import com.bluezence.stock.mapper.StockTechnicalMapper;
import com.bluezence.stock.mapper.StockWinnerListMapper;
import com.bluezence.stock.service.AnalyzeRemindService;
import com.bluezence.stock.service.StockInfoService;
import com.bluezence.stock.service.StockOpenService;
import com.bluezence.stock.utils.DateUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class StrongCallBackService extends AnalyzeRemindService {
    @Autowired
    private StockInfoService stockInfoService;

    @Autowired
    private StockTechnicalMapper stockTechnicalMapper;

    @Autowired
    private StockKlineRemindMapper stockKlineRemindMapper;

    @Autowired
    private StockOpenService stockOpenService;

    @Autowired
    private StockExtremeMapper stockExtremeMapper;

    @Autowired
    private StockWinnerListMapper stockWinnerListMapper;

    /**
     * 转强势
     * 至少5根K线
     *
     * @param code     code
     * @param tradeDay tradeDay
     * @return List<AnalyzeResult>
     */
    public List<StockChoose> analyzeStrongCallBack(String code, Integer tradeDay, String percent) {
        List<StockChoose> result = new ArrayList<>();
        List<StockInfo> all = stockInfoService.getStockInfos(code);  // 先拿到所有的股票
        List<Integer> openDays = stockOpenService.getOpenDays();  // 所有的交易日期
        // 得到最近3个极值
        List<Integer> exDays = openDays
                .stream()
                .filter(openDay -> openDay.compareTo(tradeDay) <= 0)
                .sorted(Comparator.reverseOrder()).limit(3).sorted()
                .collect(Collectors.toList());
        // 每个股票进行分析
        all.forEach(info -> {
            // 先查询阶段， 最近的极值是高点
            List<StockExtreme> list = stockExtremeMapper.queryRecentExtremeLimit(info.getCode(), exDays.get(0), 3);
            if (list.size() == 3 && list.get(0).getType() == '1') {
                StockExtreme top = list.get(0);
                StockExtreme bottom = list.get(1);
                StockExtreme top1 = list.get(2);
                // 如果最高-最低小于20个点的抛弃
                if (top.getPrice().compareTo(bottom.getPrice().multiply(BigDecimal.valueOf(1.2))) >= 0) {
                    // 如果高点低于前高，弱势股，抛弃
                    if (top.getPrice().compareTo(top1.getPrice()) >= 0) {
                        // 高点、低点对应的回调价格比例
                        BigDecimal price236 =
                                top.getPrice().subtract(top.getPrice().subtract(bottom.getPrice()).multiply(BigDecimal.valueOf(0.236)));
                        BigDecimal price382 =
                                top.getPrice().subtract(top.getPrice().subtract(bottom.getPrice()).multiply(BigDecimal.valueOf(0.382)));
                        BigDecimal price50 =
                                top.getPrice().subtract(top.getPrice().subtract(bottom.getPrice()).multiply(BigDecimal.valueOf(0.5)));
                        BigDecimal price618 =
                                top.getPrice().subtract(top.getPrice().subtract(bottom.getPrice()).multiply(BigDecimal.valueOf(0.618)));
                        BigDecimal price809 =
                                top.getPrice().subtract(top.getPrice().subtract(bottom.getPrice()).multiply(BigDecimal.valueOf(0.809)));
                        Integer topDay = top.getTradeDay();
                        Integer bottomDay = bottom.getTradeDay();
                        // 分别获取最近两天的技术指标，当天和前一天
                        StockTechnical techTradeDay = stockTechnicalMapper.queryByCodeAndDay(info.getCode(), tradeDay);
                        Integer lastDay = openDays
                                .stream()
                                .filter(openDay -> openDay.compareTo(tradeDay) < 0)
                                .sorted(Comparator.reverseOrder()).limit(1)
                                .collect(Collectors.toList()).get(0);
                        StockTechnical techLastDay = stockTechnicalMapper.queryByCodeAndDay(info.getCode(), lastDay);

                        // 当天的K线
                        StockKlineRemind today = stockKlineRemindMapper.queryByKey(info.getCode(), tradeDay);
                        // 当天阳线长度需要超过1个点
                        if (today != null && today.getPriceClose().subtract(today.getPriceOpen())
                                .compareTo(today.getPriceClose().subtract(today.getIncreaseAmount()).multiply(BigDecimal.valueOf(0.01))) > 0
                            // 当天需要是金叉
//                            && techTradeDay != null && techLastDay != null
//                                && techTradeDay.getDif() != null && techLastDay.getDif() != null
//                                && techTradeDay.getDea() != null && techLastDay.getDea() != null
//                                && techTradeDay.getDif().compareTo(techTradeDay.getDea()) > 0
//                                && techLastDay.getDif().compareTo(techLastDay.getDea()) < 0
                        ) {
                            // 排除4个交易日内有龙虎榜的票
                            List<Integer> winnerDays = openDays
                                    .stream()
                                    .filter(openDay -> openDay.compareTo(tradeDay) <= 0)
                                    .sorted(Comparator.reverseOrder()).limit(9)
                                    .collect(Collectors.toList());
                            Integer max = winnerDays.get(0);
                            Integer min = winnerDays.get(winnerDays.size() - 1);
                            List<StockWinnerList> winners = stockWinnerListMapper.queryByCodeAndDays(info.getCode(),
                                    min, max);
//                            if (list.size() > 0) {
//                                continue;
//                            }
                            if (winners == null || winners.stream().noneMatch(item -> item.getOperatedeptName().startsWith("东方财富"))) {
                                // 当天收盘价在236和382中间以上
                                // 当天最低价要在236和382中间以下
                                List<StockKlineRemind> interval =
                                        stockKlineRemindMapper.queryByInterval(info.getCode(), topDay, tradeDay);
                                // 调整时间不能少于三个交易日
                                if (interval.size() >= 2) {
                                    interval.sort(Comparator.comparing(StockKlineRemind::getPriceMin));
                                    if (today.getPriceClose().compareTo(today.getPriceOpen()) > 0
                                            && today.getPriceClose().compareTo(price236.add(price382).divide(BigDecimal.valueOf(2))) > 0
                                            && today.getPriceMin().compareTo(price236.add(price382).divide(BigDecimal.valueOf(2))) < 0) {
                                        // 最高价到当天之间的最低价不能低于382和50中间以下
                                        if (interval.get(0).getPriceMin().compareTo(price382.add(price50).divide(BigDecimal.valueOf(2))) > 0
                                                && CallBackEnums.PERCENT_382.getPercent().equals(percent)) {
                                            StockChoose temp = null;
                                            temp = new StockChoose(today.getCode(), info.getName(),
                                                    today.getTradeDay(),
                                                    today.getPriceClose(),
                                                    today.getIncreasePercent(),
                                                    // (当前价-开盘价)*100/(当前价-涨跌)
                                                    today.getPriceClose().subtract(today.getPriceOpen()).multiply(BigDecimal.valueOf(100)).
                                                            divide(today.getPriceClose().subtract(today.getIncreaseAmount()), 2, RoundingMode.HALF_UP),
                                                    today.getIncreaseSpeed(), "回调0.382");
                                            setTrend(temp);
                                            result.add(temp);
                                        }
                                    }
                                    // 当天收盘价在50和618中间以上
                                    // 当天最低价要在50和618中间以下
                                    if (today.getPriceClose().compareTo(today.getPriceOpen()) > 0
                                            && today.getPriceClose().compareTo(price50.add(price618).divide(BigDecimal.valueOf(2))) > 0
                                            && today.getPriceMin().compareTo(price50.add(price618).divide(BigDecimal.valueOf(2))) < 0) {
                                        if (interval.get(0).getPriceMin().compareTo(price618.add(price809).divide(BigDecimal.valueOf(2))) > 0
                                                && CallBackEnums.PERCENT_618.getPercent().equals(percent)) {
                                            StockChoose temp = null;
                                            temp = new StockChoose(today.getCode(), info.getName(),
                                                    today.getTradeDay(),
                                                    today.getPriceClose(),
                                                    today.getIncreasePercent(),
                                                    // (当前价-开盘价)*100/(当前价-涨跌)
                                                    today.getPriceClose().subtract(today.getPriceOpen()).multiply(BigDecimal.valueOf(100)).
                                                            divide(today.getPriceClose().subtract(today.getIncreaseAmount()), 2, RoundingMode.HALF_UP),
                                                    today.getIncreaseSpeed(), "回调0.618");
                                            setTrend(temp);
                                            result.add(temp);
                                        }
                                    }
                                }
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
     *
     * @param sb sb
     * @return StringBuffer
     */
    public StringBuffer appendStrongCallBack(StringBuffer sb, CallBackEnums percent) {
        List<StockChoose> reversal = analyzeStrongCallBack(null, Integer.parseInt(DateUtil.getCurrentDateStr()),
                percent.getPercent());
        reversal.sort(Comparator.comparing(StockChoose::getTradeDay));
        if (CollectionUtils.isNotEmpty(reversal)) {
            reversal = appendFilter(reversal);
            if (reversal.size() > 0) {
                sb.append("★★强势股调整完成预测(").append(percent.getPercent()).append(")★★\r\n");
                reversal.forEach(item -> sb.append(item).append("\r\n"));
            }
            sb.append("\r\n");
        }
        return sb;
    }
}
