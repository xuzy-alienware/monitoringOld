package com.bluezence.stock.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bluezence.stock.entity.StockKline;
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
public interface StockKlineMapper extends BaseMapper<StockKline> {

    int batchInsert(@Param("klines") List<StockKline> klines);

    int insertOrUpdateRemind(@Param("kline") StockKline kline);

    List<StockKline> selectByCodeAndLimitDays(@Param("code") String code, @Param("days") int days);

    List<StockKline> selectRemindByCodeAndLimitDays(@Param("code") String code, @Param("days") int days,
                                                    @Param("today") int today);

    List<StockKline> queryListByCodeDesc(@Param("code") String code);

}
