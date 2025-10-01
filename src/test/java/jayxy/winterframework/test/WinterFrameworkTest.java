package jayxy.winterframework.test;

import jayxy.winterframework.test.service.UserService;
import jayxy.winterframewrok.WinterApplication;
import jayxy.winterframewrok.context.AnnotationConfigApplicationContext;
import org.junit.Assert;
import org.junit.Test;
/**
 * 测试入口类
 */
public class WinterFrameworkTest {
    /**
     * 测试：Bean注册与获取（按名称、按类型）
     */
    @Test
    public void testIoCBeanRegistration() {
        // 启动容器，扫描测试包（当前类所在的包）
        AnnotationConfigApplicationContext context =
                WinterApplication.run(WinterFrameworkTest.class);

        // 1. 按名称获取Bean
        UserService userService1 = (UserService) context.getBean("userService");
        Assert.assertNotNull("userService1 不应为null", userService1);
        Assert.assertEquals("用户100", userService1.getUsername(100L));

        // 2. 按类型获取Bean
        UserService userService2 = context.getBean(UserService.class);
        Assert.assertNotNull("userService2 不应为null", userService2);

        // 3. 验证单例：两次获取的是同一个实例
        Assert.assertSame("单例Bean应是同一实例", userService1, userService2);
    }
}
