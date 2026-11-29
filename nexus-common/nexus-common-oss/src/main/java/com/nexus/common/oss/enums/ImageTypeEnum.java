package com.nexus.common.oss.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 图片类型枚举
 *
 * @author wk
 * @date 2025/03/16
 */
@Getter
@AllArgsConstructor
public enum ImageTypeEnum {
    JPEG,
    JPG,
    PNG,
    GIF,
    BMP,
    WEBP,
    JFIF,
    SVG;

    /**
     * 判断给定的图片类型是否在枚举中存在
     *
     * @param imageType 图片类型
     * @return boolean
     */
    public static boolean contains(String imageType) {
        for (ImageTypeEnum value : ImageTypeEnum.values()) {
            if (value.name().equalsIgnoreCase(imageType)) {
                return true;
            }
        }
        return false;
    }
}
