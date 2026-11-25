package com.peripheral.controller;

import com.peripheral.common.Result;
import com.peripheral.entity.User;
import com.peripheral.entity.Merchant;
import com.peripheral.entity.UserRole;
import com.peripheral.mapper.UserMapper;
import com.peripheral.mapper.MerchantMapper;
import com.peripheral.mapper.UserRoleMapper;
import com.peripheral.util.JwtUtil;
import com.peripheral.util.Md5Util;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * 认证控制器
 * 处理登录、注册相关请求
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private UserMapper userMapper;
    @Autowired
    private MerchantMapper merchantMapper;
    @Autowired
    private UserRoleMapper userRoleMapper;
    @Autowired
    private JwtUtil jwtUtil;

    /**
     * 用户登录
     * @param params 包含username和password
     * @return 登录结果（含token和用户信息）
     */
    @PostMapping("/login")
    public Result<?> login(@RequestBody Map<String, String> params) {
        String username = params.get("username");
        String password = params.get("password");

        // 参数校验
        if (username == null || password == null) {
            return Result.fail("用户名和密码不能为空");
        }

        // 查询用户
        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getUsername, username)
        );
        if (user == null) {
            return Result.fail("用户不存在");
        }

        // 校验密码
        if (!Md5Util.encrypt(password).equals(user.getPassword())) {
            return Result.fail("密码错误");
        }

        // 校验用户状态
        if (user.getStatus() == 1) {
            return Result.fail("账号已被禁用，请联系管理员");
        }

        // 如果是商家，检查店铺审核状态
        if (user.getUserType() == 3) {
            Merchant merchant = merchantMapper.selectOne(
                    new LambdaQueryWrapper<Merchant>().eq(Merchant::getUserId, user.getId())
            );
            if (merchant != null && merchant.getShopStatus() == 0) {
                return Result.fail("店铺正在审核中，请耐心等待");
            }
            if (merchant != null && merchant.getShopStatus() == 2) {
                return Result.fail("店铺审核未通过：" + merchant.getAuditRemark());
            }
        }

        // 生成JWT令牌
        String token = jwtUtil.generateToken(user.getId(), user.getUserType());

        // 返回用户信息（隐藏密码）
        user.setPassword(null);
        Map<String, Object> data = new HashMap<>();
        data.put("token", token);
        data.put("user", user);

        return Result.success("登录成功", data);
    }

    /**
     * 用户注册
     * @param params 注册信息
     * @return 注册结果
     */
    @PostMapping("/register")
    public Result<?> register(@RequestBody Map<String, String> params) {
        String username = params.get("username");
        String password = params.get("password");
        String nickname = params.get("nickname");
        String phone = params.get("phone");
        String userTypeStr = params.get("userType");

        // 参数校验
        if (username == null || password == null) {
            return Result.fail("用户名和密码不能为空");
        }

        // 检查用户名是否已存在
        Long count = userMapper.selectCount(
                new LambdaQueryWrapper<User>().eq(User::getUsername, username)
        );
        if (count > 0) {
            return Result.fail("用户名已存在");
        }

        int userType = userTypeStr != null ? Integer.parseInt(userTypeStr) : 2;

        // 创建用户
        User user = new User();
        user.setUsername(username);
        user.setPassword(Md5Util.encrypt(password));
        user.setNickname(nickname != null ? nickname : username);
        user.setPhone(phone);
        user.setUserType(userType);
        user.setStatus(0);
        user.setCreateTime(new Date());
        userMapper.insert(user);

        // 分配角色
        UserRole userRole = new UserRole();
        userRole.setUserId(user.getId());
        userRole.setRoleId((long) userType); // 角色ID与用户类型对应
        userRoleMapper.insert(userRole);

        // 如果是商家注册，创建商家信息
        if (userType == 3) {
            Merchant merchant = new Merchant();
            merchant.setUserId(user.getId());
            merchant.setShopName(params.get("shopName") != null ? params.get("shopName") : username + "的店铺");
            merchant.setShopIntro(params.get("shopIntro"));
            merchant.setContactPerson(params.get("contactPerson") != null ? params.get("contactPerson") : nickname);
            merchant.setContactPhone(phone);
            merchant.setBusinessLicense(params.get("businessLicense"));
            merchant.setShopStatus(0); // 待审核
            merchant.setCreateTime(new Date());
            merchantMapper.insert(merchant);
        }

        return Result.success("注册成功" + (userType == 3 ? "，请等待管理员审核店铺" : ""));
    }

    /**
     * 获取当前登录用户信息
     */
    @GetMapping("/info")
    public Result<?> getUserInfo(@RequestAttribute Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            return Result.fail("用户不存在");
        }
        user.setPassword(null);

        // 如果是商家，查询商家信息
        if (user.getUserType() == 3) {
            Merchant merchant = merchantMapper.selectOne(
                    new LambdaQueryWrapper<Merchant>().eq(Merchant::getUserId, userId)
            );
            user.setMerchantInfo(merchant);
        }

        return Result.success(user);
    }

    /**
     * 修改个人信息
     */
    @PutMapping("/update")
    public Result<?> updateInfo(@RequestAttribute Long userId, @RequestBody User user) {
        user.setId(userId);
        user.setPassword(null); // 不允许通过此接口修改密码
        user.setUsername(null); // 不允许修改用户名
        user.setUserType(null); // 不允许修改用户类型
        userMapper.updateById(user);
        return Result.success("修改成功");
    }

    /**
     * 修改密码
     */
    @PutMapping("/password")
    public Result<?> updatePassword(@RequestAttribute Long userId, @RequestBody Map<String, String> params) {
        String oldPassword = params.get("oldPassword");
        String newPassword = params.get("newPassword");

        User user = userMapper.selectById(userId);
        if (!Md5Util.encrypt(oldPassword).equals(user.getPassword())) {
            return Result.fail("原密码错误");
        }

        User update = new User();
        update.setId(userId);
        update.setPassword(Md5Util.encrypt(newPassword));
        userMapper.updateById(update);
        return Result.success("密码修改成功");
    }
}
