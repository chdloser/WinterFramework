package jayxy.winterframewrok.aop.advice;

import jayxy.winterframewrok.aop.pointcut.Pointcut;

/**
 * 通知器：关联切入点和通知（核心：在哪里增强 + 增强什么）
 */
public class Advisor {
    private final Pointcut pointcut; // 切入点（在哪里增强）
    private final Advice advice;     // 通知（增强什么）

    public Advisor(Pointcut pointcut, Advice advice) {
        this.pointcut = pointcut;
        this.advice = advice;
    }

    // Getter
    public Pointcut getPointcut() {
        return pointcut;
    }

    public Advice getAdvice() {
        return advice;
    }
}
