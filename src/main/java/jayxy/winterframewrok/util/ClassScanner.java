package jayxy.winterframewrok.util;

import java.io.File;
import java.io.IOException;
import java.net.JarURLConnection;
import java.net.URISyntaxException;
import java.net.URL;
import java.net.URLDecoder;
import java.util.*;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;

/**
 * 类扫描工具：递归扫描指定包下的所有类
 */
public class ClassScanner {

    /**
     * 扫描指定包下的所有类
     * @param basePackage 基础包名（如com.mini.spring.test）
     * @return 类集合
     */
    public static Set<Class<?>> scan(String basePackage) {
        Set<Class<?>> classes = new LinkedHashSet<>();
        String packageDirName = basePackage.replace('.', '/'); // 包名转为路径

        // 获取类加载器（优先使用当前线程的类加载器）
        ClassLoader classLoader = Thread.currentThread().getContextClassLoader();
        if (classLoader == null) {
            classLoader = ClassScanner.class.getClassLoader();
        }

        try {
            // 查找包对应的资源
            Enumeration<URL> resources = classLoader.getResources(packageDirName);
            while (resources.hasMoreElements()) {
                URL url = resources.nextElement();
                String protocol = url.getProtocol(); // 资源协议（file或jar）

                if ("file".equals(protocol)) {
                    // 处理文件系统中的类（本地开发环境）
                    String filePath = URLDecoder.decode(url.getFile(), "UTF-8");
                    findAndAddClassesInPackageByFile(basePackage, filePath, classes);
                } else if ("jar".equals(protocol)) {
                    // 处理JAR包中的类（如生产环境）
                    findAndAddClassesInPackageByJar(basePackage, url, classes);
                }
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to scan classes in package: " + basePackage, e);
        }

        return classes;
    }

    /**
     * 扫描文件系统中的类
     */
    private static void findAndAddClassesInPackageByFile(String basePackage, String filePath, Set<Class<?>> classes) {
        File dir = new File(filePath);
        if (!dir.exists() || !dir.isDirectory()) {
            return;
        }

        // 列出目录下的所有文件（包括目录），过滤出.class文件或子目录
        File[] dirFiles = dir.listFiles(file ->
                (file.isDirectory()) || (file.getName().endsWith(".class"))
        );

        if (dirFiles == null) {
            return;
        }

        for (File file : dirFiles) {
            if (file.isDirectory()) {
                // 递归扫描子目录（包）
                findAndAddClassesInPackageByFile(
                        basePackage + "." + file.getName(),
                        file.getAbsolutePath(),
                        classes
                );
            } else {
                // 处理.class文件，获取类名
                String className = file.getName().substring(0, file.getName().length() - 6);
                try {
                    // 加载类并添加到集合
                    classes.add(Class.forName(basePackage + "." + className));
                } catch (ClassNotFoundException e) {
                    throw new RuntimeException("Failed to load class: " + basePackage + "." + className, e);
                }
            }
        }
    }

    /**
     * 扫描JAR包中的类
     */
    private static void findAndAddClassesInPackageByJar(String basePackage, URL url, Set<Class<?>> classes) throws IOException {
        JarURLConnection jarConn = (JarURLConnection) url.openConnection();
        JarFile jarFile = jarConn.getJarFile();
        Enumeration<JarEntry> entries = jarFile.entries();

        String packageDirName = basePackage.replace('.', '/');
        while (entries.hasMoreElements()) {
            JarEntry entry = entries.nextElement();
            String name = entry.getName();

            if (name.charAt(0) == '/') {
                name = name.substring(1);
            }

            // 匹配包路径下的.class文件
            if (name.startsWith(packageDirName) && name.endsWith(".class") && !entry.isDirectory()) {
                // 去掉".class"后缀，替换"/"为"."，得到类名
                String className = name.substring(0, name.length() - 6).replace('/', '.');
                try {
                    classes.add(Class.forName(className));
                } catch (ClassNotFoundException e) {
                    throw new RuntimeException("Failed to load class from JAR: " + className, e);
                }
            }
        }
    }
}