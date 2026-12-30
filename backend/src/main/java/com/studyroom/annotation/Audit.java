package com.studyroom.annotation;

import java.lang.annotation.*;

/**
 * 操作审计注解（功能5）：标注在需要记录审计日志的方法上
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface Audit {
    /** 操作类型，如 RESERVE / CANCEL / CHECKIN / PERMISSION_CHANGE */
    String operation();
    /** 模块名称 */
    String module() default "";
    /** 操作描述 */
    String detail() default "";
}
