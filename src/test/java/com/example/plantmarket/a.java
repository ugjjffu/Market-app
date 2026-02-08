package com.example.plantmarket;

import java.io.File;
import java.util.Arrays;

public class a {
    public static void main(String[] args) {
        String directoryPath;

        // 提示用户输入文件夹路径
        System.out.print("请输入文件夹路径: ");
        java.util.Scanner scanner = new java.util.Scanner(System.in);
        directoryPath = scanner.nextLine();
        scanner.close();
        renameFiles(new File(directoryPath));
        System.out.println("重命名完成!");
    }

    public static void renameFiles(File directory) {
        if (!directory.exists() || !directory.isDirectory()) {
            System.err.println("无效的目录路径: " + directory.getAbsolutePath());
            return;
        }

        File[] files = directory.listFiles();
        if (files == null) {
            System.err.println("无法读取目录内容: " + directory.getAbsolutePath());
            return;
        }

        int count = 1; // 用于生成递增的数字

        for (File file : files) {
            if (file.isFile()) {
                String oldFilename = file.getName();
                String extension = "";

                // 获取文件的扩展名
                int dotIndex = oldFilename.lastIndexOf('.');
                if (dotIndex != -1) {
                    extension = oldFilename.substring(dotIndex);
                }

                // 生成新的文件名
                String newFilename = Integer.toString(count++) + extension;

                // 构建新的文件路径
                File newFile = new File(directory, newFilename);

                // 重命名文件
                if (file.renameTo(newFile)) {
                    System.out.println("Renamed: " + oldFilename + " -> " + newFilename);
                } else {
                    System.err.println("Error renaming file: " + oldFilename);
                }
            }
        }
    }
}