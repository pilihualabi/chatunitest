目标方法是`${method_sig}`，属于目标类`${class_name}`，它们的信息是：
```${full_fm}```。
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
您需要覆盖的路径是：
<#if minPaths?has_content>
    ```
    //import sentence...
    public class MethodTest {
    <#list minPaths as path>
        @Test
        public void methodTest${path_index+1}(){//覆盖路径条件：${path}

        }
    </#list>

    }
    ```
</#if>