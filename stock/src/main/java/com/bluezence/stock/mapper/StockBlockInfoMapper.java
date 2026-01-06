package com.bluezence.stock.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bluezence.stock.entity.StockBlock;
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
public interface StockBlockInfoMapper extends BaseMapper<StockBlock> {

    List<StockBlock> queryAll();

    int insertOrUpdateBlockInfo(@Param("block") StockBlock block, @Param("type") int type);

}
