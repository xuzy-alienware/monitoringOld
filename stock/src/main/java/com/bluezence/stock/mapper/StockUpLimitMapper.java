package com.bluezence.stock.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bluezence.stock.entity.StockUpLimit;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author xuzhenyu
 * @since 2022-11-27
 */
public interface StockUpLimitMapper extends BaseMapper<StockUpLimit> {

    int insertOrUpdateUpLimit(@Param("upLimit") StockUpLimit upLimit);

    StockUpLimit queryStockUpLimit(@Param("tradeDay") int tradeDay, @Param("code") String code);

    List<StockUpLimit> queryStockUpLimits(@Param("tradeDay") int tradeDay);

    int updateLimitRepair(@Param("upLimit") StockUpLimit stockUpLimit);

}
