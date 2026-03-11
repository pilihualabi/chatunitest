我需要您修复单元测试中的错误，在编译和执行过程中发生了错误。

单元测试是：
```
${unit_test}
```

错误信息是：
```
${error_message}
```

单元测试正在测试类`${class_name}`中的方法`${method_sig}`，
被测试方法及其类的源代码是：
```
${full_fm}
```
<#if other_method_sigs?has_content>
```
其类中其他方法的签名是`${other_method_sigs}`
```
</#if>

请修复错误并返回完整的修复后的单元测试。您可以使用JUnit 5、Mockito 3和反射。不需要解释说明。