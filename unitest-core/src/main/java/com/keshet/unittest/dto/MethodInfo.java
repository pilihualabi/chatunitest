package com.keshet.unittest.dto;

import lombok.Data;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 方法的数据传输对象，封装一个Java方法的各种信息，包括方法所属的类名、方法名、方法签名、源代码、参数列表、依赖关系等
 */
@Data
public class MethodInfo {
    public String className;
    public String methodName;
    public String brief;
    public String methodSignature;
    public String sourceCode;
    public boolean useField;
    public boolean isConstructor;
    public boolean isGetSet;
    public boolean isPublic;
    public boolean isBoolean;
    public boolean isAbstract;
    public List<String> parameters;
    public Map<String, Set<String>> dependentMethods;
    public String full_method_info;
    public String method_comment;
    public String method_annotation;

    public MethodInfo(String className, String methodName, String brief, String methodSignature,
                      String sourceCode, List<String> parameters, Map<String, Set<String>> dependentMethods,String full_method_info,String method_comment,String method_annotation ){
        this.className = className;
        this.methodName = methodName;
        this.brief = brief;
        this.methodSignature = methodSignature;
        this.sourceCode = sourceCode;
        this.parameters = parameters;
        this.dependentMethods = dependentMethods;
        this.full_method_info=full_method_info;
        this.method_comment=method_comment;
        this.method_annotation=method_annotation;
    }


}
