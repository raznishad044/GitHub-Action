package com.mct.dms.util.urlutils;

import jakarta.servlet.http.HttpServletRequest;

public class UrlUtils {

    public static String getFrontendBaseUrl(HttpServletRequest request) {
        String scheme = request.getScheme();             // "http" or "https"
        String serverName = request.getServerName();     // "localhost", "192.168.1.x", etc.
        int serverPort = request.getServerPort();        // e.g. 3000

        return scheme + "://" + serverName + ":" + serverPort;
    }
}