package com.mct.dms.entities;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class AuditFileLogger {

    private static final Logger logger = LoggerFactory.getLogger("com.mct.dms.audit");

    public static void log(String message) {
        logger.info(message);
    }
}
