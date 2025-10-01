package jayxy.winterframewrok.annotation;

import java.lang.annotation.*;

/**
 * 定义切入点表达式
 */
@Target(ElementType.METHOD) // 用于无参方法，作为切入点标识
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface Pointcut {
    // 切入点表达式（简化版，支持execution语法）
    String value();
}
