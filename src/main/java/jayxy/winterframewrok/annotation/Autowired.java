package jayxy.winterframewrok.annotation;

import java.lang.annotation.*;

/**
 * 依赖注入
 */
@Target({ElementType.FIELD, ElementType.CONSTRUCTOR}) // 字段或构造方法
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface Autowired {
}