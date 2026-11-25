package com.peripheral.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.peripheral.entity.Goods;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;
import java.util.Map;

@Mapper
public interface GoodsMapper extends BaseMapper<Goods> {
    /** 乐观锁扣减库存（防超卖） */
    @Update("UPDATE tb_goods SET stock = stock - #{num}, sales = sales + #{num} WHERE id = #{goodsId} AND stock >= #{num}")
    int reduceStock(@Param("goodsId") Long goodsId, @Param("num") Integer num);

    /** 商品分类分布 */
    @Select("SELECT c.category_name as name, COUNT(g.id) as value FROM tb_goods g " +
            "LEFT JOIN tb_category c ON g.category_id = c.id GROUP BY g.category_id ORDER BY value DESC")
    List<Map<String, Object>> selectCategoryDistribution();

    /** 热门商品排行TOP10 */
    @Select("SELECT goods_name as name, sales as value FROM tb_goods ORDER BY sales DESC LIMIT 10")
    List<Map<String, Object>> selectHotGoods();
}
