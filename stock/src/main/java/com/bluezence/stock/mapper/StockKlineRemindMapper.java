package com.bluezence.stock.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bluezence.stock.entity.StockKlineRemind;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 * Mapper 接口
 * </p>
 *
 * @author xuzhenyu
 * @since 2022-11-27
 */
public interface StockKlineRemindMapper extends BaseMapper<StockKlineRemind> {

    int insertOrUpdateRemind(@Param("kline") StockKlineRemind kline);

    List<StockKlineRemind> selectByCodeAndLimitDays(@Param("code") String code, @Param("days") int days);

    List<StockKlineRemind> queryByTradeDay(@Param("tradeDays") List<Integer> tradeDays);

    List<StockKlineRemind> selectRemindByCodeAndLimitDays(@Param("code") String code, @Param("days") int days,
                                                          @Param("today") int today);

    /**
     * 查询出code所有的K线并按交易日升序排列
     *
     * @param code code
     * @return List<StockKlineRemind>
     */
    List<StockKlineRemind> queryListByCodeWithOrder(@Param("code") String code);

    /**
     * 查询出code所有的K线并按交易日升序排列
     *
     * @param code code
     * @return List<StockKlineRemind>
     */
    StockKlineRemind queryByKey(@Param("code") String code, @Param("tradeDay") Integer tradeDay);

    /**
     * 查询出code所有的K线并按交易日升序排列
     *
     * @param code code
     * @return List<StockKlineRemind>
     */
    List<StockKlineRemind> queryByInterval(@Param("code") String code, @Param("dayFrom") Integer dayFrom, @Param(
            "dayTo") Integer dayTo);

    List<StockKlineRemind> queryListByCodeDesc(@Param("code") String code);

}
