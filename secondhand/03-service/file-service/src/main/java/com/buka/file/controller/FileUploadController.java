package com.buka.file.controller;

import com.buka.common.pojo.Result;
import com.buka.common.pojo.vo.FileUploadVO;
import com.buka.file.service.IFileService;
import com.buka.file.service.impl.FileServiceImpl;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Tag(name = "文件上传接口")
@RestController
@RequestMapping("/file")
@RequiredArgsConstructor
public class FileUploadController {

    private final IFileService fileService;
    // 注入实现类以调用新增方法
    private final FileServiceImpl fileServiceImpl;

    @Operation(summary = "上传文件")
    @PostMapping("/upload")
    public Result<FileUploadVO> upload(
            @Parameter(description = "上传的文件", required = true)
            @RequestParam("file") MultipartFile file) {
        return Result.success(fileService.upload(file));
    }

    @Operation(summary = "批量上传文件")
    @PostMapping("/batch-upload")
    public Result<List<FileUploadVO>> batchUpload(
            @Parameter(description = "批量文件", required = true)
            @RequestParam("files") MultipartFile[] files) {
        return Result.success(fileServiceImpl.batchUpload(files));
    }

    @Operation(summary = "删除文件")
    @DeleteMapping
    public Result<Void> delete(
            @Parameter(description = "文件的完整URL", required = true)
            @RequestParam("url") String url) {
        fileServiceImpl.deleteFile(url);
        return Result.success();
    }
}