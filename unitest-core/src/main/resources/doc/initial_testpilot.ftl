目标方法是`${method_sig}`，属于目标类`${class_name}`，
<#if method_invocation_codes_outerclass?has_content>
    以下是项目中调用目标方法的现有代码示例。
    这些代码片段可以作为理解方法在上下文中如何使用的参考。
    <#list method_invocation_codes_outerclass as invoke_code>
        ```
        ${invoke_code}
        ```
    </#list>
<#elseif method_invocation_codes_innerclass?has_content>
    以下是目标类中调用目标方法的现有代码示例。
    这些代码片段可以作为理解方法在上下文中如何使用的参考，
    请注意，在调用方法之前，您应该初始化目标类对象。
    <#list method_invocation_codes_innerclass as invoke_code>
        ```
        ${invoke_code}
        ```
    </#list>
</#if>
目标方法的信息是：
```${full_fm}```。
<#if java_doc?has_content>
    目标方法的JavaDoc是：
    ```${java_doc}```
</#if>
<#if other_method_sigs?has_content>
    目标类中其他方法的签名是`${other_method_sigs}`。
</#if>
<#list c_deps?keys as key>
    依赖类`${key}`的简要信息是：
    ```${c_deps[key]}```。
</#list>
<#list m_deps?keys as key>
    依赖类`${key}`的简要信息是：
    ```${m_deps[key]}```。
</#list>