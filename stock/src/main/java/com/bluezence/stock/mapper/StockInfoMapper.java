package com.bluezence.stock.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bluezence.stock.entity.StockInfo;

import java.util.List;
import java.util.Map;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author xuzhenyu
 * @since 2022-11-27
 */
public interface StockInfoMapper extends BaseMapper<StockInfo> {
    List<StockInfo> selectAll();

    int updateByCode(StockInfo stockInfo);

    List<Map<String, Object>> latestStockCollect();

    List<Map<String, Object>> latestStockRemindCollect();
}
