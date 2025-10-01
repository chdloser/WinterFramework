package jayxy.winterframewrok.annotation;

import java.lang.annotation.*;

/**
 * AOP 后置通知
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface After {
    // 引用切入点表达式
    String value();
}
