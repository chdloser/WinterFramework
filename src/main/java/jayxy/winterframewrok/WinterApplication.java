package jayxy.winterframewrok;

import jayxy.winterframewrok.context.AnnotationConfigApplicationContext;

public class WinterApplication {
    public static AnnotationConfigApplicationContext run(Class<?> primarySource) {
        String basePackage = primarySource.getPackage().getName();
        return new AnnotationConfigApplicationContext(basePackage);
    }
}
