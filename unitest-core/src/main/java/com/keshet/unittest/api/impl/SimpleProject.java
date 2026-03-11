package com.keshet.unittest.api.impl;

import com.keshet.unittest.api.Project;

import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

/**
 * 一个简单的Project实现类，用于测试和演示目的
 * 该类不依赖于MavenProject，可以直接创建和使用
 */
public class SimpleProject implements Project {

    // 项目的基本目录
    private File basedir;
    // 编译源代码的根目录列表，通常是 src/main/java
    private List<String> compileSourceRoots;
    // 项目编译时的类路径列表，包含项目依赖的库和其他资源
    private List<String> classPaths;
    // 构建输出目录，通常是 target/classes
    private Path buildPath;
    // 项目构建后生成的 artifact 文件路径，通常是 target/project.jar
    private Path artifactPath;
    // 项目的 groupId 和 artifactId，默认值可以根据需要进行修改
    private String groupId;
    private String artifactId;

    public SimpleProject(File basedir, List<String> compileSourceRoots, List<String> classPaths) {
        this.basedir = basedir;
        this.compileSourceRoots = compileSourceRoots;
        this.classPaths = classPaths;
        // Default assumptions, can be customized if needed
        this.buildPath = Paths.get(basedir.getAbsolutePath(), "target", "classes");
        this.artifactPath = Paths.get(basedir.getAbsolutePath(), "target", "project.jar");
        this.groupId = "com.example";
        this.artifactId = "my-project";
    }

    @Override
    public Project getParent() {
        return null; // No parent for simple project
    }

    @Override
    public File getBasedir() {
        return basedir;
    }

    @Override
    public String getPackaging() {
        return "jar";
    }

    @Override
    public String getGroupId() {
        return groupId;
    }

    @Override
    public String getArtifactId() {
        return artifactId;
    }

    @Override
    public List<String> getCompileSourceRoots() {
        return compileSourceRoots;
    }

    @Override
    public Path getArtifactPath() {
        return artifactPath;
    }

    @Override
    public Path getBuildPath() {
        return buildPath;
    }

    @Override
    public List<String> getClassPaths() {
        return classPaths;
    }

    public void setGroupId(String groupId) {
        this.groupId = groupId;
    }

    public void setArtifactId(String artifactId) {
        this.artifactId = artifactId;
    }
}
