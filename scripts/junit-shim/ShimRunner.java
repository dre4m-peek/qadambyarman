import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

/** Runs every @Test method of the given classes by reflection (sandbox-only replacement for the JUnit launcher). */
public final class ShimRunner {
    public static void main(String[] classNames) throws Exception {
        int passed = 0, failed = 0;
        for (String name : classNames) {
            Class<?> c = Class.forName(name);
            for (Method m : c.getDeclaredMethods()) {
                if (m.getAnnotation(org.junit.jupiter.api.Test.class) == null) continue;
                Constructor<?> ctor = c.getDeclaredConstructor();
                ctor.setAccessible(true);
                m.setAccessible(true);
                try {
                    m.invoke(ctor.newInstance());
                    passed++;
                    System.out.println("  PASS " + c.getSimpleName() + "." + m.getName());
                } catch (InvocationTargetException e) {
                    failed++;
                    System.out.println("  FAIL " + c.getSimpleName() + "." + m.getName() + " -> " + e.getCause());
                }
            }
        }
        System.out.println("passed=" + passed + " failed=" + failed);
        System.exit(failed == 0 ? 0 : 1);
    }
}
