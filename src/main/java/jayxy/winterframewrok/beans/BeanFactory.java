package jayxy.winterframewrok.beans;

import jayxy.winterframewrok.annotation.Autowired;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Bean工厂，负责Bean的注册、实例化和依赖注入
 */
public class BeanFactory extends BeanRegistry {
    // 存储BeanDefinition：key=beanName，value=BeanDefinition
    private final Map<String, BeanDefinition> beanDefinitions = new ConcurrentHashMap<>();

    /**
     * 注册BeanDefinition到工厂
     */
    public void registerBeanDefinition(String beanName, BeanDefinition beanDefinition) {
        if (beanDefinitions.containsKey(beanName)) {
            throw new RuntimeException("Bean definition for '" + beanName + "' already exists");
        }
        beanDefinitions.put(beanName, beanDefinition);
    }

    /**
     * 获取Bean实例（核心方法）
     * 逻辑：先从单例池获取，不存在则创建并注入依赖，再存入单例池
     */
    public Object getBean(String beanName) {
        // 1. 先从单例池获取
        Object bean = getSingleton(beanName);
        if (bean != null) {
            return bean;
        }

        // 2. 单例池不存在，创建Bean
        BeanDefinition beanDefinition = beanDefinitions.get(beanName);
        if (beanDefinition == null) {
            throw new RuntimeException(beanName);
        }
        bean = createBean(beanDefinition);

        // 3. 创建后存入单例池
        registerSingleton(beanName, bean);
        return bean;
    }

    /**
     * 按类型获取Bean（简化：假设同类型只有一个Bean）
     */
    public <T> T getBean(Class<T> requiredType) {
        // 遍历所有BeanDefinition，找到类型匹配的Bean
        for (String beanName : beanDefinitions.keySet()) {
            BeanDefinition bd = beanDefinitions.get(beanName);
            if (requiredType.isAssignableFrom(bd.getBeanClass())) {
                return requiredType.cast(getBean(beanName));
            }
        }
        //没有，找到抛出异常
        throw new RuntimeException(requiredType.getName()+" not found");
    }

    /**
     * 创建Bean实例并完成依赖注入（核心逻辑）
     */
    private Object createBean(BeanDefinition beanDefinition) {
        Class<?> beanClass = beanDefinition.getBeanClass();
        try {
            // 1. 实例化Bean（调用无参构造方法）
            Object bean = beanClass.getDeclaredConstructor().newInstance();

            // 2. 依赖注入（处理@Autowired注解的字段）
            injectDependencies(bean);

            return bean;
        } catch (Exception e) {
            throw new RuntimeException("Failed to create bean: " + beanDefinition.getBeanName(), e);
        }
    }

    /**
     * 依赖注入：为Bean的@Autowired字段注入依赖
     */
    private void injectDependencies(Object bean) {
        // 获取Bean的所有字段
        Field[] fields = bean.getClass().getDeclaredFields();
        for (Field field : fields) {
            // 只处理标记@Autowired的字段
            if (field.isAnnotationPresent(Autowired.class)) {
                // 允许访问私有字段
                field.setAccessible(true);
                Class<?> dependencyType = field.getType();
                try {
                    // 递归获取依赖的Bean（依赖Bean会先被创建）
                    Object dependency = getBean(dependencyType);
                    // 注入依赖
                    field.set(bean, dependency);
                } catch (Exception e) {
                    throw new RuntimeException("Failed to inject dependency for field: " + field.getName(), e);
                }
            }
        }
    }

    /**
     * 判断是否包含指定名称的BeanDefinition
     */
    public boolean containsBeanDefinition(String beanName) {
        return beanDefinitions.containsKey(beanName);
    }
}