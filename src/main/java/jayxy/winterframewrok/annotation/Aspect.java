package jayxy.winterframewrok.annotation;

import java.lang.annotation.*;

/**
 * 标记 AOP 切面类
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Component // 切面类本身也是Bean，需被容器管理
public @interface Aspect {
}