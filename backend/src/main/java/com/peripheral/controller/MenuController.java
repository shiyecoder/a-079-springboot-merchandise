package com.peripheral.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.peripheral.common.Result;
import com.peripheral.entity.Menu;
import com.peripheral.mapper.MenuMapper;
import com.peripheral.mapper.RoleMenuMapper;
import com.peripheral.entity.RoleMenu;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 菜单管理控制器
 */
@RestController
@RequestMapping("/api/menu")
public class MenuController {

    @Autowired
    private MenuMapper menuMapper;
    @Autowired
    private RoleMenuMapper roleMenuMapper;

    /**
     * 查询所有菜单（树形结构）
     */
    @GetMapping("/tree")
    public Result<?> tree() {
        List<Menu> allMenus = menuMapper.selectList(
                new LambdaQueryWrapper<Menu>().orderByAsc(Menu::getSortOrder));
        List<Menu> tree = buildTree(allMenus, 0L);
        return Result.success(tree);
    }

    /**
     * 查询所有菜单（列表，不分页）
     */
    @GetMapping("/list")
    public Result<?> list() {
        List<Menu> menus = menuMapper.selectList(
                new LambdaQueryWrapper<Menu>().orderByAsc(Menu::getSortOrder));
        return Result.success(menus);
    }

    /**
     * 添加菜单
     */
    @PostMapping("/add")
    public Result<?> add(@RequestBody Menu menu) {
        menuMapper.insert(menu);
        return Result.success("添加成功");
    }

    /**
     * 修改菜单
     */
    @PutMapping("/update")
    public Result<?> update(@RequestBody Menu menu) {
        menuMapper.updateById(menu);
        return Result.success("修改成功");
    }

    /**
     * 删除菜单
     */
    @DeleteMapping("/delete/{id}")
    public Result<?> delete(@PathVariable Long id) {
        // 检查是否有子菜单
        Long childCount = menuMapper.selectCount(
                new LambdaQueryWrapper<Menu>().eq(Menu::getParentId, id));
        if (childCount > 0) {
            return Result.error("该菜单下有子菜单，不能删除");
        }
        menuMapper.deleteById(id);
        // 删除角色菜单关联
        roleMenuMapper.delete(new LambdaQueryWrapper<RoleMenu>().eq(RoleMenu::getMenuId, id));
        return Result.success("删除成功");
    }

    /**
     * 根据角色ID查询菜单
     */
    @GetMapping("/listByRole/{roleId}")
    public Result<?> listByRole(@PathVariable Long roleId) {
        List<Menu> menus = menuMapper.selectMenusByRoleId(roleId);
        return Result.success(menus);
    }

    /**
     * 根据用户类型查询菜单（树形结构）
     */
    @GetMapping("/myMenus")
    public Result<?> myMenus(@RequestAttribute Integer userType) {
        // userType对应roleId: 1-管理员 2-用户 3-商家
        List<Menu> menus = menuMapper.selectMenusByRoleId(Long.valueOf(userType));
        List<Menu> tree = buildTree(menus, 0L);
        return Result.success(tree);
    }

    /**
     * 构建菜单树
     */
    private List<Menu> buildTree(List<Menu> menus, Long parentId) {
        List<Menu> tree = new ArrayList<>();
        for (Menu menu : menus) {
            if (parentId.equals(menu.getParentId())) {
                menu.setChildren(buildTree(menus, menu.getId()));
                tree.add(menu);
            }
        }
        return tree;
    }
}
