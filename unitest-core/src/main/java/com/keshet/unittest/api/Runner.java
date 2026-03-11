package com.keshet.unittest.api;

import com.keshet.unittest.dto.MethodInfo;

public interface Runner {

    public void runClass(String fullClassName);

    public void runMethod(String fullClassName, MethodInfo methodInfo);
}