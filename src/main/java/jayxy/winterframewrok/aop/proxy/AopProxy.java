package jayxy.winterframewrok.aop.proxy;

/**
 * 动态代理接口：定义获取代理对象的方法
 */
public interface AopProxy {

    /**
     * 获取代理对象
     */
    Object getProxy();
}