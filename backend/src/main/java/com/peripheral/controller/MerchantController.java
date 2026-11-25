package com.peripheral.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.peripheral.common.Result;
import com.peripheral.entity.Merchant;
import com.peripheral.entity.User;
import com.peripheral.mapper.MerchantMapper;
import com.peripheral.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.Date;

/**
 * 商家管理控制器
 */
@RestController
@RequestMapping("/api/merchant")
public class MerchantController {

    @Autowired
    private MerchantMapper merchantMapper;
    @Autowired
    private UserMapper userMapper;

    /**
     * 分页查询商家列表
     */
    @GetMapping("/list")
    public Result<?> list(@RequestParam(defaultValue = "1") Integer page,
                          @RequestParam(defaultValue = "10") Integer size,
                          @RequestParam(required = false) String keyword,
                          @RequestParam(required = false) Integer shopStatus) {
        LambdaQueryWrapper<Merchant> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.like(Merchant::getShopName, keyword)
                    .or().like(Merchant::getContactPerson, keyword);
        }
        if (shopStatus != null) {
            wrapper.eq(Merchant::getShopStatus, shopStatus);
        }
        wrapper.orderByDesc(Merchant::getCreateTime);
        Page<Merchant> result = merchantMapper.selectPage(new Page<>(page, size), wrapper);
        return Result.success(result);
    }

    /**
     * 商家资质审核
     * @param id 商家ID
     * @param merchant 包含shopStatus和auditRemark
     */
    @PutMapping("/audit/{id}")
    public Result<?> audit(@PathVariable Long id, @RequestBody Merchant merchant) {
        Merchant existing = merchantMapper.selectById(id);
        if (existing == null) {
            return Result.fail("商家不存在");
        }

        Merchant update = new Merchant();
        update.setId(id);
        update.setShopStatus(merchant.getShopStatus());
        update.setAuditRemark(merchant.getAuditRemark());
        update.setAuditTime(new Date());
        merchantMapper.updateById(update);

        // 如果审核通过，更新用户状态
        if (merchant.getShopStatus() == 1) {
            User user = new User();
            user.setId(existing.getUserId());
            user.setStatus(0);
            userMapper.updateById(user);
        }

        return Result.success("审核操作成功");
    }

    /**
     * 查询商家详情
     */
    @GetMapping("/detail/{id}")
    public Result<?> detail(@PathVariable Long id) {
        Merchant merchant = merchantMapper.selectById(id);
        if (merchant == null) {
            return Result.fail("商家不存在");
        }
        return Result.success(merchant);
    }

    /**
     * 根据用户ID查询商家信息
     */
    @GetMapping("/info")
    public Result<?> getByUserId(@RequestAttribute Long userId) {
        Merchant merchant = merchantMapper.selectOne(
                new LambdaQueryWrapper<Merchant>().eq(Merchant::getUserId, userId)
        );
        return Result.success(merchant);
    }

    /**
     * 更新商家（店铺）信息
     */
    @PutMapping("/update")
    public Result<?> update(@RequestAttribute Long userId, @RequestBody Merchant merchant) {
        Merchant existing = merchantMapper.selectOne(
                new LambdaQueryWrapper<Merchant>().eq(Merchant::getUserId, userId)
        );
        if (existing == null) {
            return Result.fail("商家信息不存在");
        }
        merchant.setId(existing.getId());
        merchant.setUserId(null);
        merchant.setShopStatus(null);
        merchantMapper.updateById(merchant);
        return Result.success("更新成功");
    }

    /**
     * 管理员编辑商家信息
     */
    @PutMapping("/adminUpdate/{id}")
    public Result<?> adminUpdate(@PathVariable Long id, @RequestBody Merchant merchant) {
        Merchant existing = merchantMapper.selectById(id);
        if (existing == null) {
            return Result.fail("商家不存在");
        }
        merchant.setId(id);
        merchant.setUserId(null);
        merchantMapper.updateById(merchant);
        return Result.success("更新成功");
    }

    /**
     * 管理员禁用/启用商家
     */
    @PutMapping("/status/{id}")
    public Result<?> updateStatus(@PathVariable Long id, @RequestBody Merchant merchant) {
        Merchant existing = merchantMapper.selectById(id);
        if (existing == null) {
            return Result.fail("商家不存在");
        }
        Merchant update = new Merchant();
        update.setId(id);
        update.setShopStatus(merchant.getShopStatus());
        merchantMapper.updateById(update);
        return Result.success("操作成功");
    }
}
