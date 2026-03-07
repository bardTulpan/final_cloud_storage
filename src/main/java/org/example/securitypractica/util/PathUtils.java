package org.example.securitypractica.util;

import org.example.securitypractica.exception.InvalidPathException;

public class PathUtils {

    public static String checkSecurity(String path) {
        if (path == null || path.isBlank()) return "";
        validatePathSafety(path);
        String res = path.startsWith("/") ? path.substring(1) : path;
        return res.replaceAll("/{2,}", "/");
    }

    public static void validatePathSafety(String path) {
        if (path.contains("..")) throw new InvalidPathException("Security violation");
    }

    public static String getFileNameFromPath(String path) {
        String c = path.endsWith("/") ? path.substring(0, path.length() - 1) : path;
        return c.substring(c.lastIndexOf("/") + 1);
    }

    public static String getParentPath(String path) {
        String t = path.endsWith("/") ? path.substring(0, path.length() - 1) : path;
        int last = t.lastIndexOf("/");
        return (last == -1) ? "" : path.substring(0, last + 1);
    }

    public static String normalizeDirectoryPath(String path) {
        String n = checkSecurity(path);
        return (n.isEmpty() || n.endsWith("/")) ? n : n + "/";
    }

    public static String getUserRootPath(Long userId) {
        return "user-" + userId + "-files/";
    }

    public static String determineFileName(String path) {
        if (path == null || path.isEmpty() || path.equals("/")) return "root.zip";
        String cleanPath = path.endsWith("/") ? path.substring(0, path.length() - 1) : path;
        String name = cleanPath.substring(cleanPath.lastIndexOf("/") + 1);
        return path.endsWith("/") ? name + ".zip" : name;
    }
}
