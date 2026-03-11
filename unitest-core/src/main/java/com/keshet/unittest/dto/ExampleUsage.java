package com.keshet.unittest.dto;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

/**
 * ExampleUsage类用于封装一个Java类的示例用法信息，包括类名和方法使用情况
 * 提供从指定路径加载示例用法数据的方法，以及获取特定方法的最短使用示例的方法
 */
public class ExampleUsage {
    public String className;
    public Map<String, List<String>> methodUsages;
    public static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();

    public ExampleUsage(Path examplePath, String className) {
        this.className = className;
        this.methodUsages  = loadUsages(examplePath, className);
    }

    public Map<String, List<String>> loadUsages(Path path, String name) {
        // read examplePath and load methodUsages
        Map<String, List<String>> usages = null;
        if (!path.toFile().exists()) {
            return null;
        }
        try {
            usages = (Map<String, List<String>>) GSON.fromJson(new String(Files.readAllBytes(path), StandardCharsets.UTF_8), Map.class).get(name);
        } catch (Exception e) {
            throw new RuntimeException("In ExampleUsage.loadUsages: " + e);
        }
        return usages;
    }

    public String getShortestUsage(String methodSig) {
        if (methodUsages == null) {
            return null;
        }
        // sort the list and return the shortest usage of the list
        if (methodUsages.containsKey(methodSig)) {
            List<String> usages = methodUsages.get(methodSig);
            usages.sort((a, b) -> a.length() - b.length());
            return usages.get(0);
        } else {
            return null;
        }
    }
}
