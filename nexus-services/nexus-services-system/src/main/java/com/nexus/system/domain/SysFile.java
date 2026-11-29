package com.nexus.system.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import com.nexus.common.mybatisplus.core.domain.BaseEntity;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 系统文件
 *
 * @author wk
 * @date 2024/01/02
 */
@TableName("sys_file")
@EqualsAndHashCode(callSuper = true)
@AllArgsConstructor
@NoArgsConstructor
@Data
public class SysFile extends BaseEntity implements Serializable {

    /**
     * 文件名
     */
    private String fileName;

    /**
     * 文件原始名称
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
     * 删除标识
     */
    private Integer deleted;

}
