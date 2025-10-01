package jayxy.winterframewrok.annotation;

import java.lang.annotation.*;

/**
 * 标记配置类
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Component // 配置类本身也是Bean，可被容器扫描
public @interface Configuration {
}