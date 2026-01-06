package com.bluezence.stock.service;

import com.alibaba.fastjson2.JSON;
import com.bluezence.stock.constant.RedisKeyConstant;
import com.bluezence.stock.entity.StockInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author xuzhenyu
 * @since 2022-11-27
 */
@Service
public class StockInfoService {

    @Autowired
    private RedisTemplate redisTemplate;

    public List<StockInfo> getStockInfos(String code) {
        ValueOperations<String, String> value = redisTemplate.opsForValue();
        String infoString = value.get(RedisKeyConstant.KEY_STOCK_INFO);
        List<StockInfo> infos = JSON.parseArray(infoString, StockInfo.class);
        if (!StringUtils.isEmpty(code)) {
            infos = infos.stream().filter(info -> info.getCode().equals(code)).collect(Collectors.toList());
        }
        return infos;
    }


}
