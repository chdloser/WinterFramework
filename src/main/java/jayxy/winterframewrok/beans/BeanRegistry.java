package jayxy.winterframewrok.beans;

import java.util.HashMap;
import java.util.Map;

public class BeanRegistry {
    // 单例池：key=beanName，value=bean实例
    private final Map<String, Object> singletonObjects = new HashMap<>();

    /**
     * 注册单例Bean到单例池
     */
    public void registerSingleton(String beanName, Object singletonObject) {
        if (singletonObjects.containsKey(beanName)) {
            throw new RuntimeException("Bean named '" + beanName + "' already exists");
        }
        singletonObjects.put(beanName, singletonObject);
    }

    /**
     * 从单例池获取单例Bean
     */
    public Object getSingleton(String beanName) {
        return singletonObjects.get(beanName);
    }

    /**
     * 判断单例池是否包含指定Bean
     */
    public boolean containsSingleton(String beanName) {
        return singletonObjects.containsKey(beanName);
    }

    /**
     * 获取所有单例Bean的名称
     */
    public String[] getSingletonNames() {
        return singletonObjects.keySet().toArray(new String[0]);
    }
}
