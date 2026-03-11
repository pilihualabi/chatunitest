package com.keshet.unittest.api.impl;

import org.apache.maven.project.MavenProject;
import com.keshet.unittest.api.Project;

import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

/**
 * 实现了Project接口，封装了MavenProject对象，并提供了获取项目信息的方法
 * 获取项目的父项目、基目录、打包方式、groupId、artifactId、编译源代码路径、构建产物路径等
 */
public class ProjectImpl implements Project {

    MavenProject project;
    List<String> classPaths;

    public ProjectImpl(MavenProject project) {
        this.project = project;
    }

    public ProjectImpl(MavenProject project, List<String> classPaths) {
        this.project = project;
        this.classPaths = classPaths;
    }

    @Override
    public Project getParent() {
        if (project.getParent() == null) {
            return null;
        }
        return new ProjectImpl(project.getParent());
    }

    @Override
    public File getBasedir() {
        return project.getBasedir();
    }

    @Override
    public String getPackaging() {
        return project.getPackaging();
    }

    @Override
    public String getGroupId() {
        return project.getGroupId();
    }

    @Override
    public String getArtifactId() {
        return project.getArtifactId();
    }

    @Override
    public List<String> getCompileSourceRoots() {
        return project.getCompileSourceRoots();
    }

    @Override
    public Path getArtifactPath() {
        return Paths.get(project.getBuild().getDirectory()).resolve(project.getBuild().getFinalName() + ".jar");
    }

    @Override
    public Path getBuildPath() {
        return Paths.get(project.getBuild().getOutputDirectory());
    }

    @Override
    public List<String> getClassPaths() {
        return this.classPaths;
    }
}
