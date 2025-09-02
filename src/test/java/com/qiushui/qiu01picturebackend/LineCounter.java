package com.qiushui.qiu01picturebackend;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class LineCounter {
    // 要统计的文件后缀 - 优化初始化方式
    private static final List<String> INCLUDE_EXTENSIONS;

    static {
        // 静态初始化块，确保静态变量正确初始化
        INCLUDE_EXTENSIONS = Arrays.asList(
                "java", "vue", "ts", "js", "tsx", "jsx", "html", "css", "scss"
        );
    }

    // 要排除的目录（可根据需要添加）
    private static final List<String> EXCLUDE_DIRS = Arrays.asList(
            "node_modules", "target", "dist", ".git", ".idea"
    );

    public static void main(String[] args) {
        // 要统计的目录列表
        List<String> directoryList = new ArrayList<>();
        directoryList.add("E:\\code_repo\\qiu-01-picture\\qiu-01-picture-backend\\src\\main\\java");
        directoryList.add("E:\\code_repo\\qiu-01-picture\\qiu-01-picture-frontend\\src");

        try {
            System.out.println("统计开始...");
            long totalLines = 0L;
            for (String directoryPath : directoryList) {
                Path path = Paths.get(directoryPath);
                if (!Files.exists(path)) {
                    System.err.println("目录不存在：" + directoryPath);
                    continue;
                }
                long currentDirLines = countLines(path);
                System.out.println(directoryPath + "：非空行总数 = " + currentDirLines + " 行");
                totalLines += currentDirLines;
            }
            System.out.println("======================");
            System.out.println("所有目录总计非空行：" + totalLines + " 行");

        } catch (IOException e) {
            System.err.println("统计失败：" + e.getMessage());
            e.printStackTrace();
        }
    }

    private static long countLines(Path rootDir) throws IOException {
        final long[] totalLines = {0L};

        Files.walkFileTree(rootDir, new SimpleFileVisitor<Path>() {
            @Override
            public FileVisitResult preVisitDirectory(Path dir, BasicFileAttributes attrs) throws IOException {
                // 跳过需要排除的目录
                String dirName = dir.getFileName().toString();
                if (EXCLUDE_DIRS.contains(dirName)) {
                    return FileVisitResult.SKIP_SUBTREE;
                }
                return FileVisitResult.CONTINUE;
            }

            @Override
            public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) throws IOException {
                // 检查文件是否为我们需要统计的类型
                String fileName = file.getFileName().toString();
                int dotIndex = fileName.lastIndexOf('.');
                if (dotIndex > 0) {
                    String extension = fileName.substring(dotIndex + 1).toLowerCase();
                    if (INCLUDE_EXTENSIONS.contains(extension)) {
                        // 统计该文件的非空行
                        long lines = countNonEmptyLines(file);
                        totalLines[0] += lines;
                        // 调试时可以打开，查看每个文件的统计结果
                        // System.out.println(file + "：" + lines + " 行");
                    }
                }
                return FileVisitResult.CONTINUE;
            }

            @Override
            public FileVisitResult visitFileFailed(Path file, IOException exc) throws IOException {
                System.err.println("无法访问文件：" + file + "，原因：" + exc.getMessage());
                return FileVisitResult.CONTINUE;
            }
        });

        return totalLines[0];
    }

    // 统计单个文件的非空行
    private static long countNonEmptyLines(Path file) throws IOException {
        long count = 0;
        try (BufferedReader reader = Files.newBufferedReader(file)) {
            String line;
            while ((line = reader.readLine()) != null) {
                // 过滤空行和只包含空白字符的行
                if (line.trim().length() > 0) {
                    count++;
                }
            }
        }
        return count;
    }
}