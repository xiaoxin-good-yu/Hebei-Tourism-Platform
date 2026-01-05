package com.travel.controller;

import com.common.domain.R;
import com.common.properties.AliOssProperties;
import com.common.utils.AliOssUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.UUID;

@RequestMapping("/travel")
@RestController
@RequiredArgsConstructor
@Slf4j
public class CommonController {

    private final AliOssProperties aliOssProperties;

    @PostMapping("/upload")
    public R<String> upload(MultipartFile file) {
        log.info("文件上传: {}", file);

        AliOssUtil aliOssUtil = new AliOssUtil(
                aliOssProperties.getEndpoint(),
                aliOssProperties.getAccessKeyId(),
                aliOssProperties.getAccessKeySecret(),
                aliOssProperties.getBucketName());

        try {
            String originalFilename = file.getOriginalFilename();
            String substring = null;
            if (originalFilename != null) {
                substring = originalFilename.substring(originalFilename.lastIndexOf("."));
            }
            String objectName = UUID.randomUUID() + substring;
            String pathFile = aliOssUtil.upload(file.getBytes(), objectName);
            return R.ok(pathFile);
        } catch (IOException e) {
            log.error("文件上传失败，{}", e.getMessage());
        }
        return R.error("文件上传失败");
    }
}
