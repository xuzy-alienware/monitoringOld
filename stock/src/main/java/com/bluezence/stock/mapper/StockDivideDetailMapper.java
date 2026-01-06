package com.bluezence.stock.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bluezence.stock.entity.StockDivideDetail;
import com.bluezence.stock.entity.StockKlineRemind;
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
public interface StockDivideDetailMapper extends BaseMapper<StockDivideDetail> {

    void batchInsert(@Param("bkcode") String bkCode, @Param("divides") List<StockDivideDetail> divides);

    int insertOrUpdateStockDivideDetail(@Param("bkcode") String bkCode, @Param("divide") StockDivideDetail divide);

    List<StockDivideDetail> queryAll();

    List<Map<String, String>> queryDetailResult(@Param("ups") List<StockKlineRemind> ups);

}
