package jayxy.winterframewrok.annotation;

import java.lang.annotation.*;

/**
 * AOP 前置通知
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface Before {
    // 引用切入点表达式（如"pointcutMethod()"或直接写表达式）
    String value();
}
