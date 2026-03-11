package com.keshet.unittest.util.code;

import com.github.javaparser.StaticJavaParser;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.Modifier;
import com.github.javaparser.ast.body.ClassOrInterfaceDeclaration;
import com.github.javaparser.ast.expr.*;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.keshet.unittest.config.Config;
import com.keshet.unittest.parser.ProjectParser;
import com.keshet.unittest.runner.AbstractRunner;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 合并一个类的所有测试类，生成一个新的测试类，添加suite注解，包含所有测试方法。
 * @author <a href="mailto: sjiahui27@gmail.com">songjiahui</a>
 * @since 2023/7/10 16:47
 **/
public class TestClassMerger {

    private String sourceFullClassName;
    private String sourceClassName;
    private String packageName;
    public static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
    private String targetClassName;
    public Config config;

    public TestClassMerger(Config config, String fullClassName) {
        this.config = config;
        this.sourceFullClassName = fullClassName;
        this.sourceClassName = StaticJavaParser.parseClassOrInterfaceType(fullClassName).getNameAsString();
        this.packageName = StaticJavaParser.parseClassOrInterfaceType(fullClassName).getScope().isPresent()?
                StaticJavaParser.parseClassOrInterfaceType(fullClassName).getScope().get().asString() : "";
    }

    /**
     * 通过添加suite注解的方式进行合并，目前只支持Junit5。
     * @return true if the test class is merged successfully.
     * @throws IOException
     */
    public boolean mergeWithSuite() throws IOException {
        targetClassName = sourceClassName + "_Suite";
        Path testSourcePath = config.getTestOutput().resolve(packageName.replace(".", File.separator));
        if (!Files.exists(testSourcePath)) {
            return false;
        }
        // list the java files and filter the file name start with sourceClassName in directory testPath
        List<String> testNames= findTestByClassName(sourceClassName, testSourcePath);
        if (testNames.isEmpty()) {
            return false;
        }

        CompilationUnit cu = new CompilationUnit();
        cu.setPackageDeclaration(packageName);
        cu.addImport("org.junit.runner.RunWith");
        cu.addImport("org.junit.platform.runner.JUnitPlatform");
        cu.addImport("org.junit.platform.suite.api.SelectClasses");
        ClassOrInterfaceDeclaration classNode = cu.addClass(targetClassName);
        classNode.setModifier(Modifier.Keyword.PUBLIC, true);

        // 为类添加@RunWith注解
        NormalAnnotationExpr runWithAnnotation = new NormalAnnotationExpr();
        runWithAnnotation.setName("RunWith");
        runWithAnnotation.addPair("value", new NameExpr("JUnitPlatform.class"));
        classNode.addAnnotation(runWithAnnotation);

        // 为类添加@SelectClasses注解，并设置其值
        NormalAnnotationExpr selectClassesAnnotation = new NormalAnnotationExpr();
        selectClassesAnnotation.setName("SelectClasses");
        ArrayInitializerExpr array = new ArrayInitializerExpr();
        testNames.forEach(testName -> {
            array.getValues().add(new NameExpr(testName.replace(".java", ".class")));
        });
        MemberValuePair pair = new MemberValuePair("value", array);
        selectClassesAnnotation.getPairs().add(pair);
        classNode.addAnnotation(selectClassesAnnotation);

        deleteRepeatTestFile(Collections.singletonList(targetClassName));

        return export(cu.toString());
    }

    private static List<String> findTestByClassName(String className, Path testSourcePath) throws IOException {
        List<String> testNames = new ArrayList<>();
        Files.list(testSourcePath).forEach(path -> {
            String name = path.getFileName().toString();
            if (name.endsWith(".java") && name.startsWith(className + "_")) {
                testNames.add(name);
            }
        });
        return testNames;
    }

    private void deleteRepeatTestFile(List<String> classNameToDel) {
        List<String> classPaths = ProjectParser.scanSourceDirectory(config.getProject());
        classPaths.forEach(classPath -> {
            String className = classPath.substring(classPath.lastIndexOf(File.separator) + 1, classPath.lastIndexOf("."));
            if(classNameToDel.contains(className)) {
                File classFile = new File(classPath);
                classFile.delete();
            }
        });
    }

    public boolean export(String code) {
        Path testSourcePath = config.getTestOutput().resolve(packageName.replace(".", File.separator));
        Path savePath = testSourcePath.resolve(targetClassName + ".java");
        AbstractRunner.exportTest(code, savePath);
        return true;
    }

}
