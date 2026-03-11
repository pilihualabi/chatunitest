package com.keshet.unittest.api.impl;

import com.keshet.unittest.api.Logger;
import com.keshet.unittest.api.Project;
import com.keshet.unittest.api.Task;
import lombok.Data;
import com.keshet.unittest.config.Config;
import com.keshet.unittest.parser.ProjectParser;

import com.keshet.unittest.api.PreProcess;

import java.nio.file.Path;

/**
 * 实现了PreProcess接口，负责解析项目的类信息
 * 完成环境自检、逻辑过滤等预处理工作
 */
@Data
public class PreProcessorImpl implements PreProcess {

    ProjectParser parser;

    Project project;
    Path parseOutput;
    Logger log;

    Config config;

    public PreProcessorImpl(ProjectParser parser, Project project, Path parseOutput, Logger log) {
        this.parser = parser;
        this.project = project;
        this.parseOutput = parseOutput;
        this.log = log;
        this.config = ProjectParser.config;
    }

    @Override
    public void process() {
        this.parse();
    }

    public void parse() {
        try {
            Task.checkTargetFolder(project);
        } catch (RuntimeException e) {
            getLog().error(e.toString());
            return;
        }
        if (project.getPackaging().equals("pom")) {
            log.info(String.format("\n==========================\n[%s] Skip pom-packaging ...", config.pluginSign));
            return;
        }
        if (!parseOutput.toFile().exists()) {
            log.info(String.format("\n==========================\n[%s] Parsing class info ...", config.pluginSign));
            parser.parse();
            log.info(String.format("\n==========================\n[%s] Parse finished", config.pluginSign));
        } else {
            log.info(String.format("\n==========================\n[%s] Parse output already exists, skip parsing!", config.pluginSign));
        }
    }
}
