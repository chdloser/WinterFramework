package jayxy.winterframewrok.beans;
/**
 * Bean的元信息定义
 */
public class BeanDefinition {
    // Bean的类型（Class对象）
    private final Class<?> beanClass;
    // Bean的名称（在容器中的唯一标识）
    private final String beanName;

    public BeanDefinition(Class<?> beanClass, String beanName) {
        this.beanClass = beanClass;
        this.beanName = beanName;
    }

    // Getter方法
    public Class<?> getBeanClass() {
        return beanClass;
    }

    public String getBeanName() {
        return beanName;
    }
}