package com.qiushui.qiu01picturebackend.utils;

import java.awt.*;

/**
 * @author qiu
 * @version 1.0
 * @className ColorUtils
 * @packageName com.qiushui.qiu01picturebackend.utils
 * @Description
 * @date 2025/9/1 19:27
 * @since 1.0
 */
public class ColorUtils {
    /**
     * 计算两种颜色的相似度
     *
     * @param color1 颜色1
     * @param color2 颜色2
     * @return 相似度值，值为0-1之间，越接近1代表颜色越相似
     */
    public static double calculateSimilarity(Color color1, Color color2) {
        int r1 = color1.getRed();
        int g1 = color1.getGreen();
        int b1 = color1.getBlue();

        int r2 = color2.getRed();
        int g2 = color2.getGreen();
        int b2 = color2.getBlue();

        double distance = Math.sqrt(Math.pow(r1 - r2, 2) + Math.pow(g1 - g2, 2) + Math.pow(b1 - b2, 2));

        return 1 - distance / Math.sqrt(3 * 255 * 255);
    }

    public static String expandHexColor(String compressed) {
        // 去除可能存在的0x前缀
        String input = compressed.startsWith("0x") ? compressed.substring(2) : compressed;
        int length = input.length();
        // 长度为3直接返回
        if (length == 3) {
            return "0x000000";
        }
        int index = 0;
        StringBuilder expanded = new StringBuilder();

        // 处理三个颜色分量
        for (int i = 0; i < 3; i++) {
            char current = input.charAt(index);
            if (current == '0') {
                // 当前分量是00的情况
                expanded.append("00");
                index++;
            } else {
                // 正常分量处理（可能包含补零）
                if (index + 1 < length) {
                    expanded.append(current).append(input.charAt(index + 1));
                    index += 2;
                } else {
                    // 最后一个字符单独处理，补零
                    expanded.append(current).append('0');
                    index += 2;
                }
            }
        }

        return "0x" + expanded.toString();
    }
}
