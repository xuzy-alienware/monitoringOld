package com.bluezence.stock.service;

import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.bluezence.stock.constant.MacdStatusEnum;
import com.bluezence.stock.constant.StockIndexEnum;
import com.bluezence.stock.entity.*;
import com.bluezence.stock.mapper.StockIndexKlineMapper;
import com.bluezence.stock.mapper.StockTechnicalIndexMapper;
import com.bluezence.stock.mapper.StockTechnicalMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class SelfRemindService {

    private final String hook = "https://oapi.dingtalk"
            + ".com/robot/send?access_token=f7b6e7b12827622d5aedef31cbdf180706bd66beb9e6cd26724e8387e0f5ea46";
    private final String secret = "SECb5745bb664e6685d3e3630fcc54288aee815a2bcab696331bee55d176d8ffd42";

    private final String hook_metric = "https://oapi.dingtalk"
            + ".com/robot/send?access_token=64c3ded8d803813141d8a594da0f3ec1f22d001ea426493025f5ca4ae7768be3";

    private final String hook_secret = "SEC960500b07acfe6940c17e82af5aec4e04e02458840fc46c2a147c53c7c7042ce";

    private final String hook_1855 = "https://oapi.dingtalk.com/robot/send?access_token=0570c38f88c46e3893aefa30ef9bb76097347bb4c9d854e3fe5022874045a383";
    private final String secret_1855 = "SEC8338d759499377c3c8c436c2a634c2fdac423db1b9d1a153ad034d979e83af8b";

    @Autowired
    private DingService dingService;

    @Autowired
    private RemindService remindService;

    @Autowired
    private StockInfoService stockInfoService;

    @Autowired
    private StockOpenService stockOpenService;

    @Autowired
    private StockTechnicalMapper stockTechnicalMapper;

    @Autowired
    private StockTechnicalService stockTechnicalService;

    @Autowired
    private StockTechnicalIndexMapper stockTechnicalIndexMapper;

    @Autowired
    private StockIndexKlineMapper stockIndexKlineMapper;

    public void remind() {

        List<String> my = new ArrayList<>();
        my.add("002047");
        my.add("001339");
        my.add("001212");
        my.add("002945");
        my.add("603667");
        my.add("000801");
        my.add("600348");
        my.add("000938");

        Map<String, String> all =
                stockInfoService.getStockInfos(null).stream().filter(item -> my.contains(item.getCode())).collect(Collectors.toMap(StockInfo::getCode, StockInfo::getName));

        StringBuffer sb = new StringBuffer();
        List<StockChoose> result = new ArrayList<>();
        List<StockKlineRemind> reminds = remindService.getRemindFromRedis();
        reminds.stream().filter(item -> my.contains(item.getCode())).forEach(item -> {
            result.add(new StockChoose("******", all.get(item.getCode()).substring(0, 2),
                    item.getTradeDay(),
                    item.getPriceClose(),
                    item.getIncreasePercent(),
                    // (当前价-开盘价)*100/(当前价-涨跌)
                    item.getPriceClose().subtract(item.getPriceOpen()).multiply(BigDecimal.valueOf(100)).
                            divide(item.getPriceClose().subtract(item.getIncreaseAmount()), 2, RoundingMode.HALF_UP),
                    item.getIncreaseSpeed(), ""));
        });
        if (CollectionUtils.isNotEmpty(result)) {
            // name_涨幅_涨速
            result.forEach(item -> sb.append(item.getName()).append("_").append(item.getIncreasePercent()).append("_").append(item.getIncreaseSpeed()).append("|"));
        }
        dingService.dingRequest(hook_metric, hook_secret, sb.toString());

    }

    public void alarm() {
        List<String> my = new ArrayList<>();
        my.add("002047");
        my.add("001339");
        my.add("001212");
        my.add("002945");
        my.add("603667");
        my.add("000801");
        my.add("600348");
        my.add("000938");

        Map<String, StringBuilder> result = analyzeTrend(my);

        StringBuilder good = result.get("good");
        StringBuilder bad = result.get("bad");
        if (good.length() > 0 || bad.length() > 0) {
//            sb.append("\n|M>0|M0|DIF|DIF0|DEA0");
            dingService.dingRequest(hook_metric, hook_secret, good.append(bad).toString());
        }
    }

    public Map<String, StringBuilder> analyzeTrend(List<String> my) {
        Map<String, String> all = stockInfoService.getStockInfos(null)
                .stream()
                .filter(item -> my.contains(item.getCode()))
                .collect(Collectors.toMap(StockInfo::getCode, StockInfo::getName));

        List<StockKlineRemind> reminds = remindService.getRemindFromRedis();

        List<Integer> tradeDays = stockOpenService.getOpenDays().subList(0, 3);
        Integer today = tradeDays.get(0);
        Integer previous = tradeDays.get(1);
        Integer prePrevious = tradeDays.get(2);

        StringBuilder good = new StringBuilder();
        StringBuilder bad = new StringBuilder();

        reminds.stream().filter(item -> my.contains(item.getCode())).forEach(item -> {
            StockTechnical tech0 = stockTechnicalMapper.queryByCodeAndDay(item.getCode(), today);
            StockTechnical tech1 = stockTechnicalMapper.queryByCodeAndDay(item.getCode(), previous);
            StockTechnical tech2 = stockTechnicalMapper.queryByCodeAndDay(item.getCode(), prePrevious);

            // 计算当天最高价距离上轨的位置
            BigDecimal priceMax = item.getPriceMax();
            BigDecimal priceYesterdayClose = item.getPriceClose().subtract(item.getIncreaseAmount());

            String percentStr = "";

            if (priceMax.compareTo(tech0.getUpBoll()) > 0) {
                double percent =
                        tech0.getUpBoll().subtract(priceMax).multiply(BigDecimal.valueOf(100)).divide(priceYesterdayClose
                                , 2, RoundingMode.FLOOR).doubleValue();
                percentStr = "(" + percent + ")";
            }



//            int macdUp = tech0.getMacd().doubleValue() > 0 ? 1 : 0; // macd > 0
            int macd0Upper1 = tech0.getMacd().compareTo(tech1.getMacd()) > 0 ? 1 : 0;  // macd0比macd1大
            int macd1Upper2 = tech1.getMacd().compareTo(tech2.getMacd()) > 0 ? 1 : 0;  // macd1比macd2大

//            int difUp = tech0.getDif().compareTo(tech0.getDea()) > 0 ? 1 : 0;  // dif在dea上
//            int difUpper = tech0.getDif().compareTo(tech1.getDif()) > 0 ? 1 : 0; // dif比上一日大
//            int deaUpper = tech0.getDea().compareTo(tech1.getDea()) > 0 ? 1 : 0; // dif比上一日大

            // 如果今天势能大于昨天，并且前天也大于昨天  向好：势能反转
            // 如果今天势能大于昨天，并且昨天也大于前天  向好：势能增强
            if (macd0Upper1 == 1) {
                if (macd1Upper2 == 0) {
                    good.append(all.get(item.getCode()), 0, 2)
                            .append("√").append(percentStr).append("_");
                } else {
                    String flag = "↓";
                    if (tech0.getMacd().subtract(tech1.getMacd()).compareTo(tech1.getMacd().subtract(tech2.getMacd())) >= 0) {
                        flag = "↑";
                    }
                    good.append(all.get(item.getCode()), 0, 2)
                            .append("↑").append(flag).append(percentStr).append("_");
                }
            } else {
                if (macd1Upper2 == 0) {
                    String flag = "↓";
                    if (tech2.getMacd().subtract(tech1.getMacd()).compareTo(tech1.getMacd().subtract(tech0.getMacd())) >= 0) {
                        flag = "↑";
                    }
                    bad.append(all.get(item.getCode()), 0, 2)
                            .append("↓").append(flag).append(percentStr).append("_");
                } else {
                    bad.append(all.get(item.getCode()), 0, 2)
                            .append("^").append(percentStr).append("_");
                }
            }
        });
        Map<String, StringBuilder> result = new HashMap<>();
        result.put("good", good);
        result.put("bad", bad);
        return result;
    }

    public void alarmIndex() {

        List<Integer> tradeDays = stockOpenService.getOpenDays().subList(0, 3);
        Integer today = tradeDays.get(0);
        Integer previous = tradeDays.get(1);
        Integer prePrevious = tradeDays.get(2);

        StockTechnicalIndex tech0 = stockTechnicalIndexMapper.queryByCodeAndDay(StockIndexEnum.SH.getCode(), today);
        StockTechnicalIndex tech1 = stockTechnicalIndexMapper.queryByCodeAndDay(StockIndexEnum.SH.getCode(), previous);
        StockTechnicalIndex tech2 = stockTechnicalIndexMapper.queryByCodeAndDay(StockIndexEnum.SH.getCode(),
                prePrevious);

        StringJoiner sb = new StringJoiner("_");

        int macd0Upper1 = tech0.getMacd().compareTo(tech1.getMacd()) > 0 ? 1 : 0;  // macd0比macd1大
        int macd1Upper2 = tech1.getMacd().compareTo(tech2.getMacd()) > 0 ? 1 : 0;  // macd1比macd2大

        // 如果今天势能大于昨天，并且前天也大于昨天  向好：势能反转
        // 如果今天势能大于昨天，并且昨天也大于前天  向好：势能增强
//        sb.add(StockIndexEnum.SH.getName().substring(0, 2));

        StockIndexKline kline = stockIndexKlineMapper.queryByKey(StockIndexEnum.SH.getCode(), today);
        sb.add(kline.getIndexClose().toString());
        sb.add(kline.getIncreasePercent().toString() + "%");
        if (macd0Upper1 == 1) {
            if (macd1Upper2 == 0) {
                sb.add("√");
            } else {
                String flag = "↓";
                if (tech0.getMacd().subtract(tech1.getMacd()).compareTo(tech1.getMacd().subtract(tech2.getMacd())) >= 0) {
                    flag = "↑";
                }
                sb.add("↑" + flag);
            }
        } else {
            if (macd1Upper2 == 0) {
                String flag = "↓";
                if (tech2.getMacd().subtract(tech1.getMacd()).compareTo(tech1.getMacd().subtract(tech0.getMacd())) >= 0) {
                    flag = "↑";
                }
                sb.add("↓" + flag);
            } else {
                sb.add("^");
            }
        }
        List<StockKlineRemind> reminds = remindService.getRemindFromRedis();
        long zhang =
                reminds.stream().filter(item -> item.getIncreaseAmount().compareTo(BigDecimal.valueOf(0)) > 0).count();
        long ping =
                reminds.stream().filter(item -> item.getIncreaseAmount().compareTo(BigDecimal.valueOf(0)) == 0).count();
        long die =
                reminds.stream().filter(item -> item.getIncreaseAmount().compareTo(BigDecimal.valueOf(0)) < 0).count();

        sb.add(String.valueOf(zhang));
        sb.add(String.valueOf(ping));
        sb.add(String.valueOf(die));

        if (sb.length() > 0) {
            System.out.println(sb);
            dingService.dingRequest(hook_metric, hook_secret, sb.toString());
        }
    }

    public StringBuffer macdReverse() {
        // 到底反转信号
        Integer today = stockOpenService.getCurrentTradeDay();
//        Integer today = 20240118;
        List<StockChoose> list4 = stockTechnicalService.analyzeMacdTrend(null, today, true, false, true);
        StringBuffer sb = new StringBuffer();
        list4 =
                list4.stream().filter(item -> (item.getCode().startsWith("00")
                        || item.getCode().startsWith("60") || item.getCode().startsWith("30")) && !item.getName().contains("退")
                        && !item.getName().contains("ST")).collect(Collectors.toList());
        list4 =
                list4.stream().filter(item -> item.getMacdStatus() == MacdStatusEnum.BOTTOM.getStatus() &&
                                item.getDistanceLow().doubleValue() > 0 && item.getDistanceMiddle().doubleValue() < 0)
                        .collect(Collectors.toList());
        if (list4.size() > 0) {
            sb.append(today).append("\n");
//            sb.append("====到底反转信号====\n");
            list4.forEach(item -> sb.append(item.appendResult()).append("\n"));
//            sb.append("合计：").append(list4.size());
//            dingService.dingRequest(hook_metric, hook_secret, sb.toString());
        }
        return sb;
    }

}
