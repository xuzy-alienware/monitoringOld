package com.bluezence.stock.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bluezence.stock.entity.StockChoose;
import org.apache.ibatis.annotations.Param;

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
public interface StockChooseMapper extends BaseMapper<StockChoose> {

    int insertOrUpdateStockChoose(@Param("choose") StockChoose stockChoose);

    List<Map<String, Object>> queryChooseByDays(@Param("days") int days);

//    List<StockTechnicalIndex> queryStockTechnicalIndexes(@Param("code") String code, @Param("days") int days);

}
