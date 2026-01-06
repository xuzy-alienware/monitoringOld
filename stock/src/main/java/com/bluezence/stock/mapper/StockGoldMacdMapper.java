package com.bluezence.stock.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bluezence.stock.entity.StockGoldMacd;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author xuzhenyu
 * @since 2022-11-27
 */
public interface StockGoldMacdMapper extends BaseMapper<StockGoldMacd> {

    int insertOrUpdate(StockGoldMacd StockGoldMacd);

}
