package jayxy.winterframewrok.aop.proxy;

import jayxy.winterframewrok.aop.advice.Advisor;
import jayxy.winterframewrok.aop.advice.AfterAdvice;
import jayxy.winterframewrok.aop.advice.BeforeAdvice;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;

/**
 * JDK动态代理实现（基于接口）
 */
public class DynamicAopProxy implements AopProxy, InvocationHandler {

    private final Object target;       // 目标对象
    private final Advisor[] advisors;  // 通知器数组

    public DynamicAopProxy(Object target, Advisor[] advisors) {
        this.target = target;
        this.advisors = advisors;
    }

    @Override
    public Object getProxy() {
        // 生成代理对象（基于目标类实现的接口）
        return Proxy.newProxyInstance(
                target.getClass().getClassLoader(),
                target.getClass().getInterfaces(),
                this
        );
    }

    /**
     * 代理逻辑：执行通知 + 目标方法
     */
    @Override
    public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
        // 1. 执行前置通知
        for (Advisor advisor : advisors) {
            if (advisor.getPointcut().matches(method, target.getClass())
                    && advisor.getAdvice() instanceof BeforeAdvice) {
                ((BeforeAdvice) advisor.getAdvice()).before(method, args, target);
            }
        }

        // 2. 执行目标方法
        Object returnValue = method.invoke(target, args);

        // 3. 执行后置通知
        for (Advisor advisor : advisors) {
            if (advisor.getPointcut().matches(method, target.getClass())
                    && advisor.getAdvice() instanceof AfterAdvice) {
                ((AfterAdvice) advisor.getAdvice()).after(method, args, target, returnValue);
            }
        }

        return returnValue;
    }
}
