package com.keshet.unittest.api.impl;

import com.keshet.unittest.api.Logger;
import com.keshet.unittest.util.format.LogFormatter;

import java.util.logging.ConsoleHandler;
import java.util.logging.Handler;
import java.util.logging.Level;

/**
 * 实现了Logger接口，使用java.util.logging.Logger进行日志记录
 */
public class LoggerImpl implements Logger {

    java.util.logging.Logger log;

    public LoggerImpl() {
        this.log = java.util.logging.Logger.getLogger("ChatUniTest"); //todo
        Handler consoleHandler = new ConsoleHandler();
        consoleHandler.setLevel(Level.ALL);
        consoleHandler.setFormatter(new LogFormatter());
        this.log.addHandler(consoleHandler);
        this.log.setUseParentHandlers(false);
    }

    @Override
    public void info(String msg) {
        log.info(msg);
    }

    @Override
    public void warn(String msg) {
        log.warning(msg);
    }

    @Override
    public void error(String msg) {
        log.severe(msg);
    }

    @Override
    public void debug(String msg) {
        log.config(msg);
    }
}
