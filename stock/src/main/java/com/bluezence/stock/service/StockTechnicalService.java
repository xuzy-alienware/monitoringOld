package com.bluezence.stock.service;

import com.bluezence.stock.constant.MacdStatusEnum;
import com.bluezence.stock.constant.MacdTrendStatusStatus;
import com.bluezence.stock.constant.StockIndexEnum;
import com.bluezence.stock.dto.AnalyzeTechResult;
import com.bluezence.stock.entity.*;
import com.bluezence.stock.mapper.*;
import com.bluezence.stock.utils.MathUtil;
import com.bluezence.stock.utils.TechnicalUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class StockTechnicalService {

    @Autowired
    private RedisService redisService;

    @Autowired
    private StockInfoService stockInfoService;

    @Autowired
    private StockOpenService stockOpenService;

    @Autowired
    private StockKlineRemindMapper stockKlineMapper;
    @Autowired
    private StockTechnicalMapper stockTechnicalMapper;

    @Autowired
    private StockTechnicalIndexMapper stockTechnicalIndexMapper;

    @Autowired
    private StockGoldMacdMapper stockGoldMacdMapper;

    @Autowired
    private StockOpenMapper stockOpenMapper;

    @Autowired
    private StockIndexKlineMapper stockIndexKlineMapper;

    public void technical(String code, Integer tradeDay) {
        List<StockInfo> list = redisService.getStockInfoListFromRedis();
        list.stream()
                .filter(info -> code == null || info.getCode().equals(code))
                .collect(Collectors.toList())
                .forEach(info -> analyzeTechnical(info.getCode(), tradeDay));
    }

    /**
     * 分析技术指标
     * 均线5、10、20、60
     * boll线上轨、下轨
     * @param code code
     */
    public void analyzeTechnical(String code, Integer tradeDay) {
        List<StockKlineRemind> list =  stockKlineMapper.queryListByCodeDesc(code);
        if (list.size() < 5) {
            return;
        }
        LinkedList<BigDecimal> list5 = new LinkedList<>();
        LinkedList<BigDecimal> list10 = new LinkedList<>();
        LinkedList<BigDecimal> list20 = new LinkedList<>();
        LinkedList<BigDecimal> list60 = new LinkedList<>();
        BigDecimal preDea= BigDecimal.valueOf(0);
        BigDecimal ema_1_12 = BigDecimal.valueOf(0);
        BigDecimal ema_1_26 = BigDecimal.valueOf(0);
        for(int i=0; i < list.size(); i++) {
            BigDecimal dif = BigDecimal.valueOf(0);
            BigDecimal dea = BigDecimal.valueOf(0);
            BigDecimal macd = BigDecimal.valueOf(0);
            // 第一天不统计dif，dea，macd
            if (i == 0) {
                // 前一天的EMA12和EMA26都是第一天的收盘价
                ema_1_12 = list.get(i).getPriceClose();
                ema_1_26 = list.get(i).getPriceClose();
            } else {
                dif = TechnicalUtil.dif(12, 26, list.get(i).getPriceClose(), ema_1_12, ema_1_26);
                dea = TechnicalUtil.dea(12, 26, 9, list.get(i).getPriceClose(), ema_1_12, ema_1_26, preDea);
                ema_1_12 = TechnicalUtil.ema(12, list.get(i).getPriceClose(), ema_1_12);
                ema_1_26 = TechnicalUtil.ema(26, list.get(i).getPriceClose(), ema_1_26);
                preDea = dea;
                macd = TechnicalUtil.macd(dif, dea);
            }

            list5.add(list.get(i).getPriceClose());
            list10.add(list.get(i).getPriceClose());
            list20.add(list.get(i).getPriceClose());
            list60.add(list.get(i).getPriceClose());
            // 将收盘价加入到列表尾部，并移除最前面，然后计算平均值
            BigDecimal dAve5 = null;
            BigDecimal dAve10 = null;
            BigDecimal dAve20 = null;
            BigDecimal dAve60 = null;
            BigDecimal upBoll = null;
            BigDecimal lowBoll = null;
            if (i >= 4) {
                if (i >= 5) {
                    list5.removeFirst();
                }
                //System.out.println(list.get(i));
                dAve5 = BigDecimal.valueOf(MathUtil.calculateAverage(list5)).setScale(3, RoundingMode.HALF_UP);
            }
            if (i >= 9) {
                if (i >= 10) {
                    list10.removeFirst();
                }
                dAve10 = BigDecimal.valueOf(MathUtil.calculateAverage(list10)).setScale(3, RoundingMode.HALF_UP);
            }
            if (i >= 19) {
                if (i >= 20) {
                    list20.removeFirst();
                }
                dAve20 = BigDecimal.valueOf(MathUtil.calculateAverage(list20)).setScale(3, RoundingMode.HALF_UP);
                upBoll = TechnicalUtil.upBoll(list20).setScale(3, RoundingMode.HALF_UP);
                lowBoll = TechnicalUtil.lowBoll(list20).setScale(3, RoundingMode.HALF_UP);
            }
            if (i >= 59) {
                if (i >= 60) {
                    list60.removeFirst();
                }
                dAve60 = BigDecimal.valueOf(MathUtil.calculateAverage(list60)).setScale(3, RoundingMode.HALF_UP);
            }
//            if (i >= 4) {
                StockTechnical stockTechnicalIndex = new StockTechnical();
                stockTechnicalIndex.setCode(code);
                stockTechnicalIndex.setTradeDay(list.get(i).getTradeDay());
                stockTechnicalIndex.setAverage5(dAve5);
                stockTechnicalIndex.setAverage10(dAve10);
                stockTechnicalIndex.setAverage20(dAve20);
                stockTechnicalIndex.setAverage60(dAve60);
                stockTechnicalIndex.setUpBoll(upBoll);
                stockTechnicalIndex.setLowBoll(lowBoll);
                stockTechnicalIndex.setDif(dif);
                stockTechnicalIndex.setDea(dea);
                stockTechnicalIndex.setMacd(macd);
//                System.out.println(stockTechnicalIndex);
//                System.out.println("=========================================");
            if (list.get(i).getTradeDay().equals(tradeDay)) {
                System.out.println(stockTechnicalIndex);
                stockTechnicalMapper.insertOrUpdateTechnicalIndex(stockTechnicalIndex);
            }

//            }

        }
    }

    /**
     * 各个指数的macd boll分析
     *
     * @param tradeDay tradeDay
     */
    public void technicalIndex(Integer tradeDay) {
        List<StockIndexEnum> list = Arrays.asList(StockIndexEnum.values());
        for (StockIndexEnum stockIndex : list) {
            analyzeTechnicalIndex(stockIndex.getCode(), tradeDay);
        }
    }

    /**
     * 分析技术指标
     * 均线5、10、20、60
     * boll线上轨、下轨
     * @param code code
     */
    public void analyzeTechnicalIndex(String code, Integer tradeDay) {
        List<StockIndexKline> list =  stockIndexKlineMapper.queryListByCodeDesc(code);
        if (list.size() < 5) {
            return;
        }
        LinkedList<BigDecimal> list5 = new LinkedList<>();
        LinkedList<BigDecimal> list10 = new LinkedList<>();
        LinkedList<BigDecimal> list20 = new LinkedList<>();
        LinkedList<BigDecimal> list60 = new LinkedList<>();
        BigDecimal preDea= BigDecimal.valueOf(0);
        BigDecimal ema_1_12 = BigDecimal.valueOf(0);
        BigDecimal ema_1_26 = BigDecimal.valueOf(0);
        for(int i=0; i < list.size(); i++) {
            BigDecimal dif = BigDecimal.valueOf(0);
            BigDecimal dea = BigDecimal.valueOf(0);
            BigDecimal macd = BigDecimal.valueOf(0);
            // 第一天不统计dif，dea，macd
            if (i == 0) {
                // 前一天的EMA12和EMA26都是第一天的收盘价
                ema_1_12 = list.get(i).getIndexClose();
                ema_1_26 = list.get(i).getIndexClose();
            } else {
                dif = TechnicalUtil.dif(12, 26, list.get(i).getIndexClose(), ema_1_12, ema_1_26);
                dea = TechnicalUtil.dea(12, 26, 9, list.get(i).getIndexClose(), ema_1_12, ema_1_26, preDea);
                ema_1_12 = TechnicalUtil.ema(12, list.get(i).getIndexClose(), ema_1_12);
                ema_1_26 = TechnicalUtil.ema(26, list.get(i).getIndexClose(), ema_1_26);
                preDea = dea;
                macd = TechnicalUtil.macd(dif, dea);
            }

            list5.add(list.get(i).getIndexClose());
            list10.add(list.get(i).getIndexClose());
            list20.add(list.get(i).getIndexClose());
            list60.add(list.get(i).getIndexClose());
            // 将收盘价加入到列表尾部，并移除最前面，然后计算平均值
            BigDecimal dAve5 = null;
            BigDecimal dAve10 = null;
            BigDecimal dAve20 = null;
            BigDecimal dAve60 = null;
            BigDecimal upBoll = null;
            BigDecimal lowBoll = null;
            if (i >= 4) {
                if (i >= 5) {
                    list5.removeFirst();
                }
                //System.out.println(list.get(i));
                dAve5 = BigDecimal.valueOf(MathUtil.calculateAverage(list5)).setScale(3, RoundingMode.HALF_UP);
            }
            if (i >= 9) {
                if (i >= 10) {
                    list10.removeFirst();
                }
                dAve10 = BigDecimal.valueOf(MathUtil.calculateAverage(list10)).setScale(3, RoundingMode.HALF_UP);
            }
            if (i >= 19) {
                if (i >= 20) {
                    list20.removeFirst();
                }
                dAve20 = BigDecimal.valueOf(MathUtil.calculateAverage(list20)).setScale(3, RoundingMode.HALF_UP);
                upBoll = TechnicalUtil.upBoll(list20).setScale(3, RoundingMode.HALF_UP);
                lowBoll = TechnicalUtil.lowBoll(list20).setScale(3, RoundingMode.HALF_UP);
            }
            if (i >= 59) {
                if (i >= 60) {
                    list60.removeFirst();
                }
                dAve60 = BigDecimal.valueOf(MathUtil.calculateAverage(list60)).setScale(3, RoundingMode.HALF_UP);
            }
//            if (i >= 4) {
            StockTechnicalIndex stockTechnicalIndex = new StockTechnicalIndex();
            stockTechnicalIndex.setCode(code);
            stockTechnicalIndex.setTradeDay(list.get(i).getTradeDay());
            stockTechnicalIndex.setAverage5(dAve5);
            stockTechnicalIndex.setAverage10(dAve10);
            stockTechnicalIndex.setAverage20(dAve20);
            stockTechnicalIndex.setAverage60(dAve60);
            stockTechnicalIndex.setUpBoll(upBoll);
            stockTechnicalIndex.setLowBoll(lowBoll);
            stockTechnicalIndex.setDif(dif);
            stockTechnicalIndex.setDea(dea);
            stockTechnicalIndex.setMacd(macd);
//                System.out.println(stockTechnicalIndex);
//                System.out.println("=========================================");
            if (list.get(i).getTradeDay().equals(tradeDay)) {
                System.out.println(stockTechnicalIndex);
                stockTechnicalIndexMapper.insertOrUpdateTechnicalIndex(stockTechnicalIndex);
            }

//            }

        }
    }

    /**
     * 分析稳步上升趋势股
     * @param code code
     * @param day day
     * @return List<AnalyzeTechResult>
     */
    public List<AnalyzeTechResult> analyzeBoll(String code, int day) {
        List<AnalyzeTechResult> result = new ArrayList<>();
        List<StockInfo> all = stockInfoService.getStockInfos(code);
        int offset = 4;
        all.forEach(stockInfo -> {
            List<StockTechnical> lines = stockTechnicalMapper.queryStockTechnicalIndexes(stockInfo.getCode(),
                    day + offset);
            if (lines.size() >= offset + 1) {
                int limit_days = Math.min(lines.size(), day + offset);
                for(int i = 0; i < limit_days - offset; i++) {
                    boolean isUp = true;
                    // System.out.println(stockInfo.getCode() + "_" + lines.get(i).getTradeDay());
                    for (int j=i; j < i+offset; j++) {
                        // boll三条线都是向上
                        if (lines.get(j).getUpBoll() == null || lines.get(j+1).getUpBoll() == null
                            || lines.get(j).getAverage20() == null || lines.get(j+1).getAverage20() == null
                            || lines.get(j).getLowBoll() == null || lines.get(j+1).getLowBoll() == null
                        ) {
                            isUp=false;
                            break;
                        }
                        if (lines.get(j).getUpBoll().compareTo(lines.get(j+1).getUpBoll()) <= 0
                                // || lines.get(j).getAverage20().compareTo(lines.get(j+1).getAverage20()) <= 0
                                || lines.get(j).getLowBoll().compareTo(lines.get(j+1).getLowBoll()) <= 0
                        ) {
                            isUp=false;
                            break;
                        }
                    }
                    if (isUp) {
                        result.add(new AnalyzeTechResult(lines.get(i).getCode(), stockInfo.getName(),
                                lines.get(i).getTradeDay()));
                    }
                }
            }
        });
        return result;
    }

    /**
     * 分析MACD
     * @param code code
     * @param day day
     * @return List<AnalyzeTechResult>
     */
    public List<AnalyzeTechResult> analyzeMacd(String code, int day) {
        List<AnalyzeTechResult> result = new ArrayList<>();
        List<StockInfo> all = stockInfoService.getStockInfos(code);
        int offset = 4;
        all.forEach(stockInfo -> {
            List<StockTechnical> lines = stockTechnicalMapper.queryStockTechnicalIndexes(stockInfo.getCode(),
                    day + offset);
            if (lines.size() >= offset + 1) {
                int limit_days = Math.min(lines.size(), day + offset);
                for(int i = 0; i < limit_days - offset; i++) {
                    // System.out.println(stockInfo.getCode() + "_" + lines.get(i).getTradeDay());
                    if (// macd
                            lines.get(i).getMacd().compareTo(lines.get(i).getDif())>=0
                            && lines.get(i).getMacd().compareTo(lines.get(i).getDea())>=0
                            && lines.get(i).getDif().compareTo(BigDecimal.valueOf(0))>=0
                            && lines.get(i).getDea().compareTo(BigDecimal.valueOf(0))>=0
                            && lines.get(i).getMacd().compareTo(lines.get(i+1).getMacd()) >=0
                            && lines.get(i).getDif().compareTo(lines.get(i+1).getDif()) >=0
                            && lines.get(i).getDea().compareTo(lines.get(i+1).getDea()) >=0
                    ) {
                        result.add(new AnalyzeTechResult(lines.get(i).getCode(), stockInfo.getName(),
                                lines.get(i).getTradeDay()));
                    }
                }
            }
        });
        return result;
    }

    private List<StockTechnical> getTechnicals(String code, int day, int offset) {
        return stockTechnicalMapper.selectRemindByCodeAndLimitDays(code, day+offset, stockOpenService.getCurrentTradeDay());
    }

    /**
     * 空头减弱
     * @return List<StockTechnical>
     */
    public List<StockChoose> analyzeGoldOne(String code, int days) {
        List<StockChoose> result = new ArrayList<>();
        List<StockInfo> all = stockInfoService.getStockInfos(code);
        int offset = 1;
        all.forEach(stockInfo -> {
            List<StockTechnical> techs = getTechnicals(stockInfo.getCode(), days, offset);
            if (techs.size() >= offset + 1) {
                int limit_days = Math.min(techs.size(), days + offset);
                for(int i = 0; i < limit_days - offset; i++) {
                    if (techs.get(i+1).getDif().compareTo(techs.get(i+1).getDea()) > 0
                            && techs.get(i+1).getDea().compareTo(BigDecimal.valueOf(0)) > 0
                            && techs.get(i+2).getDif().compareTo(techs.get(i+2).getDea()) <= 0
                            && techs.get(i+2).getDif().compareTo(BigDecimal.valueOf(0)) > 0
                    ) {
                        result.add(new StockChoose(techs.get(i).getCode(), stockInfo.getName(),
                                techs.get(i).getTradeDay(),
                                null, null, null, null, "MACD金叉+"));
                    }
                }
            }
        });
        return result;
    }

    /**
     * 空头减弱
     * @return List<StockTechnical>
     */
    public List<StockChoose> analyzeGoldOneConfirm(String code, int days) {
        List<StockChoose> result = new ArrayList<>();
        List<StockInfo> all = stockInfoService.getStockInfos(code);
        int offset = 2;
        all.forEach(stockInfo -> {
            List<StockTechnical> techs = getTechnicals(stockInfo.getCode(), days, offset);
            if (techs.size() >= offset + 1) {
                int limit_days = Math.min(techs.size(), days + offset);
                for(int i = 0; i < limit_days - offset; i++) {
                    if (techs.get(i+1).getDif().compareTo(techs.get(i+1).getDea()) > 0
                            && techs.get(i+1).getDea().compareTo(BigDecimal.valueOf(0)) > 0
                            && techs.get(i+2).getDif().compareTo(techs.get(i+2).getDea()) <= 0
                            && techs.get(i+2).getDif().compareTo(BigDecimal.valueOf(0)) > 0
                            // 基础上新增
                            && techs.get(i).getDif().compareTo(techs.get(i+1).getDif()) > 0
                            && techs.get(i).getDif().compareTo(techs.get(i+1).getDea()) > 0
//                            && techs.get(i).getMacd().compareTo(techs.get(i+1).getMacd()) > 0
                    ) {
                        result.add(new StockChoose(techs.get(i).getCode(), stockInfo.getName(),
                                techs.get(i).getTradeDay(),
                                null, null, null, null, "确认MACD金叉+"));
                    }
                }
            }
        });
        return result;
    }

    public void analyzeGoldMacd(String code) {
        List<StockInfo> all = stockInfoService.getStockInfos(code);
        all.forEach(info -> {
            List<StockTechnical> lines = stockTechnicalMapper.queryListByCodeWithOrder(info.getCode());
            if (lines.size() >= 2) {
                for (int i = 1; i < lines.size(); i++) {
                    if (lines.get(i).getDif().compareTo(lines.get(i).getDea()) >= 0 && lines.get(i-1).getDif().compareTo(lines.get(i-1).getDea()) < 0) {
                        StockGoldMacd stockGoldMacd = new StockGoldMacd();
                        stockGoldMacd.setCode(info.getCode());
                        stockGoldMacd.setTradeDay(lines.get(i).getTradeDay());
                        stockGoldMacd.setDif(lines.get(i).getDif());
                        stockGoldMacdMapper.insertOrUpdate(stockGoldMacd);
                    }
                }
            }
        });
    }

    /**
     * 分析MACD趋势
     *
     * @param code code
     * @param tradeDay tradeDay
     * @param isUp1 isUp1 macd值是否今天比昨天大
     * @param isUp2 isUp2 macd值是否昨天比前天大
     * @param isStrong isStrong
     * @return
     */
    public List<StockChoose> analyzeMacdTrend(String code, Integer tradeDay, boolean isUp1, boolean isUp2,
                                              boolean isStrong) {
        List<StockChoose> result = new ArrayList<>();
        List<StockInfo> all = stockInfoService.getStockInfos(code);  // 取到所有股票

        all.forEach(stockInfo -> {
//            System.out.println(stockInfo.getCode());
            // 查询该股票的技术指标记录
            List<StockTechnical> techs = stockTechnicalMapper.selectRemindByCodeAndLimitDays(stockInfo.getCode(), 3,
                    tradeDay);
            if (techs.size() == 3) {
                // 取出3天的指标
                StockTechnical tech0 = techs.get(0);
                StockTechnical tech1 = techs.get(1);
                StockTechnical tech2 = techs.get(2);

                List<Integer> openDays = stockOpenMapper.getOpenDays(String.valueOf(tradeDay));

                if (tech0.getMacd() != null && tech1.getMacd() != null && tech2.getMacd() != null
                    && tech0.getAverage20() != null
                    && tech0.getLowBoll() != null && tech1.getLowBoll() != null && tech2.getLowBoll() != null) {
                    StockKlineRemind line0 = stockKlineMapper.queryByKey(stockInfo.getCode(), tradeDay);
                    StockKlineRemind line1 = stockKlineMapper.queryByKey(stockInfo.getCode(), openDays.get(1));
                    if (line0 != null && line1 != null) {
                        // 排除水下下轨跌幅扩大 的
                        // 中轨下
//                    if (tech0.getMacd().doubleValue() < 0
//                            && line0.getPriceClose().compareTo(tech0.getAverage20()) < 0
//                            && tech0.getLowBoll().subtract(tech1.getLowBoll()).doubleValue() < 0) {
//                    } else
                        if (line0.getPriceClose().compareTo(tech0.getAverage20()) <= 0
                                && line1.getTradeVolume()*2 <= line0.getTradeVolume()) {
                            // 价格在中轨下，但是放巨量， 排除
                        } else {
                            // 判断MACD形态
                            BigDecimal sub1 = tech0.getMacd().subtract(tech1.getMacd());
                            BigDecimal sub2 = tech1.getMacd().subtract(tech2.getMacd());

                            // 如果持续增大，且增量放大,继续上涨信号
                            // 如果持续增大，但能量减小,到顶信号
                            StockChoose choose = new StockChoose(stockInfo.getCode(), stockInfo.getName(), tradeDay);
                            choose.setPriceClose(line0.getPriceClose());
                            if (tech0.getMacd().compareTo(tech1.getMacd()) > 0 && tech1.getMacd().compareTo(tech2.getMacd()) >= 0) {
                                choose.setMacdStatus(MacdStatusEnum.RISE.getStatus());
                            } else if (tech0.getMacd().compareTo(tech1.getMacd()) < 0 && tech1.getMacd().compareTo(tech2.getMacd()) <= 0) {
                                choose.setMacdStatus(MacdStatusEnum.FALL.getStatus());
                            } else if (tech0.getMacd().compareTo(tech1.getMacd()) > 0 && tech1.getMacd().compareTo(tech2.getMacd()) <= 0) {
                                choose.setMacdStatus(MacdStatusEnum.BOTTOM.getStatus());
                            } else if (tech0.getMacd().compareTo(tech1.getMacd()) <= 0 && tech1.getMacd().compareTo(tech2.getMacd()) > 0) {
                                choose.setMacdStatus(MacdStatusEnum.TOP.getStatus());
                            } else {
                                choose.setMacdStatus(MacdStatusEnum.TOP.getStatus());
                            }
                            if (choose.getMacdStatus() == MacdStatusEnum.RISE.getStatus()) {
                                if (tech0.getMacd().subtract(tech1.getMacd()).compareTo(tech1.getMacd().subtract(tech2.getMacd())) > 0) {
                                    choose.setMacdTrendStatus(MacdTrendStatusStatus.STRONG.getStatus());
                                } else {
                                    choose.setMacdTrendStatus(MacdTrendStatusStatus.WEAK.getStatus());
                                }
                            } else if (choose.getMacdStatus() == MacdStatusEnum.FALL.getStatus()) {
                                if (tech0.getMacd().subtract(tech1.getMacd()).compareTo(tech1.getMacd().subtract(tech2.getMacd())) < 0) {
                                    choose.setMacdTrendStatus(MacdTrendStatusStatus.STRONG.getStatus());
                                } else {
                                    choose.setMacdTrendStatus(MacdTrendStatusStatus.WEAK.getStatus());
                                }
                            }
                            choose.setUpUp(tech0.getUpBoll().compareTo(tech1.getUpBoll()) > 0);
                            choose.setMiddleUp(tech0.getAverage20().compareTo(tech1.getAverage20()) > 0);
                            choose.setLowUp(tech0.getLowBoll().compareTo(tech1.getLowBoll()) > 0);

                            choose.setUpSpeed(tech0.getUpBoll()
                                    .subtract(tech1.getUpBoll()).multiply(BigDecimal.valueOf(100)).divide(line0.getPriceClose(), 2, RoundingMode.FLOOR));
                            choose.setMiddleSpeed(tech0.getAverage20()
                                    .subtract(tech1.getAverage20()).multiply(BigDecimal.valueOf(100)).divide(line0.getPriceClose(), 2, RoundingMode.FLOOR));
                            choose.setLowSpeed(tech0.getLowBoll()
                                    .subtract(tech1.getLowBoll()).multiply(BigDecimal.valueOf(100)).divide(line0.getPriceClose(), 2, RoundingMode.FLOOR));

                            choose.setDistanceUp(tech0.getUpBoll()
                                    .subtract(line0.getPriceMax()).multiply(BigDecimal.valueOf(100)).divide(line0.getPriceClose()
                                            , 2, RoundingMode.FLOOR));
                            choose.setDistanceMiddle(tech0.getAverage20()
                                    .subtract(line0.getPriceClose()).multiply(BigDecimal.valueOf(100)).divide(line0.getPriceClose()
                                            , 2, RoundingMode.FLOOR));
                            choose.setDistanceLow(line0.getPriceMin()
                                    .subtract(tech0.getLowBoll()).multiply(BigDecimal.valueOf(100)).divide(line0.getPriceClose()
                                            , 2, RoundingMode.FLOOR));

                            choose.setBetween(tech0.getUpBoll()
                                    .subtract(tech0.getLowBoll()).multiply(BigDecimal.valueOf(100)).divide(line0.getPriceClose(), 2, RoundingMode.FLOOR));
                            if (isUp1 && isUp2 && tech0.getMacd().compareTo(tech1.getMacd()) > 0
                                    && tech1.getMacd().compareTo(tech2.getMacd()) > 0) {
                                // 上涨能量放大，上涨信号
                                if (isStrong && sub1.doubleValue() >= sub2.doubleValue() && tech0.getMacd().doubleValue() > 0) {
                                    // 上涨能量虽然方法，还需要判断跌速
                                    // macd在水下 并且收盘价低于中轨
                                    if (tech0.getMacd().doubleValue() < 0 && line0.getPriceClose().compareTo(tech0.getAverage20()) < 0) {
                                        choose.setLinePercent(tech0.getLowBoll().subtract(tech1.getLowBoll()).
                                                multiply(BigDecimal.valueOf(100)).divide(line1.getPriceClose(), 2, RoundingMode.FLOOR));
                                    }
                                    result.add(choose);
                                }
                                // 上涨能量减弱，到顶信号
                                if (!isStrong && sub1.doubleValue() < sub2.doubleValue()) {
                                    result.add(choose);
                                }
                            }

                            // 如果持续减小，且增量放大,继续下跌
                            // 如果持续减小，但能量减小,到底信号
                            if (!isUp1 && !isUp2 && tech0.getMacd().compareTo(tech1.getMacd()) < 0
                                    && tech1.getMacd().compareTo(tech2.getMacd()) < 0) {
                                // 下跌能量放大，下跌信号
                                if (isStrong && sub1.doubleValue() <= sub2.doubleValue()) {
                                    result.add(choose);
                                }
                                // 上涨能量减弱，到底信号
                                if (!isStrong && sub1.doubleValue() > sub2.doubleValue()) {
                                    result.add(choose);
                                }
                            }

                            // 如果是底部反转
                            if (isUp1 && !isUp2 && tech0.getMacd().compareTo(tech1.getMacd()) > 0
                                    && tech1.getMacd().compareTo(tech2.getMacd()) <= 0
                                    && tech1.getMacd().doubleValue() >= 0
//                                    && tech0.getMacd().compareTo(tech1.getMacd()) > 0
//                                    && tech0.getMacd().compareTo(tech2.getMacd()) < 0
                                    && tech0.getMacd().compareTo(tech2.getMacd()) > 0
                            ) {
                                result.add(choose);
                            }

                            // 如果是高位反转
                            if (!isUp1 && isUp2 && tech0.getMacd().compareTo(tech1.getMacd()) <= 0
                                    && tech1.getMacd().compareTo(tech2.getMacd()) >= 0) {
                                result.add(choose);
                            }
                        }
                    }
                }
            }
        });
        return result;
    }
}
