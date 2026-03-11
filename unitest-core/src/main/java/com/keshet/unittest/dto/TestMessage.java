package com.keshet.unittest.dto;


import lombok.Data;

import java.util.List;

/**
 * @className: ErrorMessage
 * @description: 包括编译错误、运行时错误和覆盖率问题等测试相关的错误信息
 */
@Data
public class TestMessage {
    private ErrorType errorType;
    private List<String> errorMessage;

    public enum ErrorType {
        COMPILE_ERROR,
        RUNTIME_ERROR,
        COVERAGE_ISSUE
    }
}
