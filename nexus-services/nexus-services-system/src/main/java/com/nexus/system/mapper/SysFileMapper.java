package com.nexus.system.mapper;

import com.nexus.common.mybatisplus.core.mapper.BaseMapperPlus;
import com.nexus.system.domain.SysFile;
import com.nexus.system.domain.vo.SysFileVo;
import org.springframework.stereotype.Repository;

import java.util.Set;

/**
 * 系统文件映射器
 *
 * @author wk
 * @date 2024/01/02
 */
@Repository
public interface SysFileMapper extends BaseMapperPlus<SysFile, SysFileVo> {

    /**
     * 获取文件类型列表
     *
     * @return {@link Set }<{@link String }>
     */
    Set<String> getFileTypes();

    /**
     * 获取文件后缀列表
     *
     * @return {@link Set }<{@link String }>
     */
    @SuppressWarnings("all")
    Set<String> getFileSuffixs();
}
