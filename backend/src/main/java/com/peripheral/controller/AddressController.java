package com.peripheral.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.peripheral.common.Result;
import com.peripheral.entity.Address;
import com.peripheral.mapper.AddressMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 收货地址控制器
 */
@RestController
@RequestMapping("/api/address")
public class AddressController {

    @Autowired
    private AddressMapper addressMapper;

    /**
     * 查询当前用户的地址列表
     */
    @GetMapping("/list")
    public Result<?> list(@RequestAttribute Long userId) {
        return Result.success(addressMapper.selectList(
                new LambdaQueryWrapper<Address>()
                        .eq(Address::getUserId, userId)
                        .orderByDesc(Address::getIsDefault)
                        .orderByDesc(Address::getCreateTime)));
    }

    /**
     * 添加地址
     */
    @PostMapping("/add")
    public Result<?> add(@RequestAttribute Long userId, @RequestBody Address address) {
        address.setUserId(userId);
        // 如果设为默认，取消其他默认地址
        if (address.getIsDefault() != null && address.getIsDefault() == 1) {
            addressMapper.update(null,
                    new LambdaUpdateWrapper<Address>()
                            .eq(Address::getUserId, userId)
                            .set(Address::getIsDefault, 0));
        }
        addressMapper.insert(address);
        return Result.success("添加成功");
    }

    /**
     * 修改地址
     */
    @PutMapping("/update")
    public Result<?> update(@RequestAttribute Long userId, @RequestBody Address address) {
        address.setUserId(userId);
        if (address.getIsDefault() != null && address.getIsDefault() == 1) {
            addressMapper.update(null,
                    new LambdaUpdateWrapper<Address>()
                            .eq(Address::getUserId, userId)
                            .set(Address::getIsDefault, 0));
        }
        addressMapper.updateById(address);
        return Result.success("修改成功");
    }

    /**
     * 删除地址
     */
    @DeleteMapping("/delete/{id}")
    public Result<?> delete(@PathVariable Long id) {
        addressMapper.deleteById(id);
        return Result.success("删除成功");
    }
}
