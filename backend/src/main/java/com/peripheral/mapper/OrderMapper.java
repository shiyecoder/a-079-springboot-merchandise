package com.peripheral.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.peripheral.entity.Order;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface OrderMapper extends BaseMapper<Order> {

    /** 近12个月订单量统计 */
    @Select("SELECT DATE_FORMAT(create_time, '%Y-%m') as month, COUNT(*) as count, " +
            "IFNULL(SUM(order_amount),0) as amount FROM tb_order " +
            "WHERE create_time >= DATE_SUB(CURDATE(), INTERVAL 11 MONTH) " +
            "GROUP BY DATE_FORMAT(create_time, '%Y-%m') ORDER BY month")
    List<Map<String, Object>> selectOrderTrend();

    /** 销售额汇总：今日、本周、本月、总计 */
    @Select("SELECT " +
            "IFNULL(SUM(CASE WHEN DATE(create_time)=CURDATE() AND order_status>=1 THEN order_amount END),0) as todayAmount, " +
            "IFNULL(SUM(CASE WHEN YEARWEEK(create_time,1)=YEARWEEK(CURDATE(),1) AND order_status>=1 THEN order_amount END),0) as weekAmount, " +
            "IFNULL(SUM(CASE WHEN DATE_FORMAT(create_time,'%Y-%m')=DATE_FORMAT(CURDATE(),'%Y-%m') AND order_status>=1 THEN order_amount END),0) as monthAmount, " +
            "IFNULL(SUM(CASE WHEN order_status>=1 THEN order_amount END),0) as totalAmount, " +
            "COUNT(CASE WHEN DATE(create_time)=CURDATE() THEN 1 END) as todayOrder, " +
            "COUNT(CASE WHEN YEARWEEK(create_time,1)=YEARWEEK(CURDATE(),1) THEN 1 END) as weekOrder, " +
            "COUNT(CASE WHEN DATE_FORMAT(create_time,'%Y-%m')=DATE_FORMAT(CURDATE(),'%Y-%m') THEN 1 END) as monthOrder " +
            "FROM tb_order")
    Map<String, Object> selectRevenueSummary();

    /** 订单状态分布 */
    @Select("SELECT order_status as name, COUNT(*) as value FROM tb_order GROUP BY order_status")
    List<Map<String, Object>> selectOrderStatusDistribution();

    /** 商家销售排行TOP5 */
    @Select("SELECT m.shop_name as name, IFNULL(SUM(o.order_amount),0) as value " +
            "FROM tb_order o LEFT JOIN tb_merchant m ON o.merchant_id = m.id " +
            "WHERE o.order_status >= 1 GROUP BY o.merchant_id ORDER BY value DESC LIMIT 5")
    List<Map<String, Object>> selectMerchantRank();
}
