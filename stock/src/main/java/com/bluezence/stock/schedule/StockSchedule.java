package com.bluezence.stock.schedule;

import com.bluezence.stock.constant.NumberConstant;
import com.bluezence.stock.constant.StockIndexEnum;
import com.bluezence.stock.entity.StockIndexKline;
import com.bluezence.stock.mapper.StockIndexKlineMapper;
import com.bluezence.stock.service.*;
import com.bluezence.stock.service.analyze.StageService;
import com.bluezence.stock.utils.DateUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
@EnableScheduling
public class StockSchedule {

    @Autowired
    private CollectService collectService;

    @Autowired
    private StockOpenService stockOpenService;

    @Autowired
    private StockTechnicalService stockTechnicalService;

    @Autowired
    private RemindService remindService;

    @Autowired
    private StatService statService;

    @Autowired
    private TransferService transferService;

    @Autowired
    private StockChooseService stockChooseService;


    @Autowired
    private CollectWinnerService collectWinnerService;

//    @Autowired
//    private AnalyzeRemindService analyzeRemindService;

    @Autowired
    private StageService stageService;

    @Autowired
    private SelfRemindService selfRemindService;

    @Autowired
    private StockIndexKlineMapper stockIndexKlineMapper;

    // 提醒信息即股票信息
    @Value("${stock.collect.auto_collect.remind}")
    private boolean auto_collect_remind;
    @Value("${stock.collect.auto_collect.remind_redis}")
    private boolean auto_collect_remind_redis;

    // 行业
    @Value("${stock.collect.auto_collect.business}")
    private boolean auto_collect_business;
    @Value("${stock.collect.auto_collect.business_redis}")
    private boolean auto_collect_business_redis;

    // 概念
    @Value("${stock.collect.auto_collect.concept}")
    private boolean auto_collect_concept;
    @Value("${stock.collect.auto_collect.concept_redis}")
    private boolean auto_collect_concept_redis;

    // 区域
    @Value("${stock.collect.auto_collect.region}")
    private boolean auto_collect_region;
    @Value("${stock.collect.auto_collect.region_redis}")
    private boolean auto_collect_region_redis;

    @Value("${stock.collect.auto_collect.info}")
    private boolean auto_collect_info;

    /**
     * 每10分钟更新库中记录
     */
//    @Scheduled(fixedDelay = 60000*10)
    public void remindSchedule() {
        if (auto_collect_remind && stockOpenService.isTradeTime()) {
            System.out.println("collect kline remind time:" + DateUtil.getDateCN());
            collectService.collectStockKlineRemind();
        }
    }

    // k线
//    @Scheduled(fixedDelay = 60000)
    public void remind2RedisSchedule() {
        if (auto_collect_remind_redis) {
            System.out.println("collect kline remind to redis time:" + DateUtil.getDateCN());
            collectService.collectStockInfoRemind2Redis();
        }
    }

    /**
     * 三分钟定时发送邮件
     * 改为发送钉钉
     */
//    @Scheduled(fixedDelay = 1000*60*3)
    public void remindHsb() {
        if (stockOpenService.isTradeTime() && stockOpenService.getCurrentTradeDay().equals(Integer.parseInt(DateUtil.getCurrentDateStr()))) {
            remindService.remindSend();
        }
    }

    /**
     * 三分钟定时发送邮件
     * 改为发送钉钉
     */
//    @Scheduled(fixedDelay = 1000*60*10)
    public void remindPersistent() {
        if (stockOpenService.isTradeTime() && stockOpenService.getCurrentTradeDay().equals(Integer.parseInt(DateUtil.getCurrentDateStr()))) {
            remindService.remindPersistent();
        }
    }

    /**
     * 每分钟刷新指数信息
     */
//    @Scheduled(fixedDelay = 1000*60*1)
    public void remindIndex() {
        if (stockOpenService.isTradeTime() && stockOpenService.getCurrentTradeDay().equals(Integer.parseInt(DateUtil.getCurrentDateStr()))) {
            List<StockIndexKline> list = new ArrayList<>();
            list.addAll(collectService.collectIndex(StockIndexEnum.SH, NumberConstant.ONE));
            list.addAll(collectService.collectIndex(StockIndexEnum.SZ, NumberConstant.ONE));
            list.addAll(collectService.collectIndex(StockIndexEnum.CY, NumberConstant.ONE));
            list.addAll(collectService.collectIndex(StockIndexEnum.KC, NumberConstant.ONE));
            list.addAll(collectService.collectIndex(StockIndexEnum.BZ, NumberConstant.ONE));

            for (StockIndexKline stockIndexKline : list) {
                stockIndexKlineMapper.insertOrUpdateIndex(stockIndexKline);
            }
        }
    }

    /**
     * 5分钟定时刷新技术指标
     */
//    @Scheduled(fixedDelay = 1000*60*5)
    public void refreshTech() {
        if (stockOpenService.isTradeTime() && stockOpenService.getCurrentTradeDay().equals(Integer.parseInt(DateUtil.getCurrentDateStr()))) {
            stockTechnicalService.technical(null, stockOpenService.getCurrentTradeDay());
        }
    }

    /**
     * 5分钟定时刷新指数技术指标
     */
//    @Scheduled(fixedDelay = 1000*60*5)
    public void refreshTechIndex() {
        if (stockOpenService.isTradeTime() && stockOpenService.getCurrentTradeDay().equals(Integer.parseInt(DateUtil.getCurrentDateStr()))) {
            stockTechnicalService.technicalIndex(stockOpenService.getCurrentTradeDay());
        }
    }

    // 行业
//    @Scheduled(fixedDelay = 5000)
    public void business2RedisSchedule() {
        if (auto_collect_business_redis) {
            // System.out.println("collect business to redis time:" + DateUtil.getDateCN());
            collectService.collectBusiness2Redis();
        }
    }

    // 概念
//    @Scheduled(fixedDelay = 5000)
    public void concept2RedisSchedule() {
        if (auto_collect_concept_redis) {
            // System.out.println("collect concept to redis time:" + DateUtil.getDateCN());
            collectService.collectConcept2Redis();
        }
    }

    // 地区
//    @Scheduled(fixedDelay = 5000)
    public void region2RedisSchedule() {
        if (auto_collect_region_redis) {
            System.out.println("collect region to redis time:" + DateUtil.getDateCN());
            collectService.collectStockInfoRemind2Redis();
        }
    }

    /**
     * 每天0:05采集公司
     */
//    @Scheduled(cron="0 5 0 * * ?")
    public void stockInfoSchedule() {
        if (auto_collect_info) {
            System.out.println("collect stock info time:" + DateUtil.getDateCN());
            // 采集到redis
            collectService.collectStockInfo2Redis();
            // 保存到mysql
            collectService.collectStockInfo();
            // stock_info分发到各个虚拟机
            transferService.transfer();
        }
    }

    /**
     * 每天0:05更新开盘日期
     */
//    @Scheduled(cron="0 50 0 * * ?")
    public void cacheStockOpen() {
        stockOpenService.setOpenTradeDay();
    }

    /**
     * 定时将涨停票发送到主机
     */
//    @Scheduled(cron = "00 10 17 * * ?")
    public void transferUpLimit() {
        // 如果今天是交易日则发送涨停信息
        if (stockOpenService.getCurrentTradeDay().equals(Integer.parseInt(DateUtil.getCurrentDateStr()))) {
            transferService.transferUpLimit();
            // 发送完成后更新缓存
            statService.setLimitCache();
        }
    }

    /**
     * 定时将细分行业发送到主机
     */
//    @Scheduled(cron = "00 20 17 * * ?")
    public void transferDivide() {
        if (stockOpenService.getCurrentTradeDay().equals(Integer.parseInt(DateUtil.getCurrentDateStr()))) {
            transferService.transferDivide();
            // 发送完成后更新缓存
            statService.setDivideCache();
        }
    }

    /**
     * 定时将涨停票发送到主机
     */
//    @Scheduled(cron = "00 30 22 * * ?")
    public void remindStock2mysql() {
        if (stockOpenService.getCurrentTradeDay().equals(Integer.parseInt(DateUtil.getCurrentDateStr()))) {
            stockChooseService.saveChoose(1);
        }
    }

    /**
     * 定时将涨停票发送到主机
     */
//    @Scheduled(cron = "00 00 18 * * ?")
    public void collectWinnerList() {
        if (stockOpenService.getCurrentTradeDay().equals(Integer.parseInt(DateUtil.getCurrentDateStr()))) {
            collectWinnerService.collectAllWinnerList(null, DateUtil.getCurrentDateStr2());
        }
    }

    /**
     * 定时将涨停票发送到主机
     */
//    @Scheduled(cron = "00 05 18 * * ?")
    public void collectExtreme() {
        if (stockOpenService.getCurrentTradeDay().equals(Integer.parseInt(DateUtil.getCurrentDateStr()))) {
            stageService.analyzeStage(null);
        }
    }

    /**
     * 1分钟定时发送邮件
     * 改为发送钉钉
     */
    @Scheduled(fixedDelay = 1000*60*3)
    public void remindSelf() {
        if (stockOpenService.isTradeTime() && stockOpenService.getCurrentTradeDay().equals(Integer.parseInt(DateUtil.getCurrentDateStr()))) {
            selfRemindService.remind();
        }
    }

    /**
     * 三分钟定时发送邮件
     * 改为发送钉钉
     */
//    @Scheduled(fixedDelay = 1000*60*5)
    public void remindAlarm() {
        if (stockOpenService.isTradeTime() && stockOpenService.getCurrentTradeDay().equals(Integer.parseInt(DateUtil.getCurrentDateStr()))) {
            selfRemindService.alarm();
        }
    }

    /**
     * 三分钟定时发送邮件
     * 改为发送钉钉
     */
//    @Scheduled(fixedDelay = 1000*60*4)
    public void remindAlarmIndex() {
        if (stockOpenService.isTradeTime() && stockOpenService.getCurrentTradeDay().equals(Integer.parseInt(DateUtil.getCurrentDateStr()))) {
            selfRemindService.alarmIndex();
        }
    }

    /**
     * 5分钟定时发送邮件
     * 改为发送钉钉
     */
//    @Scheduled(fixedDelay = 1000*60*5)
//    public void remindMacdReverse() {
//        if (stockOpenService.isTradeTime() && stockOpenService.getCurrentTradeDay().equals(Integer.parseInt(DateUtil.getCurrentDateStr()))) {
//            selfRemindService.macdReverse();
//        }
//    }


}
