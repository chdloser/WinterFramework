package jayxy.winterframewrok.util;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;

/**
 * 反射工具类，封装常用反射操作
 */
public class ReflectionUtils {
    /**
     * 实例化类（调用无参构造）
     */
    public static Object instantiateClass(Class<?> clazz) {
        try {
            return clazz.getDeclaredConstructor().newInstance();
        } catch (InstantiationException | IllegalAccessException | NoSuchMethodException | InvocationTargetException e) {
            throw new RuntimeException("Failed to instantiate class: " + clazz.getName(), e);
        }
    }

    /**
     * 设置字段值（支持私有字段）
     */
    public static void setFieldValue(Field field, Object target, Object value) {
        try {
            field.setAccessible(true);
            field.set(target, value);
        } catch (IllegalAccessException e) {
            throw new RuntimeException("Failed to set field value: " + field.getName(), e);
        }
    }
}
