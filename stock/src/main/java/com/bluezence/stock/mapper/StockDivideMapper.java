package com.bluezence.stock.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bluezence.stock.entity.StockDivide;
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
public interface StockDivideMapper extends BaseMapper<StockDivide> {

    int insertOrUpdateStockDivide(@Param("divide") StockDivide divide);

    int updateStockDivideCounts(@Param("code") String code, @Param("counts") int counts);

    List<StockDivide> queryAll();

}
