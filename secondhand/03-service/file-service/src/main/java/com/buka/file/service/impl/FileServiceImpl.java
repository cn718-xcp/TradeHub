package com.buka.file.service.impl;

import com.buka.common.core.exception.BusinessException;
import com.buka.common.pojo.vo.FileUploadVO;
import com.buka.file.service.IFileService;
import io.minio.*;
import io.minio.messages.DeleteError;
import io.minio.messages.DeleteObject;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class FileServiceImpl implements IFileService {

    private final MinioClient minioClient;

    @Value("${minio.bucketName}")
    private String bucketName;

    @Value("${minio.endpoint}")
    private String endpoint;

    @Override
    public FileUploadVO upload(MultipartFile file) {
        // 1. 非空校验
        if (file.isEmpty()) {
            throw new BusinessException("上传文件不能为空");
        }

        String originalFilename = file.getOriginalFilename();
        // 2. 生成唯一文件名 (UUID + 后缀)
        String suffix = originalFilename.substring(originalFilename.lastIndexOf("."));
        String fileName = UUID.randomUUID().toString().replace("-", "") + suffix;

        try (InputStream inputStream = file.getInputStream()) {
            // 3. 上传到 MinIO
            minioClient.putObject(
                    PutObjectArgs.builder()
                            .bucket(bucketName)
                            .object(fileName)
                            .stream(inputStream, file.getSize(), -1)
                            .contentType(file.getContentType())
                            .build()
            );

            // 4. 组装返回 URL
            String fileUrl = endpoint + "/" + bucketName + "/" + fileName;
            return new FileUploadVO(fileUrl, originalFilename);

        } catch (Exception e) {
            log.error("文件上传至 MinIO 失败", e);
            throw new BusinessException("文件上传失败");
        }
    }

    /**
     * 批量上传实现
     */
    public List<FileUploadVO> batchUpload(MultipartFile[] files) {
        if (files == null || files.length == 0) {
            throw new BusinessException("请选择要上传的文件");
        }

        List<FileUploadVO> resultList = new ArrayList<>();
        // 循环调用单文件上传 (也可以优化为多线程并发上传，这里为了保持简单)
        for (MultipartFile file : files) {
            resultList.add(upload(file));
        }
        return resultList;
    }

    /**
     * 删除文件实现
     */
    public void deleteFile(String fileUrl) {
        if (fileUrl == null || fileUrl.isEmpty()) {
            throw new BusinessException("URL不能为空");
        }

        try {
            // 从 URL 中提取文件名 (例如: http://xx/xxx/uuid.jpg -> uuid.jpg)
            String fileName = fileUrl.substring(fileUrl.lastIndexOf("/") + 1);

            minioClient.removeObject(
                    RemoveObjectArgs.builder()
                            .bucket(bucketName)
                            .object(fileName)
                            .build()
            );
            log.info("文件删除成功: {}", fileName);
        } catch (Exception e) {
            log.error("文件删除失败", e);
            throw new BusinessException("文件删除失败");
        }
    }
}