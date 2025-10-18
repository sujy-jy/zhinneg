public class JavaWrapper {
    public static void main(String[] args) {
        System.setProperty("file.encoding", "UTF-8");
        // 设置正确的Java命令
        String javaHome = System.getenv("JAVA_HOME");
        if (javaHome == null || javaHome.isEmpty()) {
            // 如果没有设置JAVA_HOME，使用系统默认Java
            javaHome = "C:\\Program Files\\Java\\jdk-17.0.1";
        }
        
        System.out.println("Using JAVA_HOME: " + javaHome);
    }
}