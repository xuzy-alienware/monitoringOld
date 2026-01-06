package com.bluezence.stock.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bluezence.stock.entity.StockIndexKline;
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
public interface StockIndexKlineMapper extends BaseMapper<StockIndexKline> {

    void batchInsert(List<StockIndexKline> list);

    List<StockIndexKline> queryListByCodeDesc(String code);

    int insertOrUpdateIndex(@Param("kline") StockIndexKline kline);

    StockIndexKline queryByKey(@Param("code") String code, @Param("tradeDay") Integer tradeDay);

}
