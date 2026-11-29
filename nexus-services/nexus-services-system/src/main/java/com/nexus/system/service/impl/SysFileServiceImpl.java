package com.nexus.system.service.impl;


import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.nexus.common.core.exception.ServiceException;
import com.nexus.common.core.utils.*;
import com.nexus.common.mybatisplus.core.page.PagingData;
import com.nexus.common.mybatisplus.core.query.QueryParams;
import com.nexus.common.oss.domain.dto.FileUploadDto;
import com.nexus.common.oss.domain.vo.FileUploadCheckResultVo;
import com.nexus.common.oss.enums.ImageTypeEnum;
import com.nexus.common.oss.utils.FileDownloadUtils;
import com.nexus.common.oss.utils.FileUploadUtils;
import com.nexus.system.domain.SysFile;
import com.nexus.system.domain.dto.SysFileDto;
import com.nexus.system.domain.vo.SysFileVo;
import com.nexus.system.mapper.SysFileMapper;
import com.nexus.system.service.SysFileService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.net.URI;
import java.net.URL;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 文件服务实现
 *
 * @author wk
 * @date 2024/01/02
 */
@Slf4j
@Transactional(rollbackFor = Exception.class)
@Service
public class SysFileServiceImpl extends ServiceImpl<SysFileMapper, SysFile> implements SysFileService {

    @Resource
    private SysFileMapper baseMapper;

    /**
     * 批量下载文件
     *
     * @param ids 文件id 列表
     * @param response 响应
     */
    @Override
    public void downloadBatch(Collection<Long> ids, HttpServletResponse response) throws IOException {
        LambdaQueryWrapper<SysFile> fileManageLambdaQueryWrapper = new LambdaQueryWrapper<>();
        fileManageLambdaQueryWrapper.in(SysFile::getId, ids).select(SysFile::getUrl);
        List<SysFile> sysFileList = baseMapper.selectList(fileManageLambdaQueryWrapper);
        if(CollectionUtils.isEmpty(sysFileList)){
            return;
        }
        List<String> fileUrlList = sysFileList.stream().map(SysFile::getUrl).collect(Collectors.toList());
        FileDownloadUtils.downloadZip(fileUrlList, response);
    }

    /**
     * 获取文件管理分页列表
     *
     * @param sysFileDto 文件管理后台dto
     * @param queryParams       查询参数
     * @return {@link PagingData}<{@link SysFileVo}>
     */
    @Override
    public PagingData<SysFileVo> listFileManage(SysFileDto sysFileDto, QueryParams queryParams) {
        LambdaQueryWrapper<SysFile> fileManageLambdaQueryWrapper = this.buildLambdaQueryWrapper(sysFileDto);
        Page<SysFileVo> fileManageBackVoPage = baseMapper.queryVoPage(queryParams.build(), fileManageLambdaQueryWrapper, SysFileVo.class);
        return PagingData.build(fileManageBackVoPage);
    }

    /**
     * 通过 id 批次删除
     *
     * @param fileIdList 文件id列表
     * @return {@link Integer}
     */
    @Override
    public Boolean removeByIdList(List<Long> fileIdList) {
        LambdaQueryWrapper<SysFile> fileManageLambdaQueryWrapper = new LambdaQueryWrapper<>();
        fileManageLambdaQueryWrapper.select(SysFile::getUrl).in(SysFile::getId, fileIdList);
        List<SysFile> sysFileList = baseMapper.selectList(fileManageLambdaQueryWrapper);
        if (CollectionUtils.isEmpty(sysFileList)) {
            return false;
        }
        List<String> fileUrl = sysFileList.stream()
                .map(SysFile::getUrl).filter(StringUtils::isNotBlank).collect(Collectors.toList());
        FileUploadUtils.removeBatch(fileUrl);
        return baseMapper.deleteByIds(fileIdList) > 0;
    }

    /**
     * 删除文件
     *
     * @param fileUrl 文件 URL
     * @return {@link Boolean}
     */
    @Override
    public Boolean removeByFileUrl(String fileUrl) throws MalformedURLException {
        LambdaQueryWrapper<SysFile> fileManageLambdaQueryWrapper = new LambdaQueryWrapper<>();
        fileManageLambdaQueryWrapper.eq(SysFile::getUrl, fileUrl);
        FileUploadUtils.remove(fileUrl);
        return baseMapper.delete(fileManageLambdaQueryWrapper) > 0;
    }

    /**
     * 上传图片
     *
     * @param fileUploadDto 文件上传 DTO
     * @return {@link String}
     * @throws IOException io异常
     */
    @Override
    public String uploadImage(FileUploadDto fileUploadDto) throws IOException {
        String fileName = fileUploadDto.getFile().getOriginalFilename();
        String fileSuffix = FileUtils.getSuffix(fileName);
        if (!ImageTypeEnum.contains(fileSuffix)) {
            throw new ServiceException("图片格式不支持");
        }
        FileUploadCheckResultVo checkResult = this.checkFileExist(fileUploadDto.getFileHash());
        if (checkResult.getShouldUpload()) {
            return this.upload(fileUploadDto);
        }
        return checkResult.getUrl();
    }

    /**
     * 文件上传
     *
     * @param fileUploadDto 文件上传 DTO
     * @return {@link String}
     * @throws IOException io异常
     */
    @Override
    public String upload(FileUploadDto fileUploadDto) throws IOException {
        if (ObjectUtils.isNull(fileUploadDto)) {
            throw new ServiceException("文件上传失败，文件信息不存在");
        }
        MultipartFile multipartFile = fileUploadDto.getFile();
        if (ObjectUtils.isNull(multipartFile)) {
            throw new ServiceException("文件上传失败，文件不存在");
        }
        SysFile sysFile = new SysFile();
        String fileHash = fileUploadDto.getFileHash();
        if(StringUtils.isBlank(fileHash)) {
            try(InputStream is = multipartFile.getInputStream()) {
                fileHash = FileUtils.getFileHashByMD5(is);
            }
        }
        sysFile.setFileHash(fileHash);
        sysFile.setOriginalName(multipartFile.getOriginalFilename());
        sysFile.setContentType(multipartFile.getContentType());
        sysFile.setFileSuffix(FileUtils.getCompleteSuffix(multipartFile));
        sysFile.setSize(multipartFile.getSize());

        String url = FileUploadUtils.upload(multipartFile);

        sysFile.setUrl(url);
        sysFile.setFileName(FileUtils.getName(url));
        baseMapper.insert(sysFile);

        return url;
    }

    /**
     * 检查文件是否存在
     *
     * @param fileHash 文件哈希
     * @return {@link FileUploadCheckResultVo }
     */
    @Override
    public FileUploadCheckResultVo checkFileExist(String fileHash) {
        // 返回结果
        FileUploadCheckResultVo checkResult = new FileUploadCheckResultVo();
        // 查询文件信息
        LambdaQueryWrapper<SysFile> fileManageLambdaQueryWrapper = new LambdaQueryWrapper<>();
        fileManageLambdaQueryWrapper.select(SysFile::getUrl, SysFile::getChunkCount)
                .eq(SysFile::getFileHash, fileHash).last("limit 1");
        SysFile sysFile = baseMapper.selectOne(fileManageLambdaQueryWrapper);
        if (ObjectUtils.isNotNull(sysFile)) {
            checkResult.setUploadedChunkCount(sysFile.getChunkCount());
            checkResult.setUrl(sysFile.getUrl());
        } else {
            String fileChunkDirectoryPath = FileUploadUtils.getFileChunkDirectoryPath(fileHash);
            List<File> chunkList = FileUtils.loopFiles(fileChunkDirectoryPath);
            checkResult.setShouldUpload(true);
            checkResult.setUploadedChunkCount(chunkList.size());
        }
        return checkResult;
    }

    /**
     * 上传文件切片
     *
     * @param fileUploadDto 上传文件 DTO
     */
    @Override
    public void uploadFileChunk(FileUploadDto fileUploadDto) {
        try {
            FileUploadUtils.uploadChunk(fileUploadDto);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * 合并文件切片
     *
     * @param fileUploadDto 文件管理 DTO
     * @return {@link String}
     */
    @Override
    public String mergeFileChunk(FileUploadDto fileUploadDto) {
        SysFile sysFile = BeanUtils.toBean(fileUploadDto, SysFile.class);
        // 重新生成唯一文件名
        String fileName = FileUtils.randomFileName(sysFile.getFileName());
        // 获取所有的文件切片
        String url = FileUploadUtils.mergeChunk(sysFile.getFileHash(), fileName);
        // 保存文件信息
        sysFile.setUrl(url);
        sysFile.setOriginalName(sysFile.getFileName());
        sysFile.setFileName(fileName);
        sysFile.setFileSuffix(FileUtils.getCompleteSuffix(fileName));
        baseMapper.insert(sysFile);

        return url;
    }

    /**
     * 下载文件
     *
     * @param fileUrl  文件url
     * @param response 响应
     */
    @Override
    public void downloadFile(String fileUrl, HttpServletResponse response) throws IOException {
        URL url = URI.create(fileUrl).toURL();
        String path = url.getPath();
        if (StringUtils.isBlank(path)) {
            throw new ServiceException("文件下载失败，失败原因：文件不存在");
        }
        if (FileUploadUtils.isProd()) {
            path = FileUploadUtils.getBasePath().concat(path);
        } else {
            path = FileUtils.getRootDirectoryPath(null).concat(FileUploadUtils.resourcePath()).concat(path);
        }
        FileDownloadUtils.download(path, response);
    }

    /**
     * 获取文件类型列表
     *
     * @return {@link Set }<{@link String }>
     */
    @Override
    public Set<String> getFileTypes() {
        return baseMapper.getFileTypes();
    }

    /**
     * 获取文件后缀列表
     *
     * @return {@link Set }<{@link String }>
     */
    @Override
    public Set<String> getFileSuffixs() {
        return baseMapper.getFileSuffixs();
    }

    /**
     * 构建 Lambda 查询包装器
     *
     * @param sysFileDto 文件管理后台dto
     * @return {@link LambdaQueryWrapper}<{@link SysFileVo}>
     */
    private LambdaQueryWrapper<SysFile> buildLambdaQueryWrapper(SysFileDto sysFileDto) {
        LambdaQueryWrapper<SysFile> fileManageLambdaQueryWrapper = new LambdaQueryWrapper<>();
        if (ObjectUtils.isNotNull(sysFileDto)) {
            fileManageLambdaQueryWrapper.eq(ObjectUtils.isNotNull(sysFileDto.getId()), SysFile::getId, sysFileDto.getId());
            fileManageLambdaQueryWrapper.eq(StringUtils.isNotBlank(sysFileDto.getFileHash()), SysFile::getFileHash, sysFileDto.getFileHash());
            fileManageLambdaQueryWrapper.like(StringUtils.isNotBlank(sysFileDto.getFileName()), SysFile::getFileName, sysFileDto.getFileName());
            fileManageLambdaQueryWrapper.like(StringUtils.isNotBlank(sysFileDto.getOriginalName()), SysFile::getOriginalName, sysFileDto.getOriginalName());
            fileManageLambdaQueryWrapper.like(StringUtils.isNotBlank(sysFileDto.getUrl()), SysFile::getUrl, sysFileDto.getUrl());
            fileManageLambdaQueryWrapper.like(StringUtils.isNotBlank(sysFileDto.getFileSuffix()), SysFile::getFileSuffix, sysFileDto.getFileSuffix());
            fileManageLambdaQueryWrapper.like(StringUtils.isNotBlank(sysFileDto.getContentType()), SysFile::getContentType, sysFileDto.getContentType());
        }
        return fileManageLambdaQueryWrapper;
    }
}
