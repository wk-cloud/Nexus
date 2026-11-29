package com.nexus.system.domain.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;


/**
 * 系统文件VO
 *
 * @author wk
 * @date 2024/05/18
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
public class SysFileVo implements Serializable {

    /**
     * 主键id
     */
    private Long id;

    /**
     * 文件名
     */
    private String fileName;

    /**
     * 文件真实名称
     */
    private String originalName;

    /**
     * 文件后缀
     */
    private String fileSuffix;

    /**
     * 文件url
     */
    private String url;

    /**
     * 文件类型
     */
    private String contentType;

    /**
     * 文件大小
     */
    private Long size;

    /**
     * 文件哈希
     */
    private String fileHash;

    /**
     * 切片数量
     */
    private Integer chunkCount;

    /**
     * 切片尺寸
     */
    private Long chunkSize;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

}
