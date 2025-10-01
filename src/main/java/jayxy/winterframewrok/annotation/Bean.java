package jayxy.winterframewrok.annotation;

import java.lang.annotation.*;

/**
 * 在配置类中手动定义 Bean
 */
@Target(ElementType.METHOD) // 仅用于方法
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface Bean {
    // 指定Bean名称，默认使用方法名
    String value() default "";
}