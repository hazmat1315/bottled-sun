package works.halden.sub;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;

/** Asks a Sable physics body whether it is gone, without needing Sable to compile. */
public final class SableGuard {
    private static final MethodHandle REMOVED = find();

    private SableGuard() {
    }

    private static MethodHandle find() {
        try {
            Class<?> body = Class.forName("dev.ryanhcode.sable.api.physics.PhysicsPipelineBody", false, SableGuard.class.getClassLoader());
            return MethodHandles.publicLookup().findVirtual(body, "isRemoved", MethodType.methodType(boolean.class))
                    .asType(MethodType.methodType(boolean.class, Object.class));
        } catch (ReflectiveOperationException | LinkageError e) {
            return null;
        }
    }

    public static boolean gone(Object body) {
        if (REMOVED == null || body == null) return false;
        try {
            return (boolean) REMOVED.invokeExact(body);
        } catch (Throwable t) {
            return false;
        }
    }
}
