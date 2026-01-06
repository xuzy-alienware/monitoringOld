package com.bluezence.stock.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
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
public interface StockStatMapper extends BaseMapper {

    int insertStockStat(@Param("day1") int day1, @Param("day2") int day2, @Param("day3") int day3,
                        @Param("day4") int day4);

    List<Map<String, Object>> queryStatOne(@Param("day1") int day1, @Param("day2") int day2, @Param("day3") int day3,
                                           @Param("day4") int day4);

}
