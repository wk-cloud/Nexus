package com.nexus.system.controller;

import com.nexus.common.core.annotation.Pass;
import com.nexus.common.core.domain.view.Result;
import com.nexus.common.core.enums.LimitTypeEnum;
import com.nexus.common.core.enums.OperationTypeEnum;
import com.nexus.common.log.annotation.OperationLog;
import com.nexus.common.mybatisplus.core.page.PagingData;
import com.nexus.common.mybatisplus.core.query.QueryParams;
import com.nexus.common.oss.domain.dto.FileUploadDto;
import com.nexus.common.redis.annotation.Limit;
import com.nexus.system.domain.dto.SysFileDto;
import com.nexus.system.domain.vo.SysFileVo;
import com.nexus.system.service.SysFileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.apache.shiro.authz.annotation.RequiresRoles;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.net.MalformedURLException;
import java.util.Arrays;
import java.util.Set;

/**
 * 文件控制器
 *
 * @author wk
 * @date 2024/01/02
 */
@Tag(name = "系统文件管理模块")
@Slf4j
@CrossOrigin
@RestController
@RequestMapping("/system/file")
public class SysFileController {

    @Resource
    private SysFileService sysFileService;

    /**
     * 获取文件类型列表
     *
     * @return {@link Result }<{@link Set }<{@link String }>>
     */
    @Operation(summary = "获取文件后缀列表接口")
    @Limit(limitType = LimitTypeEnum.IP)
    @SuppressWarnings("all")
    @GetMapping("/fileSuffixs")
    public Result<Set<String>> getFileSuffixs() {
        return Result.success(sysFileService.getFileSuffixs());
    }

    /**
     * 获取文件类型列表
     *
     * @return {@link Result }<{@link Set }<{@link String }>>
     */
    @Operation(summary = "获取文件类型列表接口")
    @Limit(limitType = LimitTypeEnum.IP)
    @GetMapping("/fileTypes")
    public Result<Set<String>> getFileTypes() {
        return Result.success(sysFileService.getFileTypes());
    }

    /**
     * 获取文件管理分页列表
     *
     * @param sysFileDto  文件管理
     * @param queryParams 查询参数
     * @return {@link Result }<{@link PagingData }<{@link SysFileVo }>>
     */
    @Operation(summary = "获取文件分页列表接口")
    @GetMapping("/list")
    public Result<PagingData<SysFileVo>> listFileManage(SysFileDto sysFileDto, QueryParams queryParams) {
        return Result.success(sysFileService.listFileManage(sysFileDto, queryParams));
    }

    /**
     * 获取文件管理
     *
     * @param id 文件管理id
     * @return {@link Result }<{@link SysFileVo }>
     */
    @Operation(summary = "获取文件接口")
    @GetMapping("/{id}")
    public Result<SysFileVo> getFileManage(@PathVariable Long id) {
        return Result.success(sysFileService.queryVoById(id));
    }

    /**
     * 批量下载文件
     *
     * @param ids      文件管理id列表
     * @param response 响应
     */
    @Operation(summary = "批量下载文件接口")
    @OperationLog(operationDesc = "下载文件", operationType = OperationTypeEnum.DOWNLOAD)
    @RequiresRoles("admin")
    @GetMapping("/download/batch/{ids}")
    public void download(@PathVariable Long[] ids, HttpServletResponse response) {
        try {
            sysFileService.downloadBatch(Arrays.asList(ids), response);
        } catch (IOException e) {
            log.error("文件下载失败", e);
        }
    }


    /**
     * 下载文件
     *
     * @param fileUrl      文件url
     * @param response 响应
     */
    @Operation(summary = "下载文件接口")
    @OperationLog(operationDesc = "下载文件", operationType = OperationTypeEnum.DOWNLOAD)
    @RequiresRoles("admin")
    @GetMapping("/download")
    public void downloadFile(@RequestParam("fileUrl") String fileUrl, HttpServletResponse response) {
        try {
            sysFileService.downloadFile(fileUrl, response);
        } catch (IOException e) {
            log.error("文件下载失败", e);
        }
    }

    /**
     * 删除文件
     *
     * @param ids 文件管理id列表
     * @return {@link Result }<{@link Void }>
     */
    @Operation(summary = "批量删除文件接口")
    @OperationLog(operationDesc = "删除文件", operationType = OperationTypeEnum.DELETE)
    @RequiresRoles("admin")
    @DeleteMapping("/delete/{ids}")
    public Result<Void> deleteFile(@PathVariable Long[] ids) {
        Boolean remove = sysFileService.removeByIdList(Arrays.asList(ids));
        if (remove) {
            return Result.success();
        }
        return Result.fail("文件删除失败");
    }

    /**
     * 删除文件
     *
     * @param fileUrl 文件URL
     * @return {@link Result }<{@link Void }>
     */
    @Operation(summary = "删除文件接口")
    @OperationLog(operationDesc = "删除文件", operationType = OperationTypeEnum.DELETE)
    @RequiresRoles("admin")
    @DeleteMapping("/remove")
    public Result<Void> removeFile(@RequestParam("fileUrl") String fileUrl) {
        try {
            Boolean remove = sysFileService.removeByFileUrl(fileUrl);
            if (remove) {
                return Result.success();
            }
        } catch (MalformedURLException e) {
            log.error("文件删除失败", e);
        }
        return Result.fail("文件删除失败");
    }

    /**
     * 检查文件是否已经存在
     *
     * @param fileHash 文件哈希
     */
    @Operation(summary = "检查文件是否已存在接口")
    @Limit(limitType = LimitTypeEnum.IP)
    @GetMapping("/check")
    public Result<com.nexus.common.oss.domain.vo.FileUploadCheckResultVo> checkFileExist(@RequestParam("fileHash") String fileHash) {
        return Result.success(sysFileService.checkFileExist(fileHash));
    }

    /**
     * 合并文件切片
     *
     * @param fileUploadDto 文件上传数据
     * @return {@link Result }<{@link String }>
     */
    @Operation(summary = "合并文件切片接口")
    @OperationLog(operationDesc = "合并文件切片", operationType = OperationTypeEnum.UPLOAD)
    @RequiresRoles("admin")
    @PostMapping("/upload/merge")
    public Result<String> mergeFileChunk(@RequestBody FileUploadDto fileUploadDto) {
        return Result.<String>success().add(sysFileService.mergeFileChunk(fileUploadDto));
    }

    /**
     * 上传文件切片
     *
     * @param fileUploadDto 文件上传数据
     * @return {@link Result }
     */
    @Operation(summary = "上传文件切片接口")
    @OperationLog(operationDesc = "上传文件切片", operationType = OperationTypeEnum.UPLOAD)
    @RequiresRoles("admin")
    @PostMapping("/upload/chunk")
    public Result<Void> uploadFileChunk(FileUploadDto fileUploadDto) {
        sysFileService.uploadFileChunk(fileUploadDto);
        return Result.success();
    }

    /**
     * 上传图片
     *
     * @param fileUploadDto 文件上传数据
     * @return {@link Result }<{@link String }>
     */
    @Operation(summary = "上传图片接口")
    @OperationLog(operationDesc = "上传文件", operationType = OperationTypeEnum.UPLOAD)
    @RequiresRoles("admin")
    @PostMapping("/upload/image")
    public Result<String> uploadImage(FileUploadDto fileUploadDto) {
        try {
            return Result.<String>success().add(sysFileService.uploadImage(fileUploadDto));
        } catch (IOException e) {
            log.error("图片上传失败", e);
        }
        return Result.fail("文件上传失败");
    }

    /**
     * 上传文件
     *
     * @param fileUploadDto 文件上传数据
     * @return {@link Result }<{@link String }>
     */
    @Pass
    @Operation(summary = "上传文件接口")
    //@OperationLog(operationDesc = "上传文件", operationType = OperationTypeEnum.UPLOAD)
    //@RequiresRoles("admin")
    @PostMapping("/upload")
    public Result<String> uploadFile(FileUploadDto fileUploadDto) {
        try {
            return Result.<String>success().add(sysFileService.upload(fileUploadDto));
        } catch (IOException e) {
            log.error("文件上传失败", e);
        }
        return Result.fail("文件上传失败");
    }
}
