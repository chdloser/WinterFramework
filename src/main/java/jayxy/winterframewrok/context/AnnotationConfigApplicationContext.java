package jayxy.winterframewrok.context;


import jayxy.winterframewrok.annotation.Bean;
import jayxy.winterframewrok.annotation.Component;
import jayxy.winterframewrok.annotation.Configuration;
import jayxy.winterframewrok.beans.BeanDefinition;
import jayxy.winterframewrok.beans.BeanFactory;
import jayxy.winterframewrok.util.ClassScanner;

import java.lang.reflect.Method;
import java.util.Set;

/**
 * 基于注解的应用上下文，实现包扫描、Bean注册和容器初始化
 */
public class AnnotationConfigApplicationContext{

    // 依赖BeanFactory处理Bean的创建和依赖注入
    private final BeanFactory beanFactory = new BeanFactory();
    // 扫描的基础包路径
    private final String basePackage;

    /**
     * 构造方法：指定扫描的基础包
     */
    public AnnotationConfigApplicationContext(String basePackage) {
        this.basePackage = basePackage;
        this.refresh(); // 初始化容器
    }

    /**
     * 初始化容器：扫描类 -> 注册Bean -> 处理配置类@Bean方法
     */
    public void refresh() {
        try {
            // 1. 扫描指定包下的所有类
            Set<Class<?>> scannedClasses = ClassScanner.scan(basePackage);

            // 2. 注册@Component标记的Bean和@Configuration配置类
            registerComponents(scannedClasses);

            // 3. 处理@Configuration类中的@Bean方法，注册Bean
            registerBeansFromConfigurationClasses();

        } catch (Exception e) {
            throw new RuntimeException("ApplicationContext refresh failed", e);
        }
    }

    /**
     * 注册被@Component标记的类（包括@Configuration，因为@Configuration继承了@Component）
     */
    private void registerComponents(Set<Class<?>> scannedClasses) {
        for (Class<?> clazz : scannedClasses) {
            // 只处理标记了@Component的类
            if (clazz.isAnnotationPresent(Component.class)) {
                Component component = clazz.getAnnotation(Component.class);
                // 生成Bean名称：优先使用@Component的value，否则用类名首字母小写
                String beanName = component.value().isEmpty()
                        ? decapitalize(clazz.getSimpleName())
                        : component.value();

                // 创建BeanDefinition并注册到BeanFactory
                BeanDefinition beanDefinition = new BeanDefinition(clazz, beanName);
                beanFactory.registerBeanDefinition(beanName, beanDefinition);
            }
        }
    }

    /**
     * 处理@Configuration类中的@Bean方法，注册方法返回的Bean
     */
    private void registerBeansFromConfigurationClasses() {
        // 遍历所有已注册的BeanDefinition，筛选出@Configuration类
        for (String beanName : beanFactory.getSingletonNames()) {
            Object bean = beanFactory.getBean(beanName);
            Class<?> clazz = bean.getClass();

            if (clazz.isAnnotationPresent(Configuration.class)) {
                // 处理配置类中的@Bean方法
                Method[] methods = clazz.getDeclaredMethods();
                for (Method method : methods) {
                    if (method.isAnnotationPresent(Bean.class)) {
                        registerBeanFromMethod(bean, method);
                    }
                }
            }
        }
    }

    /**
     * 从@Bean方法注册Bean
     * @param configInstance 配置类实例（已实例化的Bean）
     * @param method @Bean标记的方法
     */
    private void registerBeanFromMethod(Object configInstance, Method method) {
        Bean beanAnnotation = method.getAnnotation(Bean.class);
        // 生成Bean名称：优先使用@Bean的value，否则用方法名
        String beanName = beanAnnotation.value().isEmpty()
                ? method.getName()
                : beanAnnotation.value();

        try {
            // 调用@Bean方法获取Bean实例（可能依赖其他Bean，此时BeanFactory已初始化基础Bean）
            Object beanInstance = method.invoke(configInstance);
            if (beanInstance == null) {
                throw new RuntimeException("@Bean method '" + method.getName() + "' returned null");
            }

            // 创建BeanDefinition（类型为方法返回值类型）
            Class<?> beanType = method.getReturnType();
            BeanDefinition beanDefinition = new BeanDefinition(beanType, beanName);

            // 注册BeanDefinition，并直接将实例存入单例池（因为已通过方法调用创建）
            beanFactory.registerBeanDefinition(beanName, beanDefinition);
            beanFactory.registerSingleton(beanName, beanInstance);

        } catch (Exception e) {
            throw new RuntimeException("Failed to register bean from method: " + method.getName(), e);
        }
    }

    /**
     * 根据名称获取Bean
     */
    public Object getBean(String beanName) {
        return beanFactory.getBean(beanName);
    }

    /**
     * 根据类型获取Bean
     */
    public <T> T getBean(Class<T> requiredType) {
        return beanFactory.getBean(requiredType);
    }

    // 类名首字母小写（简化版，实际可使用Introspector）
    private String decapitalize(String className) {
        if (className == null || className.isEmpty()) {
            return className;
        }
        char firstChar = className.charAt(0);
        return Character.isUpperCase(firstChar)
                ? Character.toLowerCase(firstChar) + className.substring(1)
                : className;
    }
}
