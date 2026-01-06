package com.bluezence.stock.service.analyze;

import com.bluezence.stock.entity.StockExtreme;
import com.bluezence.stock.entity.StockInfo;
import com.bluezence.stock.entity.StockKlineRemind;
import com.bluezence.stock.mapper.StockExtremeMapper;
import com.bluezence.stock.mapper.StockKlineRemindMapper;
import com.bluezence.stock.service.AnalyzeRemindService;
import com.bluezence.stock.service.RemindService;
import com.bluezence.stock.service.StockInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class StageService extends AnalyzeRemindService {
    @Autowired
    private StockInfoService stockInfoService;

    @Autowired
    private StockKlineRemindMapper stockKlineRemindMapper;

    @Autowired
    private StockExtremeMapper stockExtremeMapper;

    /**
     * 阶段涨跌分析
     *
     * @param code code
     */
    public void analyzeStage(String code) {
        List<StockInfo> all = stockInfoService.getStockInfos(code);
        all.forEach(info -> {
            try {
                List<StockKlineRemind> lines = stockKlineRemindMapper.queryListByCodeWithOrder(info.getCode());
                int size = lines.size();
                if (size >= 3) {
                    // 前低 前前低
                    // 前高 前前高
                    BigDecimal pStageLowPrice = null;
                    BigDecimal pStageUpPrice = null;

                    // 临时前低
                    BigDecimal tmpStageLowPrice = null;
                    Integer tmpStageLowDay = null;

                    // 临时前高
                    BigDecimal tmpStageUpPrice = null;
                    Integer tmpStageUpDay = null;

                    int preFlag = 0;
                    // 当天股价的最高价比前3天高 并且比后3天高
                    for (int i = 3; i < size; i++) {
                        StockExtreme stockExtreme = new StockExtreme();
                        StockKlineRemind remind = lines.get(i);
                        stockExtreme.setCode(remind.getCode());
                        stockExtreme.setTradeDay(remind.getTradeDay());

//                        System.out.println(remind.getCode());
//                        System.out.println(remind.getTradeDay());

                        // 设置临时低点
                        if (remind.getPriceMin().compareTo(lines.get(i - 1).getPriceMin()) < 0
                                && remind.getPriceMin().compareTo(lines.get(i - 2).getPriceMin()) < 0
                                && remind.getPriceMin().compareTo(lines.get(i - 3).getPriceMin()) < 0
                        ) {
                            // 当前交易日比前三个交易日都低，设置为临时低点
                            tmpStageLowPrice = remind.getPriceMin();
                            tmpStageLowDay = remind.getTradeDay();
                        }
                        // 设置临时高点
                        if (remind.getPriceMax().compareTo(lines.get(i - 1).getPriceMax()) > 0
                                && remind.getPriceMax().compareTo(lines.get(i - 2).getPriceMax()) > 0
                                && remind.getPriceMax().compareTo(lines.get(i - 3).getPriceMax()) > 0
                        ) {
                            // 当前交易日比前三个交易日都低，设置为临时低点
                            tmpStageUpPrice = remind.getPriceMax();
                            tmpStageUpDay = remind.getTradeDay();
                        }
                        // 如果临时低点存在并且在前三个交易日之前，则设置临时最低前为前低
                        // 并清除临时低点
                        if (tmpStageLowDay != null && tmpStageLowDay.compareTo(remind.getTradeDay()) < 0) {
                            pStageLowPrice = BigDecimal.valueOf(tmpStageLowPrice.doubleValue());
                            tmpStageLowPrice = null;
                            tmpStageLowDay = null;
                        }
                        // 如果临时高点存在并且在前三个交易日之前，则设置临时最高前为前高
                        // 并清除临时高点
                        if (tmpStageLowDay != null && tmpStageLowDay.compareTo(remind.getTradeDay()) < 0) {
                            pStageUpPrice = BigDecimal.valueOf(tmpStageUpPrice.doubleValue());
                            tmpStageUpPrice = null;
                            tmpStageUpDay = null;
                        }
                        // 计算阶段高点
                        // 当天最高价比前四天最高价更高
                        if (remind.getPriceMax().compareTo(lines.get(i - 1).getPriceMax()) > 0
                                && remind.getPriceMax().compareTo(lines.get(i - 2).getPriceMax()) > 0
                                && remind.getPriceMax().compareTo(lines.get(i - 3).getPriceMax()) > 0
                        ) {
                            // 如果是四天之前的交易日，当天最高价要大于后面4天的最高价
                            if (i + 3 < size
                                    && remind.getPriceMax().compareTo(lines.get(i + 1).getPriceMax()) >= 0
                                    && remind.getPriceMax().compareTo(lines.get(i + 2).getPriceMax()) >= 0
                                    && remind.getPriceMax().compareTo(lines.get(i + 3).getPriceMax()) >= 0
                            ) {
                                stockExtreme.setType('1');
                                stockExtreme.setPrice(remind.getPriceMax());
                                // 设置前高和前前高做偏移
                                if (pStageUpPrice != null) {
                                }
                                pStageUpPrice = lines.get(i).getPriceMax();
                            }
                        }

                        // 计算阶段低点
                        // 当天最高价比前四天最高价更高
                        if (remind.getPriceMin().compareTo(lines.get(i - 1).getPriceMin()) < 0
                                && remind.getPriceMin().compareTo(lines.get(i - 2).getPriceMin()) < 0
                                && remind.getPriceMin().compareTo(lines.get(i - 3).getPriceMin()) < 0
                        ) {
                            // 如果是四天之前的交易日，当天最高价要大于后面4天的最高价
                            if (i + 3 < size
                                    && remind.getPriceMin().compareTo(lines.get(i + 1).getPriceMin()) <= 0
                                    && remind.getPriceMin().compareTo(lines.get(i + 2).getPriceMin()) <= 0
                                    && remind.getPriceMin().compareTo(lines.get(i + 3).getPriceMin()) <= 0
                            ) {
                                stockExtreme.setType('2');
                                stockExtreme.setPrice(remind.getPriceMin());
                                // 设置前低和前前低做偏移
                                if (pStageLowPrice != null) {
                                }
                                pStageLowPrice = lines.get(i).getPriceMin();
                            }
                        }
                        if (stockExtreme.getType() == '1' && preFlag != 1) {
                            preFlag = 1;
                            stockExtremeMapper.insertExtreme(stockExtreme);
                        }
                        if (stockExtreme.getType() == '2' && preFlag != 2) {
                            preFlag = 2;
                            stockExtremeMapper.insertExtreme(stockExtreme);
                        }
                    }
                }
            } catch (Exception e) {
                System.out.println(info.getCode());
                e.printStackTrace();
            }
        });
    }
}
