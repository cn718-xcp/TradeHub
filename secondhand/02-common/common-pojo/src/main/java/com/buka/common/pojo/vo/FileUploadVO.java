package com.buka.common.pojo.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "文件上传返回VO")
public class FileUploadVO {
    @Schema(description = "文件访问URL")
    private String url;
    @Schema(description = "文件原始名称")
    private String originalName;
}