package com.bluezence.stock.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bluezence.stock.entity.StockBlock;
import org.apache.ibatis.annotations.Param;

import java.util.HashMap;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author xuzhenyu
 * @since 2022-11-27
 */
public interface StockBlockDetailMapper extends BaseMapper<StockBlock> {

    int insertOrUpdateBlockDetail(@Param("detail") HashMap detail, @Param("bkcode") String bkcode);

}
