package com.peripheral.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.peripheral.entity.Menu;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import java.util.List;

@Mapper
public interface MenuMapper extends BaseMapper<Menu> {
    /** 根据角色ID查询菜单列表 */
    @Select("SELECT m.* FROM sys_menu m INNER JOIN sys_role_menu rm ON m.id = rm.menu_id WHERE rm.role_id = #{roleId} AND m.status = 0 ORDER BY m.sort_order")
    List<Menu> selectMenusByRoleId(@Param("roleId") Long roleId);
}
