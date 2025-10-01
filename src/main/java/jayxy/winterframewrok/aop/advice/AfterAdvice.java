package jayxy.winterframewrok.aop.advice;

import java.lang.reflect.Method;

/**
 * 后置通知：目标方法执行后执行（无论是否异常）
 */
public interface AfterAdvice extends Advice {
    /**
     * @param method 目标方法
     * @param args 目标方法参数
     * @param target 目标对象
     * @param returnValue 目标方法返回值
     */
    void after(Method method, Object[] args, Object target, Object returnValue);
}