package jayxy.winterframewrok.aop;


import jayxy.winterframewrok.aop.advice.Advisor;
import jayxy.winterframewrok.aop.advice.AfterAdvice;
import jayxy.winterframewrok.aop.advice.BeforeAdvice;
import jayxy.winterframewrok.aop.pointcut.AspectJExpressionPointcut;
import jayxy.winterframewrok.aop.proxy.DynamicAopProxy;
import jayxy.winterframewrok.beans.BeanFactory;
import jayxy.winterframewrok.annotation.*;
import jayxy.winterframewrok.util.ReflectionUtils;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

/**
 * AOP代理创建器：解析@Aspect切面、生成通知器、为Bean创建代理
 */
public class AopProxyCreator {

    private final BeanFactory beanFactory;
    private final List<Advisor> advisors = new ArrayList<>();

    public AopProxyCreator(BeanFactory beanFactory) {
        this.beanFactory = beanFactory;
        parseAspects(); // 初始化时解析所有切面
    }

    /**
     * 解析容器中所有@Aspect标记的切面类，生成Advisor
     */
    private void parseAspects() {
        // 遍历容器中所有单例Bean
        for (String beanName : beanFactory.getSingletonNames()) {
            Object bean = beanFactory.getBean(beanName);
            Class<?> beanClass = bean.getClass();
            if (beanClass.isAnnotationPresent(Aspect.class)) {
                // 解析切面类中的切入点和通知
                parseAdvisorFromAspect(bean, beanClass);
            }
        }
    }

    /**
     * 从切面类中解析切入点和通知，生成Advisor
     */
    private void parseAdvisorFromAspect(Object aspectBean, Class<?> aspectClass) {
        Method[] methods = aspectClass.getDeclaredMethods();
        Method pointcutMethod = null;
        String pointcutExpression = null;

        // 1. 查找@Pointcut标记的切入点方法
        for (Method method : methods) {
            if (method.isAnnotationPresent(jayxy.winterframewrok.annotation.Pointcut.class)) {
                pointcutMethod = method;
                pointcutExpression = method.getAnnotation(jayxy.winterframewrok.annotation.Pointcut.class).value();
                break;
            }
        }

        if (pointcutMethod == null) {
            throw new IllegalArgumentException("切面类" + aspectClass.getName() + "必须定义@Pointcut");
        }

        // 2. 解析@Before和@After通知
        for (Method method : methods) {
            if (method.isAnnotationPresent(Before.class)) {
                // 前置通知：创建Advisor
                jayxy.winterframewrok.aop.pointcut.Pointcut pointcut = new AspectJExpressionPointcut(pointcutExpression);
                BeforeAdvice advice = (targetMethod, args, target) ->
                        ReflectionUtils.invokeMethod(method, aspectBean, targetMethod, args, target);
                advisors.add(new Advisor(pointcut, advice));
            } else if (method.isAnnotationPresent(After.class)) {
                // 后置通知：创建Advisor
                jayxy.winterframewrok.aop.pointcut.Pointcut pointcut = new AspectJExpressionPointcut(pointcutExpression);
                AfterAdvice advice = (targetMethod, args, target, returnValue) ->
                        ReflectionUtils.invokeMethod(method, aspectBean, targetMethod, args, target, returnValue);
                advisors.add(new Advisor(pointcut, advice));
            }
        }
    }

    /**
     * 为Bean创建代理（如果需要增强）
     * @param bean 目标Bean
     * @return 代理对象或原Bean
     */
    public Object wrapIfNecessary(Object bean) {
        Class<?> beanClass = bean.getClass();
        // 判断Bean是否需要被代理（是否有匹配的切入点）
        boolean needProxy = advisors.stream()
                .anyMatch(advisor -> hasMatchingMethod(advisor.getPointcut(), beanClass));

        if (needProxy) {
            Class<?>[] interfaces = beanClass.getInterfaces();
            if (interfaces.length == 0) {
                throw new IllegalStateException("目标类" + beanClass.getName() + "未实现接口，无法使用JDK代理");
            }
            Advisor[] advisorArray = advisors.toArray(new Advisor[0]);
            return new DynamicAopProxy(bean, advisorArray).getProxy();

        }
        return bean;
    }

    /**
     * 判断类中是否有方法匹配切入点
     */
    private boolean hasMatchingMethod(jayxy.winterframewrok.aop.pointcut.Pointcut pointcut, Class<?> beanClass) {
        Method[] methods = beanClass.getDeclaredMethods();
        for (Method method : methods) {
            if (pointcut.matches(method, beanClass)) {
                return true;
            }
        }
        return false;
    }
}