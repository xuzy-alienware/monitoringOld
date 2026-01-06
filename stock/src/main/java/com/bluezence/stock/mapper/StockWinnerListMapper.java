package com.bluezence.stock.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bluezence.stock.entity.StockWinnerList;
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
public interface StockWinnerListMapper extends BaseMapper<StockWinnerList> {

    int insertOrUpdateWinnerList(StockWinnerList stockWinnerList);

    List<StockWinnerList> queryByCodeAndDays(@Param("code") String code,
                                             @Param("min") Integer min,
                                             @Param("max") Integer max);
}
