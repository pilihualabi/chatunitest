package com.keshet.unittest;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.keshet.unittest.api.Runner;
import com.keshet.unittest.config.Config;
import com.keshet.unittest.api.impl.RunnerImpl;
import com.keshet.unittest.api.impl.SimpleProject;
import com.keshet.unittest.dto.ClassInfo;
import com.keshet.unittest.dto.MethodInfo;
import com.keshet.unittest.parser.ProjectParser;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;

public class UnitestCLI {

    public static void main(String[] args) {
        // Default configuration
        String projectPath = System.getProperty("user.dir");
        String className = null;
        String methodName = null;
        // 从环境变量 CHATUNITEST_API_KEY 读取，也可通过 -apikey 参数覆盖
        String apiKey = System.getenv("UNITEST_API_KEY");
        String url = "http://localhost:11435/v1/";
        List<String> classPaths = new ArrayList<>();

        // Parse command line arguments
        for (int i = 0; i < args.length; i++) {
            switch (args[i]) {
                case "-project":
                    if (i + 1 < args.length)
                        projectPath = args[++i];
                    break;
                case "-class":
                    if (i + 1 < args.length)
                        className = args[++i];
                    break;
                case "-method":
                    if (i + 1 < args.length)
                        methodName = args[++i];
                    break;
                case "-apikey":
                    if (i + 1 < args.length)
                        apiKey = args[++i];
                    break;
                case "-url":
                    if (i + 1 < args.length)
                        url = args[++i];
                    break;
                case "-cp":
                case "-classpath":
                    if (i + 1 < args.length) {
                        String cp = args[++i];
                        Collections.addAll(classPaths, cp.split(File.pathSeparator));
                    }
                    break;
                default:
                    System.out.println("Unknown argument: " + args[i]);
                    printUsage();
                    return;
            }
        }

        if (className == null) {
            System.out.println("Error: Class name is required.");
            printUsage();
            return;
        }

        if (apiKey == null) {
            System.out.println("Warning: API Key not provided. Using placeholder 'sk-placeholder'.");
            apiKey = "sk-placeholder";
        }

        System.out.println("Project Path: " + projectPath);
        System.out.println("Target Class: " + className);
        if (methodName != null) {
            System.out.println("Target Method: " + methodName);
        }

        try {
            run(projectPath, className, methodName, apiKey, url, classPaths);
        } catch (Exception e) {
            System.err.println("[ERROR] Exception in main: " + e.getClass().getName() + ": " + e.getMessage());
            e.printStackTrace(System.err);
        } finally {
            System.out.flush();
            System.err.flush();
        }
    }

    private static void printUsage() {
        System.out.println(
                "Usage: java ChatUnitestCLI -project <path> -class <FullClassName> [-method <methodName>] [-apikey <key>] [-url <apiUrl>] [-cp <classpath>]");
    }

    /**
     * 运行测试生成器的主方法
     */
    public static void run(String projectPath, String className, String methodName, String apiKey,
            String url, List<String> classPaths) throws IOException {
        File basedir = new File(projectPath);
        if (!basedir.exists() || !basedir.isDirectory()) {
            throw new IllegalArgumentException("Project path does not exist or is not a directory: " + projectPath);
        }

        // Assume standard Maven layout for source root
        List<String> srcRoots = new ArrayList<>();
        srcRoots.add(Paths.get(projectPath, "src", "main", "java").toString());

        // Auto-collect classPaths from target/dependency/ (run 'mvn dependency:copy-dependencies' first)
        File depDir = new File(basedir, "target/dependency");
        if (depDir.exists() && depDir.isDirectory()) {
            File[] jars = depDir.listFiles(f -> f.getName().endsWith(".jar"));
            if (jars != null) {
                for (File jar : jars) {
                    String path = jar.getAbsolutePath();
                    if (!classPaths.contains(path)) {
                        classPaths.add(path);
                    }
                }
            }
        } else {
            System.out.println("[WARN] target/dependency not found. Run 'mvn dependency:copy-dependencies' in the target project first.");
        }

        // Add target/classes
        String targetClasses = basedir.getAbsolutePath() + "/target/classes";
        if (new File(targetClasses).exists() && !classPaths.contains(targetClasses)) {
            classPaths.add(targetClasses);
        }

        // Create Project
        SimpleProject project = new SimpleProject(basedir, srcRoots, classPaths);
        project.setArtifactId(basedir.getName());

        // Build Config
        Config config = new Config.ConfigBuilder(project)
                .model("gpt-oss:20b")
                .url(url)
                .apiKeys(new String[] { apiKey })
                .testNumber(1)
                .maxRounds(3)
                .phaseType("default")
                .tmpOutput(basedir.toPath().resolve("chatunitest-info"))
                .testOutput(basedir.toPath().resolve("chatunitest-tests"))
                .build();

        // 1. Parse Project
        System.out.println("Parsing project...");
        ProjectParser parser = new ProjectParser(config);
        parser.parse();

        // 2. Create Runner
        Runner runner = new RunnerImpl(config);

        // 3. Run Generation
        if (methodName != null) {
            runForMethod(config, runner, className, methodName);
        } else {
            System.out.println("Running for class: " + className);
            runner.runClass(className);
        }
    }

    // 保留旧签名作为兼容入口，url 默认 localhost:11435
    public static void run(String projectPath, String className, String methodName, String apiKey,
            List<String> classPaths) throws IOException {
        run(projectPath, className, methodName, apiKey, "http://localhost:11435/v1/", classPaths);
    }

    private static void runForMethod(Config config, Runner runner, String className, String targetMethodName)
            throws IOException {
        // Load ClassInfo to find method signatures
        Path classInfoPath = config.getParseOutput()
                .resolve(className.replace(".", File.separator))
                .resolve("class.json");

        if (!Files.exists(classInfoPath)) {
            System.err.println("Error: Class info not found at " + classInfoPath);
            System.err.println("Make sure the class name is correct and the project was parsed successfully.");
            return;
        }

        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        ClassInfo classInfo = gson.fromJson(new String(Files.readAllBytes(classInfoPath), StandardCharsets.UTF_8),
                ClassInfo.class);

        boolean found = false;

        // 1. Try exact match (for specific overload targeting)
        if (classInfo.methodSigs.containsKey(targetMethodName)) {
            System.out.println("Found exact signature match: " + targetMethodName);
            runMethodBySig(config, runner, className, classInfo, targetMethodName);
            found = true;
        } else {
            // 2. Try name match (run all overloads with this name)
            for (String mSig : classInfo.methodSigs.keySet()) {
                // Check if signature contains the method name
                // Signature format example: "methodName(String, int)"
                String nameInSig = mSig.substring(0, mSig.indexOf('('));

                if (nameInSig.equals(targetMethodName)) {
                    System.out.println("Found matching method by name: " + mSig);
                    runMethodBySig(config, runner, className, classInfo, mSig);
                    found = true;
                }
            }
        }

        if (!found) {
            System.out
                    .println("No method found with name or signature: " + targetMethodName + " in class " + className);
            System.out.println("Available methods:");
            for (String sig : classInfo.methodSigs.keySet()) {
                System.out.println(" - " + sig);
            }
        }
    }

    private static void runMethodBySig(Config config, Runner runner, String className, ClassInfo classInfo, String mSig)
            throws IOException {
        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        String methodId = classInfo.methodSigs.get(mSig);
        Path methodInfoPath = config.getParseOutput()
                .resolve(className.replace(".", File.separator))
                .resolve(methodId + ".json");

        if (Files.exists(methodInfoPath)) {
            MethodInfo methodInfo = gson
                    .fromJson(new String(Files.readAllBytes(methodInfoPath), StandardCharsets.UTF_8), MethodInfo.class);
            System.out.println("[DEBUG] methodInfo.methodSignature = " + methodInfo.methodSignature);
            System.out.println("[DEBUG] classInfo.methodSigs keys = " + classInfo.methodSigs.keySet());
            System.out.println("[DEBUG] historyPath = " + config.getHistoryPath());
            try {
                runner.runMethod(className, methodInfo);
            } catch (Exception e) {
                System.err.println("[ERROR] runner.runMethod failed: " + e.getClass().getName() + ": " + e.getMessage());
                e.printStackTrace(System.err);
            }
        } else {
            System.err.println("Error: Method info file not found for signature: " + mSig);
        }
    }
}
