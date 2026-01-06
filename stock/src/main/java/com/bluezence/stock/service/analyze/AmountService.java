package com.bluezence.stock.service.analyze;

import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.bluezence.stock.entity.StockChoose;
import com.bluezence.stock.entity.StockInfo;
import com.bluezence.stock.entity.StockKlineRemind;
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
import java.util.LinkedList;
import java.util.List;

@Service
public class AmountService extends AnalyzeRemindService {
    @Autowired
    private StockInfoService stockInfoService;

    @Autowired
    private RemindService remindService;

    @Autowired
    private StockOpenService stockOpenService;

    /**
     * 成交量分析
     * @return
     */
    public List<StockChoose> analyzeAmount(String code, Integer tradeDay, int counts, int lineNums) {
        List<StockChoose> result = new ArrayList<>();
        // 所有股票账号
        List<StockInfo> all = stockInfoService.getStockInfos(code);

        // 所有K线
        List<StockKlineRemind> reminds = remindService.getRemindFromRedis();

        // 遍历股票
        all.forEach(stockInfo -> {
            // 从20220101开始的所有K线
            List<StockKlineRemind> lines = getReminds(reminds, stockInfo.getCode(), lineNums, 0);

            for (int i = 0; i < lines.size() - 7; i++) {
                StockKlineRemind remindi = lines.get(i);
                if (tradeDay != null && !tradeDay.equals(remindi.getTradeDay())) {
                    continue;
                }
                // 最近的三根K线
                StockKlineRemind remindi1 = lines.get(i+1);
                StockKlineRemind remindi2 = lines.get(i+2);
                StockKlineRemind remindi3 = lines.get(i+3);

                // 三根K线至少有两根是阳线
                // 当天必须是阳线
                if(remindi.getPriceClose().compareTo(remindi.getPriceOpen()) <= 0) continue;
                if ((remindi1.getPriceClose().compareTo(remindi1.getPriceOpen()) > 0 ? 1 : 0)
                        + (remindi2.getPriceClose().compareTo(remindi2.getPriceOpen()) > 0 ? 1 : 0) < 1) {
                    continue;
                }

                // 不能存在中大阴线和跌幅过大
                if (remindi1.getYinBig() || remindi1.getYinMiddle() ||
                        remindi2.getYinBig() || remindi2.getYinMiddle()) {
                    continue;
                }
                if (remindi1.getIncreasePercent().doubleValue() <= -6.67
                        || remindi2.getIncreasePercent().doubleValue() <= -6.67) {
                    continue;
                }

                // 存在放量
                if (remindi.getTradeVolume() < remindi2.getTradeVolume() * 1.2
                        && remindi1.getTradeVolume() < remindi2.getTradeVolume() * 1.5
//                    && Math.abs(remindi2.getTradeVolume() - remindi3.getTradeVolume()) < 0.5
                ) {
                    continue;
                }

                // 三个交易日的成交量之和
                Long count1 = remindi.getTradeVolume() + remindi1.getTradeVolume() + remindi2.getTradeVolume();
                int count = 0;

                LinkedList<StockKlineRemind> list = new LinkedList<>();
                for (int j = i+3; j < lines.size() - 4; j++) {
                    // 列表里已经有3根K线，先计算，再移除第一次，新的加再最后
                    if (list.size() == 3) {
                        list.removeFirst();
                    }
                    list.addLast(lines.get(j));

                    // 如果加入一个之后达到3条K线，则计算成交量总和
                    if (list.size() == 3) {
                        // 地量
                        if (Math.abs(list.get(0).getTradeVolume() - list.get(1).getTradeVolume()) < 0.5
                                && Math.abs(list.get(1).getTradeVolume() - list.get(2).getTradeVolume()) < 0.5
                        ) {
                            break;
                        }

                        Long count2 =
                                list.get(0).getTradeVolume() + list.get(1).getTradeVolume() + list.get(2).getTradeVolume();
                        if (count1 < count2 * 1.5) {
                            break;
                        } else {
                            count++;
                            if (count >= counts) {
                                break;
                            }
                        }
                    }
                }

                // 如果三个交易日成交量达到周期数，则开始计算下一个
                if (count >= counts) {
                    StockChoose temp = null;
                    temp = new StockChoose(lines.get(i).getCode(), stockInfo.getName(),
                            lines.get(i).getTradeDay(),
                            lines.get(i).getPriceClose(),
                            lines.get(i).getIncreasePercent(),
                            // (当前价-开盘价)*100/(当前价-涨跌)
                            lines.get(i).getPriceClose().subtract(lines.get(i).getPriceOpen()).multiply(BigDecimal.valueOf(100)).
                                    divide(lines.get(i).getPriceClose().subtract(lines.get(i).getIncreaseAmount()), 2
                                            , RoundingMode.HALF_UP),
                            lines.get(i).getIncreaseSpeed(), "持续上涨");
                    if (temp != null) {
                        setTrend(temp);
                        result.add(temp);
                    }
                }
            }
        });
        return result;
    }

    /**
     * 趋势调整完成预测
     * @return  StringBuffer
     */
    public StringBuffer appendAmount(StringBuffer sb, int counts, int lineNums) {
        List<StockChoose> amount = analyzeAmount(null, stockOpenService.getCurrentTradeDay(), counts, lineNums);
        amount.sort(Comparator.comparing(StockChoose::getTradeDay));
        if (CollectionUtils.isNotEmpty(amount)) {
            amount = appendFilter(amount);
            if (amount.size() > 0) {
                sb.append("★★放量").append("★★\r\n");
                amount.forEach(item -> sb.append(item).append("\r\n"));
            }
            sb.append("\r\n");
        }
        return sb;
    }
}
