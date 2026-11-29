package com.nexus.system.domain.dto;


import com.nexus.common.core.validation.ValidGroup;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.web.multipart.MultipartFile;

import java.io.Serializable;

/**
 * 系统文件DTO
 *
 * @author wk
 * @date 2024/03/16
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Schema(title = "文件管理后台 DTO", description = "文件管理后台 DTO")
public class SysFileDto implements Serializable {

    /**
     * id
     */
    @Schema(description = "主键id")
    @NotNull(message = "主键id不能为空", groups = {ValidGroup.Update.class})
    private Long id;

    /**
     * 文件名
     */
    @Schema(description = "文件名称")
    private String fileName;

    /**
     * 文件原始名称
     */
    @Schema(description = "文件原始名称")
    private String originalName;

    /**
     * 文件后缀
     */
    @Schema(description = "文件后缀")
    private String fileSuffix;

    /**
     * 文件url
     */
    @Schema(description = "文件url")
    private String url;

    /**
     * 文件类型
     */
    @Schema(description = "文件类型")
    private String contentType;

    /**
     * 文件大小
     */
    @Schema(description = "文件大小")
    private Long size;

    /**
     * 文件哈希
     */
    @Schema(description = "文件hash值")
    private String fileHash;

    /**
     * 切片数量
     */
    @Schema(description = "切片数量")
    private Integer chunkCount;

    /**
     * 切片尺寸
     */
    @Schema(description = "切片尺寸")
    private Long chunkSize;

    /**
     * 切片索引
     */
    @Schema(description = "切片索引")
    private Integer chunkIndex;

    /**
     * 文件
     */
    @Schema(description = "文件")
    private MultipartFile file;
}
