package com.bluezence.stock.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bluezence.stock.entity.StockTechnical;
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
public interface StockTechnicalMapper extends BaseMapper<StockTechnical> {

    int insertOrUpdateTechnicalIndex(@Param("technical") StockTechnical stockTechnicalIndex);

    List<StockTechnical> selectRemindByCodeAndLimitDays(@Param("code") String code, @Param("days") int days,
                                                        @Param("today") int today);

    List<StockTechnical> queryStockTechnicalIndexes(@Param("code") String code, @Param("days") int days);

    List<StockTechnical> queryListByCodeWithOrder(@Param("code") String code);
    List<StockTechnical> queryListByCodeWithOrderDesc(@Param("code") String code);

    StockTechnical queryByCodeAndDay(@Param("code") String code, @Param("tradeDay") Integer tradeDay);
}
