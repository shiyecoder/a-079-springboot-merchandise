package com.peripheral.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.peripheral.entity.AfterSale;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface AfterSaleMapper extends BaseMapper<AfterSale> {

    @Select("<script>"
            + "SELECT a.*, o.order_no AS orderNo "
            + "FROM tb_after_sale a "
            + "LEFT JOIN tb_order o ON a.order_id = o.id "
            + "<where>"
            + "  <if test='userId != null'> AND a.user_id = #{userId}</if>"
            + "  <if test='merchantId != null'> AND a.merchant_id = #{merchantId}</if>"
            + "  <if test='status != null'> AND a.handle_status = #{status}</if>"
            + "</where>"
            + " ORDER BY a.apply_time DESC"
            + "</script>")
    Page<AfterSale> selectPageWithOrder(Page<AfterSale> page,
                                        @Param("userId") Long userId,
                                        @Param("merchantId") Long merchantId,
                                        @Param("status") Integer status);
}
