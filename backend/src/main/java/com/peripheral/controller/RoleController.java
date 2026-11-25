package com.peripheral.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.peripheral.common.Result;
import com.peripheral.entity.Role;
import com.peripheral.entity.RoleMenu;
import com.peripheral.mapper.RoleMapper;
import com.peripheral.mapper.RoleMenuMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 角色管理控制器
 */
@RestController
@RequestMapping("/api/role")
public class RoleController {

    @Autowired
    private RoleMapper roleMapper;
    @Autowired
    private RoleMenuMapper roleMenuMapper;

    /**
     * 分页查询角色列表
     */
    @GetMapping("/list")
    public Result<?> list(@RequestParam(defaultValue = "1") Integer page,
                          @RequestParam(defaultValue = "10") Integer size,
                          @RequestParam(required = false) String roleName) {
        LambdaQueryWrapper<Role> wrapper = new LambdaQueryWrapper<Role>()
                .like(roleName != null, Role::getRoleName, roleName)
                .orderByAsc(Role::getId);
        return Result.success(roleMapper.selectPage(new Page<>(page, size), wrapper));
    }

    /**
     * 查询所有角色
     */
    @GetMapping("/listAll")
    public Result<?> listAll() {
        return Result.success(roleMapper.selectList(null));
    }

    /**
     * 添加角色
     */
    @PostMapping("/add")
    public Result<?> add(@RequestBody Role role) {
        roleMapper.insert(role);
        return Result.success("添加成功");
    }

    /**
     * 修改角色
     */
    @PutMapping("/update")
    public Result<?> update(@RequestBody Role role) {
        roleMapper.updateById(role);
        return Result.success("修改成功");
    }

    /**
     * 删除角色
     */
    @DeleteMapping("/delete/{id}")
    public Result<?> delete(@PathVariable Long id) {
        roleMapper.deleteById(id);
        roleMenuMapper.delete(new LambdaQueryWrapper<RoleMenu>().eq(RoleMenu::getRoleId, id));
        return Result.success("删除成功");
    }

    /**
     * 分配菜单给角色
     */
    @PostMapping("/assignMenus")
    public Result<?> assignMenus(@RequestParam Long roleId, @RequestBody List<Long> menuIds) {
        // 先删除旧的关联
        roleMenuMapper.delete(new LambdaQueryWrapper<RoleMenu>().eq(RoleMenu::getRoleId, roleId));
        // 再插入新的关联
        for (Long menuId : menuIds) {
            RoleMenu roleMenu = new RoleMenu();
            roleMenu.setRoleId(roleId);
            roleMenu.setMenuId(menuId);
            roleMenuMapper.insert(roleMenu);
        }
        return Result.success("分配成功");
    }

    /**
     * 查询角色拥有的菜单ID列表
     */
    @GetMapping("/menuIds/{roleId}")
    public Result<?> menuIds(@PathVariable Long roleId) {
        List<RoleMenu> roleMenus = roleMenuMapper.selectList(
                new LambdaQueryWrapper<RoleMenu>().eq(RoleMenu::getRoleId, roleId));
        List<Long> menuIds = roleMenus.stream()
                .map(RoleMenu::getMenuId)
                .collect(Collectors.toList());
        return Result.success(menuIds);
    }
}
