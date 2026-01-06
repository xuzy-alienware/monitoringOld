package com.bluezence.stock.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bluezence.stock.entity.StockBlock;
import org.apache.ibatis.annotations.Param;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author xuzhenyu
 * @since 2022-11-27
 */
public interface StockBlockMapper extends BaseMapper<StockBlock> {

    int insertOrUpdateBlock(@Param("block") StockBlock block, @Param("tradeDay") int tradeDay);

}
