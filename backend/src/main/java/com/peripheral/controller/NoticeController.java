package com.peripheral.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.peripheral.common.Result;
import com.peripheral.entity.Notice;
import com.peripheral.mapper.NoticeMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 公告控制器
 */
@RestController
@RequestMapping("/api/notice")
public class NoticeController {

    @Autowired
    private NoticeMapper noticeMapper;

    /**
     * 分页查询公告列表
     */
    @GetMapping("/list")
    public Result<?> list(@RequestParam(defaultValue = "1") Integer page,
                          @RequestParam(defaultValue = "10") Integer size,
                          @RequestParam(required = false) String title) {
        LambdaQueryWrapper<Notice> wrapper = new LambdaQueryWrapper<Notice>()
                .like(title != null, Notice::getTitle, title)
                .orderByDesc(Notice::getCreateTime);
        return Result.success(noticeMapper.selectPage(new Page<>(page, size), wrapper));
    }

    /**
     * 查询公告详情
     */
    @GetMapping("/detail/{id}")
    public Result<?> detail(@PathVariable Long id) {
        return Result.success(noticeMapper.selectById(id));
    }

    /**
     * 添加公告（管理员）
     */
    @PostMapping("/add")
    public Result<?> add(@RequestBody Notice notice) {
        noticeMapper.insert(notice);
        return Result.success("添加成功");
    }

    /**
     * 修改公告（管理员）
     */
    @PutMapping("/update")
    public Result<?> update(@RequestBody Notice notice) {
        noticeMapper.updateById(notice);
        return Result.success("修改成功");
    }

    /**
     * 删除公告（管理员）
     */
    @DeleteMapping("/delete/{id}")
    public Result<?> delete(@PathVariable Long id) {
        noticeMapper.deleteById(id);
        return Result.success("删除成功");
    }
}
