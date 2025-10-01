package jayxy.winterframewrok.aop.pointcut;

import java.lang.reflect.Method;

/**
 * AspectJ表达式切入点，支持execution语法（如"execution(* com.xxx.service.*.*(..))"）
 */
public class AspectJExpressionPointcut implements Pointcut {
    private String expression; // 切入点表达式

    public AspectJExpressionPointcut(String expression) {
        this.expression = expression;
        // 简化：仅验证表达式格式是否为execution(...)
        if (!expression.startsWith("execution(") || !expression.endsWith(")")) {
            throw new IllegalArgumentException("无效的切入点表达式：" + expression);
        }
    }

    /**
     * 匹配逻辑：简化版解析，提取表达式中的类和方法规则
     */
    @Override
    public boolean matches(Method method, Class<?> targetClass) {
        // 1. 提取表达式核心部分（去掉execution(...)包裹）
        String coreExpr = expression.substring("execution(".length(), expression.length() - 1).trim();
        // 示例：coreExpr = "* com.xxx.service.*.*(..)"

        // 2. 拆分表达式为：返回值 类路径 方法名(参数)
        String[] parts = coreExpr.split("\\s+");
        if (parts.length < 2) {
            return false;
        }
        String classAndMethodPart = parts[1]; // 如"com.xxx.service.*.*(..)"

        // 3. 匹配类路径（简化：判断目标类是否在指定包下）
        String targetClassName = targetClass.getName();
        if (!matchesClass(targetClassName, classAndMethodPart)) {
            return false;
        }

        // 4. 匹配方法名（简化：判断方法名是否符合通配符）
        String methodName = method.getName();
        return matchesMethod(methodName, classAndMethodPart);
    }

    // 简化的类路径匹配（支持*通配符）
    private boolean matchesClass(String targetClassName, String classAndMethodPart) {
        // 提取类路径部分（如"com.xxx.service.*"）
        String classPattern = classAndMethodPart.substring(0, classAndMethodPart.lastIndexOf("."));
        // 替换通配符*为正则表达式（简单处理：*匹配任意字符，不包含.）
        String regex = classPattern.replace("*", "[^.]*") + ".*";
        return targetClassName.matches(regex);
    }

    // 简化的方法名匹配（支持*通配符）
    private boolean matchesMethod(String methodName, String classAndMethodPart) {
        // 提取方法名部分（如"*(..)"）
        String methodPattern = classAndMethodPart.substring(classAndMethodPart.lastIndexOf(".") + 1);
        // 去掉参数部分，只保留方法名通配符（如"*"）
        String methodNamePattern = methodPattern.split("\\(")[0];
        // 简单匹配：*匹配任意方法名
        return "*".equals(methodNamePattern) || methodName.equals(methodNamePattern);
    }

}
