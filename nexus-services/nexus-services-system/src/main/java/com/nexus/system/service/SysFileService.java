package com.nexus.system.service;

import com.nexus.common.mybatisplus.core.mapper.IServicePlus;
import com.nexus.common.mybatisplus.core.page.PagingData;
import com.nexus.common.mybatisplus.core.query.QueryParams;
import com.nexus.common.oss.domain.dto.FileUploadDto;
import com.nexus.common.oss.domain.vo.FileUploadCheckResultVo;
import com.nexus.system.domain.SysFile;
import com.nexus.system.domain.dto.SysFileDto;
import com.nexus.system.domain.vo.SysFileVo;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.net.MalformedURLException;
import java.util.Collection;
import java.util.List;
import java.util.Set;

/**
 * 文件服务
 *
 * @author wk
 * @date 2024/01/02
 */
public interface SysFileService extends IServicePlus<SysFile, SysFileVo> {

    /**
     * 获取文件管理分页列表
     *
      * @param sysFileDto 系统文件DTO
     * @param queryParams 查询参数
     * @return {@link PagingData}<{@link SysFileVo}>
     */
    PagingData<SysFileVo> listFileManage(SysFileDto sysFileDto, QueryParams queryParams);

    /**
     * 通过 id 批次删除
     *
     * @param fileIdList 文件id列表
     * @return {@link Integer}
     */
    Boolean removeByIdList(List<Long> fileIdList);

    /**
     * 删除文件
     *
     * @param fileUrl 文件 URL
     * @return {@link Boolean}
     * @throws MalformedURLException 格式错误 URL异常
     */
    Boolean removeByFileUrl(String fileUrl) throws MalformedURLException;

    /**
     * 上传图片
     *
     * @param fileUploadDto 文件上传 DTO
     * @return {@link String}
     * @throws IOException io异常
     */
    String uploadImage(FileUploadDto fileUploadDto) throws IOException;

    /**
     * 文件上传
     *
     * @param fileUploadDto 文件上传 DTO
     * @return {@link String}
     * @throws IOException io异常
     */
    String upload(FileUploadDto fileUploadDto) throws IOException;

    /**
     * 下载文件
     *
     * @param url      网址
     * @param response 响应
     */
    void downloadFile(String url, HttpServletResponse response) throws IOException;

    /**
     * 检查文件是否存在（如果文件存在返回 -1，如果不存在返回0，如果存在但没有完成上传，则返回已经上传成功的切片数量）
     *
     * @param fileHash 文件哈希
      * @return {@link FileUploadCheckResultVo }
     */
    FileUploadCheckResultVo checkFileExist(String fileHash);

    /**
     * 上传文件切片
     *
     * @param fileUploadDto 上传文件 DTO
     */
    void uploadFileChunk(FileUploadDto fileUploadDto);

    /**
     * 合并文件切片
     *
     * @param fileUploadDto 文件管理 DTO
     * @return {@link String}
     */
    String mergeFileChunk(FileUploadDto fileUploadDto);

    /**
     * 批量下载文件
     *
     * @param ids 文件id 列表
     * @param response 响应
     */
    void downloadBatch(Collection<Long> ids, HttpServletResponse response) throws IOException;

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
