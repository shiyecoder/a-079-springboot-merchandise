package com.peripheral.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.peripheral.common.Result;
import com.peripheral.entity.Category;
import com.peripheral.mapper.CategoryMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 商品分类控制器
 */
@RestController
@RequestMapping("/api/category")
public class CategoryController {

    @Autowired
    private CategoryMapper categoryMapper;

    /**
     * 获取分类列表（平铺）
     */
    @GetMapping("/list")
    public Result<?> list() {
        List<Category> categories = categoryMapper.selectList(
                new LambdaQueryWrapper<Category>().orderByAsc(Category::getSortOrder)
        );
        return Result.success(categories);
    }

    /**
     * 获取分类树形结构
     */
    @GetMapping("/tree")
    public Result<?> tree() {
        List<Category> all = categoryMapper.selectList(
                new LambdaQueryWrapper<Category>().orderByAsc(Category::getSortOrder)
        );
        // 构建树形结构
        List<Category> tree = buildTree(all);
        return Result.success(tree);
    }

    /**
     * 新增分类
     */
    @PostMapping("/add")
    public Result<?> add(@RequestBody Category category) {
        category.setCreateTime(new Date());
        categoryMapper.insert(category);
        return Result.success("添加成功");
    }

    /**
     * 修改分类
     */
    @PutMapping("/update")
    public Result<?> update(@RequestBody Category category) {
        categoryMapper.updateById(category);
        return Result.success("修改成功");
    }

    /**
     * 删除分类
     */
    @DeleteMapping("/delete/{id}")
    public Result<?> delete(@PathVariable Long id) {
        // 检查是否有子分类
        Long childCount = categoryMapper.selectCount(
                new LambdaQueryWrapper<Category>().eq(Category::getParentId, id)
        );
        if (childCount > 0) {
            return Result.fail("该分类下有子分类，无法删除");
        }
        categoryMapper.deleteById(id);
        return Result.success("删除成功");
    }

    /**
     * 构建分类树形结构
     */
    private List<Category> buildTree(List<Category> all) {
        List<Category> roots = all.stream()
                .filter(c -> c.getParentId() == 0)
                .collect(Collectors.toList());
        for (Category root : roots) {
            root.setChildren(getChildren(root.getId(), all));
        }
        return roots;
    }

    private List<Category> getChildren(Long parentId, List<Category> all) {
        List<Category> children = all.stream()
                .filter(c -> c.getParentId().equals(parentId))
                .collect(Collectors.toList());
        for (Category child : children) {
            child.setChildren(getChildren(child.getId(), all));
        }
        return children;
    }
}
