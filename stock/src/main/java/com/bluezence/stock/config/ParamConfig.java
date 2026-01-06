package com.bluezence.stock.config;

import com.bluezence.stock.constant.RedisKeyConstant;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

@Configuration
public class ParamConfig {

    @Value("${stock.mail.remind.send}")
    private Boolean stockMailRemindSend;
    @Value("${stock.mail.remind.time_quantum}")
    private String stockMailRemindTimeQuantum;

    @Autowired
    private RedisTemplate redisTemplate;

    public void setStockMailRemindSend(boolean flag) {
        ValueOperations<String, Boolean> mailRemindSend = redisTemplate.opsForValue();
        mailRemindSend.set(RedisKeyConstant.KEY_STOCK_MAIL_REMIND, flag);
    }

    public Boolean getStockMailRemindSend() {
        Boolean result = this.stockMailRemindSend;
//        ValueOperations<String, Boolean> mailRemindSend = redisTemplate.opsForValue();
//        result = mailRemindSend.get(RedisKeyConstant.KEY_STOCK_MAIL_REMIND);
//        if (result == null) {
//            mailRemindSend.set(RedisKeyConstant.KEY_STOCK_MAIL_REMIND, this.stockMailRemindSend);
//            result = this.stockMailRemindSend;
//        }
        return result;
    }

}
