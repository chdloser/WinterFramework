package jayxy.winterframewrok.annotation;


import java.lang.annotation.*;

/**
 * ：标记类为容器管理的 Bean(单例)
 */
@Target(ElementType.TYPE) // 仅用于类
@Retention(RetentionPolicy.RUNTIME) // 运行时保留，供反射解析
@Documented
public @interface Component {
    // 指定Bean名称，默认空（容器自动生成）
    String value() default "";
}