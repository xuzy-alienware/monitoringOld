package com.bluezence.stock.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.bluezence.stock.entity.StockKline;
import com.bluezence.stock.mapper.StockKlineMapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author xuzhenyu
 * @since 2022-11-27
 */
@Service
public class StockKlineService extends ServiceImpl<StockKlineMapper, StockKline> {

    @Autowired
    private StockKlineMapper stockKlineMapper;

    public List<StockKline> getStockKline(String code) {
        QueryWrapper<StockKline> queryWrapper = new QueryWrapper();
        queryWrapper.eq("code", code);
        return stockKlineMapper.selectList(queryWrapper);
    }
}
