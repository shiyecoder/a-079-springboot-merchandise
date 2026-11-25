package com.peripheral.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.peripheral.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

/**
 * 用户Mapper接口
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {

    /** 用户类型分布统计 */
    @Select("SELECT user_type as type, COUNT(*) as count FROM sys_user GROUP BY user_type")
    List<Map<String, Object>> selectUserTypeDistribution();

    /** 用户状态统计 */
    @Select("SELECT " +
            "COUNT(*) as total, " +
            "COUNT(CASE WHEN status=0 THEN 1 END) as activeCount, " +
            "COUNT(CASE WHEN status=1 THEN 1 END) as disabledCount, " +
            "COUNT(CASE WHEN DATE(create_time)=CURDATE() THEN 1 END) as todayCount, " +
            "COUNT(CASE WHEN YEARWEEK(create_time,1)=YEARWEEK(CURDATE(),1) THEN 1 END) as weekCount, " +
            "COUNT(CASE WHEN DATE_FORMAT(create_time,'%Y-%m')=DATE_FORMAT(CURDATE(),'%Y-%m') THEN 1 END) as monthCount " +
            "FROM sys_user")
    Map<String, Object> selectUserStats();
}
