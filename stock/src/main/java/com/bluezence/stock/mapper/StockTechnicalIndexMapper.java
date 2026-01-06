package com.bluezence.stock.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bluezence.stock.entity.StockTechnicalIndex;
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
public interface StockTechnicalIndexMapper extends BaseMapper<StockTechnicalIndex> {

    int insertOrUpdateTechnicalIndex(@Param("technical") StockTechnicalIndex stockTechnicalIndex);

    List<StockTechnicalIndex> selectRemindByCodeAndLimitDays(@Param("code") String code, @Param("days") int days,
                                                             @Param("today") int today);

    List<StockTechnicalIndex> queryStockTechnicalIndexes(@Param("code") String code, @Param("days") int days);

    List<StockTechnicalIndex> queryListByCodeWithOrder(@Param("code") String code);
    List<StockTechnicalIndex> queryListByCodeWithOrderDesc(@Param("code") String code);

    StockTechnicalIndex queryByCodeAndDay(@Param("code") String code, @Param("tradeDay") Integer tradeDay);
}
