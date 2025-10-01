package jayxy.winterframewrok.aop.advice;

import java.lang.reflect.Method;

public interface BeforeAdvice extends Advice{
    /**
     * @param method 目标方法
     * @param args 目标方法参数
     * @param target 目标对象
     */
    void before(Method method, Object[] args, Object target);
}
