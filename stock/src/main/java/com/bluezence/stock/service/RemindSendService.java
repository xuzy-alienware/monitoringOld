package com.bluezence.stock.service;

import com.bluezence.stock.entity.StockChoose;
import com.bluezence.stock.entity.StockRemind;
import com.bluezence.stock.enums.RemindType;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Service
public class RemindSendService {

//    @Autowired
//    private RestTemplate restTemplate;

//    @Autowired
//    private AnalyzeRemindService analyzeRemindService;

    private String sql = "insert into stock_remind(`code`,`name`,`trade_day`,`price_close`,`increase_percent`,`increase_speed`,`macd`,`trend`,`type`,`type_name`) values ('%s','%s',%s,%s,%s,%s,'%s','%s',%s,'%s'); \n";

    public void sendRemind(int days) {
//        System.out.println(new Date());
//        List<StockChoose> morningStar = analyzeRemindService.analyzeMorningStar(null,  days, false);
//        List<StockRemind> morningStarRemind = transfer(morningStar, RemindType.MorningStar);
//         //restTemplate.postForEntity(URI.create("http://localhost:8090/saveRemind"), morningStarRemind, String.class);
//
//        System.out.println(new Date());
//        List<StockChoose> morningStarTwo = analyzeRemindService.analyzeMorningStarTwo(null,  days, false);
//        List<StockRemind> morningStarTwoRemind = transfer(morningStarTwo, RemindType.MorningStarTwo);
//         //restTemplate.postForEntity(URI.create("http://localhost:8090/saveRemind"), morningStarTwoRemind, String.class);
//
//        System.out.println(new Date());
//        List<StockChoose> darn = analyzeRemindService.analyzeDawn(null,  days, false);
//        List<StockRemind> darnRemind = transfer(darn, RemindType.Dawn);
//         //restTemplate.postForEntity(URI.create("http://localhost:8090/saveRemind"), darnRemind, String.class);
//
//        System.out.println(new Date());
//        List<StockChoose> risingSun = analyzeRemindService.analyzeRisingSun(null,  days, false);
//        List<StockRemind> risingSunRemind = transfer(risingSun, RemindType.RisingSun);
//         //restTemplate.postForEntity(URI.create("http://localhost:8090/saveRemind"), risingSunRemind, String.class);
//
//        System.out.println(new Date());
//        List<StockChoose> goodFriend = analyzeRemindService.analyzeGoodFriends(null,  days);
//        List<StockRemind> goodFriendRemind = transfer(goodFriend, RemindType.GoodFriends);
//         //restTemplate.postForEntity(URI.create("http://localhost:8090/saveRemind"), goodFriendRemind, String.class);
//
//        System.out.println(new Date());
//        List<StockChoose> crossHeadAndFoot = analyzeRemindService.analyzeCrossHeadAndFoot(null,  days, false);
//        List<StockRemind> crossHeadAndFootRemind = transfer(crossHeadAndFoot, RemindType.CrossHeadAndFoot);
//         //restTemplate.postForEntity(URI.create("http://localhost:8090/saveRemind"), crossHeadAndFootRemind, String.class);
//
//        System.out.println(new Date());
//        List<StockChoose> plierBottom = analyzeRemindService.analyzePlierBottom(null,  days);
//        List<StockRemind> plierBottomRemind = transfer(plierBottom, RemindType.PlierBottom);
//         //restTemplate.postForEntity(URI.create("http://localhost:8090/saveRemind"), plierBottomRemind, String.class);
//
//        System.out.println(new Date());
//        List<StockChoose> towerBottom = analyzeRemindService.analyzeTowerBottom(null,  days);
//        List<StockRemind> towerBottomRemind = transfer(towerBottom, RemindType.TowerBottom);
//         //restTemplate.postForEntity(URI.create("http://localhost:8090/saveRemind"), towerBottomRemind, String.class);
//
//        System.out.println(new Date());
//        List<StockChoose> cycleBottom = analyzeRemindService.analyzeCycleBottom(null,  days);
//        List<StockRemind> cycleBottomRemind = transfer(cycleBottom, RemindType.CycleBottom);
//         //restTemplate.postForEntity(URI.create("http://localhost:8090/saveRemind"), cycleBottomRemind, String.class);
//
//        System.out.println(new Date());
//        List<StockChoose> lowSideYang = analyzeRemindService.analyzeLowSideYang(null,  days);
//        List<StockRemind> lowSideYangRemind = transfer(lowSideYang, RemindType.LowSideYang);
//         //restTemplate.postForEntity(URI.create("http://localhost:8090/saveRemind"), lowSideYangRemind, String.class);
//
//        System.out.println(new Date());
//        List<StockChoose> lowFiveYang = analyzeRemindService.analyzeLowFiveYang(null,  days);
//        List<StockRemind> lowFiveYangRemind = transfer(lowFiveYang, RemindType.LowFiveYang);
//         //restTemplate.postForEntity(URI.create("http://localhost:8090/saveRemind"), lowFiveYangRemind, String.class);
//
//        System.out.println(new Date());
//        List<StockChoose> threeRedSoldiers = analyzeRemindService.analyzeThreeRedSoldiers(null,  days);
//        List<StockRemind> threeRedSoldiersRemind = transfer(threeRedSoldiers, RemindType.RedBlackRed);
//         //restTemplate.postForEntity(URI.create("http://localhost:8090/saveRemind"), threeRedSoldiersRemind, String.class);
//
//        System.out.println(new Date());
//        List<StockChoose> riseTwoStar = analyzeRemindService.analyzeRiseTwoStar(null,  days);
//        List<StockRemind> riseTwoStarRemind = transfer(riseTwoStar, RemindType.RiseTwoStar);
//         //restTemplate.postForEntity(URI.create("http://localhost:8090/saveRemind"), riseTwoStarRemind, String.class);
//
//        System.out.println(new Date());
//        List<StockChoose> riseThreeStar = analyzeRemindService.analyzeRiseThreeStar(null,  days);
//        List<StockRemind> riseThreeStarRemind = transfer(riseThreeStar, RemindType.RiseThreeStar);
//         //restTemplate.postForEntity(URI.create("http://localhost:8090/saveRemind"), riseThreeStarRemind, String.class);
//
//        System.out.println(new Date());
//        List<StockChoose> redBlackRed = analyzeRemindService.analyzeRedBlackRed(null,  days);
//        List<StockRemind> redBlackRedRemind = transfer(redBlackRed, RemindType.RedBlackRed);
//         //restTemplate.postForEntity(URI.create("http://localhost:8090/saveRemind"), redBlackRedRemind, String.class);
//
//        System.out.println(new Date());
//        List<StockChoose> persistent = analyzeRemindService.analyzePersistent(null,  days);
//        List<StockRemind> persistentRemind = transfer(persistent, RemindType.Persistent);
//         //restTemplate.postForEntity(URI.create("http://localhost:8090/saveRemind"), persistentRemind, String.class);
//
//        List<StockChoose> amount = analyzeRemindService.analyzeAmount(null, null, 30,  100);
//        List<StockRemind> amountRemind = transfer(amount, RemindType.Amount);
//         //restTemplate.postForEntity(URI.create("http://localhost:8090/saveRemind"), amountRemind, String.class);
//
//        System.out.println(new Date());
//        List<StockChoose> oneCrossThree = analyzeRemindService.analyzeOneCrossThree(null,  days, null);
//        List<StockRemind> oneCrossThreeRemind = transfer(oneCrossThree, RemindType.OneCrossThree);
//         //restTemplate.postForEntity(URI.create("http://localhost:8090/saveRemind"), oneCrossThreeRemind, String.class);
    }

    private List<StockRemind> transfer(List<StockChoose> choose, RemindType remindType) {
        List<StockRemind> reminds = new ArrayList<>();
        try{
            FileWriter writer = new FileWriter("X:\\stock\\sql.txt", true);
            choose.forEach(item -> {
                StockRemind remind = new StockRemind();
                BeanUtils.copyProperties(item, remind);
                remind.setType(remindType.getType());
                remind.setTypeName(remindType.getName());
//            reminds.add(remind);
                try {
                    writer.write(String.format(sql, remind.getCode(), remind.getName(), remind.getTradeDay(),
                            remind.getPriceClose(), remind.getIncreasePercent(), remind.getIncreaseSpeed(), remind.getMacd(),
                            remind.getTrend(), remind.getType(), remind.getTypeName()));
                } catch (IOException e) {
                    System.out.println(1);
                }
            });
            writer.close();
        } catch (Exception ex) {
            System.out.println(1);
        }
        return reminds;
    }
}
