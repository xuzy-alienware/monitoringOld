package com.bluezence.stock.service;

import com.alibaba.fastjson.JSON;
import com.bluezence.stock.constant.RedisKeyConstant;
import com.bluezence.stock.entity.StockChoose;
import com.bluezence.stock.entity.StockKlineRemind;
import com.bluezence.stock.enums.CallBackEnums;
import com.bluezence.stock.mail.MailRequest;
import com.bluezence.stock.service.analyze.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 提示类
 */
@Service
public class RemindService {

    @Autowired
    private MorningStarService morningStarService;
    @Autowired
    private GoodFriendsService goodFriendsService;
    @Autowired
    private DawnService dawnService;
    @Autowired
    private RisingSunService risingSunService;
    @Autowired
    private CrossHeadAndFootService crossHeadAndFootService;
    @Autowired
    private AmountService amountService;
    @Autowired
    private OneCrossThreeService oneCrossThreeService;
    @Autowired
    private LowSideYangService lowSideYangService;
    @Autowired
    private StrongCallBackService strongCallBackService;
    @Autowired
    private DeHammerLineService deHammerLineService;

    @Autowired
    private RiseTwoStarService riseTwoStarService;

    @Autowired
    private ReversalService reversalService;

    @Autowired
    private ThreeYinOverRedService threeYinOverRedService;

    @Autowired
    private CollectService collectService;

    @Autowired
    private StockOpenService stockOpenService;

    @Autowired
    private DingService dingService;

    @Autowired
    private SendMailService sendMailService;

    @Autowired
    private StockBlockService stockBusinessService;

    @Autowired
    private RestTemplate restTemplate;

    @Value("${spring.mail.to}")
    private String email_to;

    @Value("${spring.mail.username}")
    private String mail_username;
    @Value("${spring.mail.password}")
    private String mail_password;

    @Value("${spring.mail.username_back}")
    private String mail_back_username;
    @Value("${spring.mail.password_back}")
    private String mail_back_password;

    @Autowired
    private SelfRemindService selfRemindService;

    @Autowired
    private RedisTemplate redisTemplate;

    public List<StockKlineRemind> getRemindFromRedis() {
        ValueOperations<String, String> value = redisTemplate.opsForValue();
        String remindString = value.get(RedisKeyConstant.KEY_STOCK_KLINE_REMIND);
        return JSON.parseArray(remindString, StockKlineRemind.class);
    }

    public void remindPersistent() {
        // 如果不是交易时间不发送提醒
        if (!stockOpenService.isTradeTime()) {
            return;
        }
//        StringBuffer sb = new StringBuffer();
//        sb = analyzeRemindService.appendPersistent(sb);
        StringBuffer sb = selfRemindService.macdReverse();
        if (sb.length() > 0) {
            MailRequest mailRequest = new MailRequest();
            mailRequest.setSendTo(email_to);
            mailRequest.setSubject("友情提醒");
            mailRequest.setText(sb.toString());
            sendMailService.setUsernameAndPassword(mail_username, mail_password);
//            sendMailService.setUsernameAndPassword(mail_back_username, mail_back_password);
            sendMailService.sendSimpleMail(mailRequest);
        }
    }

    public void remind() {
        // 如果不是交易时间不发送提醒
        if (!stockOpenService.isTradeTime()) {
            return;
        }
        collectService.collectRemind();
        // 统计
        StringBuffer sb = new StringBuffer();
        // 两点半后推持续上涨股埋伏第二天行动
//        if (DateUtil.betweenCalendar("14:40", "15:00")) {
//            sb = analyzeRemindService.appendPersistent(sb);
//        }
        // 今日涨停
        // sb = analyzeRemindService.appendUpsWithGn(sb, stockOpenService.getCurrentTradeDay());

        // 早晨十字星 已合入早晨之星
        // sb = analyzeRemindService.appendMorningCross(sb);
        // 早晨之星
        sb = morningStarService.appendMorningStar(sb);
        // 好友反攻
        sb = goodFriendsService.appendGoodFriends(sb);
        // 曙光初现
        sb = dawnService.appendDawn(sb);
        // 旭日东升
        sb = risingSunService.appendRisingSun(sb);
        // 穿头破脚
        sb = crossHeadAndFootService.appendCrossHeadAndFoot(sb);
        // 放量
        sb = amountService.appendAmount(sb, 30, 100);
        // 一阳穿三线
        sb = oneCrossThreeService.appendOneCrossThree(sb);
        // 反转
//        sb = analyzeRemindService.appendReversal(sb, true);
//        sb = analyzeRemindService.appendReversal(sb, false);
        // 强势股调整预测
        sb = strongCallBackService.appendStrongCallBack(sb, CallBackEnums.PERCENT_382);
        sb = strongCallBackService.appendStrongCallBack(sb, CallBackEnums.PERCENT_618);

        // 倒锤头线
        sb = deHammerLineService.appendDeHammerLine(sb);
        // 三阴不破阳
         sb = threeYinOverRedService.appendThreeYinOverRed(sb);
        // 上涨二颗星
         sb = riseTwoStarService.appendRiseTwoStar(sb);
        // 上涨二颗星
//        sb = analyzeRemindService.appendYangMiddle(sb);
//        sb = analyzeRemindService.appendYangBig(sb);

        // 低位并排阳线
        sb = lowSideYangService.appendLowSideYang(sb);

        // 大阳线或中阳线
        //if (DateUtil.betweenCalendar("9:25", "10:25")) {
        //    sb = analyzeRemindService.appendYangMiddle(sb);
        //}
        if (sb.length() > 0) {
            // 发送邮件
//            MailRequest mailRequest = new MailRequest();
//            mailRequest.setSendTo(email_to);
//            mailRequest.setSubject("友情提醒-" + DateUtil.getDateSimpleCN());
//            mailRequest.setText(sb.toString());
//            sendMailService.setUsernameAndPassword(mail_username, mail_password);

//            boolean is_send = false;
//            while(!is_send) {
//                try {
//                    sendMailService.sendSimpleMail(mailRequest);
//                    is_send = true;
//                } catch (Exception e) {
////                    sendMailService.setUsernameAndPassword(mail_back_username, mail_back_password);
//                    e.printStackTrace();
//                    System.out.println("send fail, then resend.");
//                }
//            }
//            dingService.dingRequest(dingService.getRocket_web_hook(), dingService.getRocket_secret(), sb.toString());
            System.out.println(sb);
        }
    }

    /**
     * 发送指标
     */
    public void remindSend() {
        // 如果不是交易时间不发送提醒
        if (!stockOpenService.isTradeTime()) {
            return;
        }
        collectService.collectRemind();

        Map<String, List<StockChoose>> result = new HashMap<>();

        // 统计
        StringBuffer sb = new StringBuffer();
        // 两点半后推持续上涨股埋伏第二天行动
//        if (DateUtil.betweenCalendar("14:40", "15:00")) {
//            sb = analyzeRemindService.appendPersistent(sb);
//        }
        // 今日涨停
        // sb = analyzeRemindService.appendUpsWithGn(sb, stockOpenService.getCurrentTradeDay());

        // 早晨十字星 已合入早晨之星
//         sb = morningStarService.appendMorningCross(sb);
        // 早晨之星
        sb = morningStarService.appendMorningStar(sb);
        result.put("早晨之星", morningStarService.analyzeMorningStar(null, 1, false));
        // 好友反攻
        sb = goodFriendsService.appendGoodFriends(sb);
        // 曙光初现
        sb = dawnService.appendDawn(sb);
        // 旭日东升
        sb = risingSunService.appendRisingSun(sb);
        // 穿头破脚
        sb = crossHeadAndFootService.appendCrossHeadAndFoot(sb);
        // 放量
        sb = amountService.appendAmount(sb, 30, 100);
        // 一阳穿三线
        sb = oneCrossThreeService.appendOneCrossThree(sb);
        // 反转
//        sb = reversalService.appendReversal(sb, true);
        sb = reversalService.appendReversal(sb, false);
        // 强势股调整预测
        sb = strongCallBackService.appendStrongCallBack(sb, CallBackEnums.PERCENT_382);
        sb = strongCallBackService.appendStrongCallBack(sb, CallBackEnums.PERCENT_618);

        // 倒锤头线
        sb = deHammerLineService.appendDeHammerLine(sb);
        // 三阴不破阳
        sb = threeYinOverRedService.appendThreeYinOverRed(sb);
        // 上涨二颗星
        sb = riseTwoStarService.appendRiseTwoStar(sb);
        // 上涨二颗星
//        sb = analyzeRemindService.appendYangMiddle(sb);
//        sb = analyzeRemindService.appendYangBig(sb);

        // 低位并排阳线
        sb = lowSideYangService.appendLowSideYang(sb);

        // 大阳线或中阳线
        //if (DateUtil.betweenCalendar("9:25", "10:25")) {
        //    sb = analyzeRemindService.appendYangMiddle(sb);
        //}
        if (sb.length() > 0) {
            // 发送邮件
//            MailRequest mailRequest = new MailRequest();
//            mailRequest.setSendTo(email_to);
//            mailRequest.setSubject("友情提醒-" + DateUtil.getDateSimpleCN());
//            mailRequest.setText(sb.toString());
//            sendMailService.setUsernameAndPassword(mail_username, mail_password);

//            boolean is_send = false;
//            while(!is_send) {
//                try {
//                    sendMailService.sendSimpleMail(mailRequest);
//                    is_send = true;
//                } catch (Exception e) {
////                    sendMailService.setUsernameAndPassword(mail_back_username, mail_back_password);
//                    e.printStackTrace();
//                    System.out.println("send fail, then resend.");
//                }
//            }
//            dingService.dingRequest(dingService.getRocket_web_hook(), dingService.getRocket_secret(), sb.toString());
            System.out.println(sb);

            // 创建请求体数据
            Map<String, String> requestBody = new HashMap<>();
            requestBody.put("metrics", sb.toString());

            // 设置请求头和内容类型为application/x-www-form-urlencoded或application/json，取决于你的需求
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON_UTF8); // 或者MediaType.APPLICATION_JSON
            HttpEntity<Map<String, String>> requestEntity = new HttpEntity<>(requestBody, headers);
            restTemplate.postForEntity("http://8.136.231.226:8099/setMetrics", requestEntity, String.class);
        }
    }

    public void remindSend2() {
        // 创建请求体数据
        Map<String, String> requestBody = new HashMap<>();
        requestBody.put("metrics", "sb");

        // 设置请求头和内容类型为application/x-www-form-urlencoded或application/json，取决于你的需求
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON_UTF8); // 或者MediaType.APPLICATION_JSON
        HttpEntity<Map<String, String>> requestEntity = new HttpEntity<>(requestBody, headers);
        restTemplate.postForEntity("http://8.136.231.226:8099/setMetrics", requestEntity, Void.class);

        System.out.println(1);
    }
}
