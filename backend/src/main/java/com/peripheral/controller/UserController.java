package com.peripheral.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.peripheral.common.Result;
import com.peripheral.entity.User;
import com.peripheral.entity.Merchant;
import com.peripheral.mapper.UserMapper;
import com.peripheral.mapper.MerchantMapper;
import com.peripheral.util.Md5Util;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.Date;

/**
 * 用户管理控制器（管理员使用）
 */
@RestController
@RequestMapping("/api/user")
public class UserController {

    @Autowired
    private UserMapper userMapper;
    @Autowired
    private MerchantMapper merchantMapper;

    /**
     * 分页查询用户列表
     * @param page 页码
     * @param size 每页条数
     * @param keyword 搜索关键词（用户名/昵称）
     * @param userType 用户类型筛选
     */
    @GetMapping("/list")
    public Result<?> list(@RequestParam(defaultValue = "1") Integer page,
                          @RequestParam(defaultValue = "10") Integer size,
                          @RequestParam(required = false) String keyword,
                          @RequestParam(required = false) Integer userType,
                          @RequestParam(required = false) Integer status) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        // 关键词模糊搜索
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(User::getUsername, keyword)
                    .or().like(User::getNickname, keyword)
                    .or().like(User::getPhone, keyword));
        }
        // 用户类型筛选
        if (userType != null) {
            wrapper.eq(User::getUserType, userType);
        }
        // 状态筛选
        if (status != null) {
            wrapper.eq(User::getStatus, status);
        }
        wrapper.orderByDesc(User::getCreateTime);

        Page<User> result = userMapper.selectPage(new Page<>(page, size), wrapper);
        // 隐藏密码
        result.getRecords().forEach(u -> u.setPassword(null));
        return Result.success(result);
    }

    /**
     * 修改用户状态（启用/禁用）
     */
    @PutMapping("/status/{id}")
    public Result<?> updateStatus(@PathVariable Long id, @RequestBody User user) {
        User update = new User();
        update.setId(id);
        update.setStatus(user.getStatus());
        userMapper.updateById(update);
        return Result.success("操作成功");
    }

    /**
     * 重置用户密码为123456
     */
    @PutMapping("/resetPwd/{id}")
    public Result<?> resetPassword(@PathVariable Long id) {
        User update = new User();
        update.setId(id);
        update.setPassword(Md5Util.encrypt("123456"));
        userMapper.updateById(update);
        return Result.success("密码已重置为123456");
    }

    /**
     * 查询用户详情
     */
    @GetMapping("/detail/{id}")
    public Result<?> detail(@PathVariable Long id) {
        User user = userMapper.selectById(id);
        if (user == null) {
            return Result.fail("用户不存在");
        }
        user.setPassword(null);
        if (user.getUserType() == 3) {
            Merchant merchant = merchantMapper.selectOne(
                    new LambdaQueryWrapper<Merchant>().eq(Merchant::getUserId, id)
            );
            user.setMerchantInfo(merchant);
        }
        return Result.success(user);
    }

    /**
     * 管理员编辑用户信息
     */
    @PutMapping("/update/{id}")
    public Result<?> update(@PathVariable Long id, @RequestBody User user) {
        User existing = userMapper.selectById(id);
        if (existing == null) {
            return Result.fail("用户不存在");
        }
        User update = new User();
        update.setId(id);
        update.setNickname(user.getNickname());
        update.setPhone(user.getPhone());
        update.setEmail(user.getEmail());
        update.setAvatar(user.getAvatar());
        update.setUserType(user.getUserType());
        userMapper.updateById(update);
        return Result.success("更新成功");
    }

    /**
     * 管理员删除用户
     */
    @DeleteMapping("/delete/{id}")
    public Result<?> delete(@PathVariable Long id) {
        User existing = userMapper.selectById(id);
        if (existing == null) {
            return Result.fail("用户不存在");
        }
        if (existing.getUserType() == 1) {
            return Result.fail("不能删除管理员账号");
        }
        userMapper.deleteById(id);
        return Result.success("删除成功");
    }
}
