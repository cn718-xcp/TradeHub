package com.buka.file.service;

import com.buka.common.pojo.vo.FileUploadVO;
import org.springframework.web.multipart.MultipartFile;

public interface IFileService {
    FileUploadVO upload(MultipartFile file);
}