package jayxy.winterframewrok.aop.pointcut;

import java.lang.reflect.Method;

/**
 * 切入点接口：判断方法是否需要被增强
 */
public interface Pointcut {
    /**
     * 判断方法是否匹配切入点
     */
    boolean matches(Method method, Class<?> targetClass);
}