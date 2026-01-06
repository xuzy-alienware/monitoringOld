package com.bluezence.stock.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bluezence.stock.entity.StockExtreme;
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
public interface StockExtremeMapper extends BaseMapper<StockExtreme> {

    int insertExtreme(StockExtreme stockExtreme);

    StockExtreme queryRecentBottom(@Param("code") String code, @Param("tradeDay") Integer tradeDay);

    List<StockExtreme> queryRecentExtremeLimit(@Param("code") String code, @Param("tradeDay") Integer tradeDay, @Param(
            "limit") int limit);

}
