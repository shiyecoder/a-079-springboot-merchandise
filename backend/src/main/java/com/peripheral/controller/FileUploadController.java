package com.peripheral.controller;

import com.peripheral.common.Result;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.UUID;

/**
 * 文件上传控制器
 * 文件保存到D盘根目录的upload文件夹
 */
@RestController
@RequestMapping("/api/upload")
public class FileUploadController {

    @Value("${file.upload-path}")
    private String uploadPath;

    /**
     * 上传文件（图片）
     * @param file 上传的文件
     * @return 文件访问URL
     */
    @PostMapping("/image")
    public Result<?> uploadImage(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return Result.fail("请选择要上传的文件");
        }

        // 获取原始文件名及后缀
        String originalFilename = file.getOriginalFilename();
        String suffix = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            suffix = originalFilename.substring(originalFilename.lastIndexOf("."));
        }

        // 生成唯一文件名，防止重名覆盖
        String fileName = UUID.randomUUID().toString().replace("-", "") + suffix;

        // 确保上传目录存在
        File dir = new File(uploadPath);
        if (!dir.exists()) {
            dir.mkdirs();
        }

        // 保存文件到D盘
        try {
            File dest = new File(uploadPath + fileName);
            file.transferTo(dest);
        } catch (IOException e) {
            return Result.fail("文件上传失败：" + e.getMessage());
        }

        // 返回文件访问路径
        String url = "/upload/" + fileName;
        return Result.success("上传成功", url);
    }
}
