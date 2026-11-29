package com.nexus.common.oss.domain.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 文件上传检查结果Vo
 *
 * @author wk
 * @date 2026/4/1 17:25
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
public class FileUploadCheckResultVo {

    /**
     * 文件url
     */
    private String url;

    /**
     * 是否应该上传
     */
    private Boolean shouldUpload = false;

    /**
     * 已经上传的切片数量
     */
    private Integer uploadedChunkCount = 0;
}
