package com.example.plantmarket.Utils;

import java.util.regex.Pattern;

public class SqlInjectionDetetorUtil {

    // 正则表达式用于检测潜在的 SQL 注入攻击
    // 请注意，这只是一个示例，并不能覆盖所有情况
    private static final String SQL_INJECTION_PATTERN =
            "(--)|" +          // 注释
                    "(/\\*.*?\\*/)|" + // 多行注释
                    "(\\b(SELECT|UPDATE|DELETE|INSERT|DROP|GRANT|REVOKE|UNION|ALTER|CREATE|EXEC|EXECUTE)\\b)|" + // SQL 关键字
                    "(\\b(OR|AND)\\b.*?\\b(\\S+)=\\S+)|" + // 条件语句
                    "(;)|" +            // SQL 语句分隔符
                    "(\\b(LIKE|ON|DECLARE|MERGE)\\b)"+ // 其他潜在危险函数
                    "(\\b(LOAD_FILE|sys_eval)\\b)"+
                    "(@\\w+)"+
                    "(\\b(CALL)\\b)"+
                    "(\\b(LIKE|REGEXP)\\b)"+
                    "(EXEC(?:UTE)? IMMEDIATE)"+
                    "(#)" +               // 哈希符号后跟换行表示 MySQL 单行注释
                    "(/\\*\\*/)" +         // 空的多行注释，可能用于混淆
                    "(\\|\\|)" +           // MySQL 逻辑运算符，可能用于分割语句
                    "(\\b(CONVERT|CAST|HEX)\\b)"+
                    "(\\b(DATABASE|SCHEMA|USER|CURRENT_USER)\\b)"+
                    "(\\b(EXEC MASTER\\.\\.\\.|xp_cmdshell)\\b)"+
                    "(\\b(BEGIN TRY|BEGIN CATCH)\\b)";

    private static final Pattern pattern = Pattern.compile(SQL_INJECTION_PATTERN, Pattern.CASE_INSENSITIVE);

    /**
     * 检测输入的字符串是否可能包含 SQL 注入攻击。
     *
     * @param input 需要检测的字符串
     * @return 如果可能包含 SQL 注入攻击则返回 true，否则返回 false
     */
    public static boolean detectSqlInjection(String input) {
        if (input == null) {
            return false;
        }
        return pattern.matcher(input).find();
    }

    public static void main(String[] args) {

    }
}
