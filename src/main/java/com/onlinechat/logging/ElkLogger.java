package com.onlinechat.logging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ElkLogger {
    private final static Logger logger = LoggerFactory.getLogger("elk.logger");
    public static Logger get() {
        return logger;
    }
}
