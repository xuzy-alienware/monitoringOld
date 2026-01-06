package com.bluezence.stock.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bluezence.stock.entity.StockTrends;
import org.apache.ibatis.annotations.Param;

public interface StockCurrentMapper extends BaseMapper<StockTrends> {

    int insertOrUpdateCurrent(@Param("current") StockTrends current);

}
