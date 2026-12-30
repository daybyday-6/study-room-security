package com.studyroom.config;

import java.util.regex.Pattern;

/**
 * SQL 注入特征检测工具（功能2）
 * 采用特征匹配 + 敏感字符检测，命中即拦截。
 * 数据库访问统一使用 MyBatis 预编译参数（#{}），从根本上防御注入。
 */
public final class SqlInjectionUtil {

    private SqlInjectionUtil() {}

    // 常见 SQL 注入模式
    private static final Pattern[] INJECTION_PATTERNS = {
            Pattern.compile("(?i)(?:'|\")\\s*(?:or|and)\\s*(?:'|\")?\\d*(?:'|\")?\\s*=\\s*(?:'|\")?\\d*"),
            Pattern.compile("(?i)\\bor\\s+\\d+\\s*=\\s*\\d+"),
            Pattern.compile("(?i)\\bunion\\b[\\s\\S]*\\bselect\\b"),
            Pattern.compile("(?i)\\bselect\\b[\\s\\S]*\\bfrom\\b[\\s\\S]*\\b(information_schema|mysql|sys)\\b"),
            Pattern.compile("(?i)\\b(drop|truncate)\\b\\s+table\\b"),
            Pattern.compile("(?i)\\binsert\\b\\s+into\\b[\\s\\S]*\\bvalues\\b"),
            Pattern.compile("(?i)\\bdelete\\b\\s+from\\b"),
            Pattern.compile("(?i)\\bupdate\\b[\\s\\S]*\\bset\\b[\\s\\S]*\\bwhere\\b"),
            Pattern.compile("(?i)(?:;|')\\s*(?:drop|delete|update|insert|select|alter|create)\\b"),
            Pattern.compile("(?i)\\b(sleep|benchmark|extractvalue|updatexml)\\s*\\("),
            Pattern.compile("(?i)\\bload_file\\s*\\(|\\binto\\s+outfile\\b"),
            Pattern.compile("(?i)--\\s|/\\*|\\*/|#\\s*$"),
            Pattern.compile("(?i)\\bxp_cmdshell\\b|\\bexec\\s*\\(")
    };

    /** 返回命中的注入特征描述，未命中返回 null */
    public static String detect(String value) {
        if (value == null || value.isEmpty()) return null;
        // 先做长度限制，避免超长文本造成正则回溯
        if (value.length() > 2000) value = value.substring(0, 2000);
        for (Pattern p : INJECTION_PATTERNS) {
            if (p.matcher(value).find()) {
                return p.pattern();
            }
        }
        return null;
    }

    /** 是否包含危险字符 */
    public static boolean hasDangerousChar(String value) {
        if (value == null) return false;
        return value.contains("'") || value.contains("\"") || value.contains(";")
                || value.contains("--") || value.contains("/*") || value.contains("=");
    }
}
