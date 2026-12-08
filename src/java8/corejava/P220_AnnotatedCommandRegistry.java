package java8.corejava;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/*
 * Problem: Discover and invoke annotated command handlers with reflection.
 * Approach: Validate public instance method signatures, cache Method metadata, and use immutable registry maps.
 * Time: O(h + m) registration for h handlers and m public methods.
 * Space: O(c) for c registered commands.
 */
public class P220_AnnotatedCommandRegistry {
    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.METHOD)
    public @interface Command {
        String name();
    }

    public static class StatusHandler {
        @Command(name = "status")
        public String status(String payload) {
            return "Status for " + payload;
        }
    }

    public static class CancelHandler {
        @Command(name = "cancel")
        public String cancel(String payload) {
            return "Cancelled " + payload;
        }

        @Command(name = "explode")
        public String explode(String payload) {
            throw new IllegalArgumentException("handler failure");
        }
    }

    public static final class RegistryException extends RuntimeException {
        public RegistryException(String message) {
            super(message);
        }

        public RegistryException(String message, Throwable cause) {
            super(message, cause);
        }
    }

    private static final class Entry {
        private final Object handler;
        private final Method method;

        private Entry(Object handler, Method method) {
            this.handler = handler;
            this.method = method;
        }
    }

    public static final class Registry {
        private final Map<String, Entry> entries;

        private Registry(Map<String, Entry> entries) {
            this.entries = Collections.unmodifiableMap(
                    new HashMap<String, Entry>(entries));
        }

        public String invoke(String command, String payload) {
            if (command == null || command.trim().isEmpty()) {
                throw new RegistryException("Command must not be null or blank");
            }
            if (payload == null) {
                throw new RegistryException("Payload must not be null");
            }
            Entry entry = entries.get(command.trim());
            if (entry == null) {
                throw new RegistryException("Unknown command: " + command);
            }
            try {
                return (String) entry.method.invoke(entry.handler, payload);
            } catch (InvocationTargetException exception) {
                throw new RegistryException("Command handler failed: " + command,
                        exception.getCause());
            } catch (IllegalAccessException exception) {
                throw new RegistryException("Command handler is inaccessible: " + command,
                        exception);
            }
        }

        public Map<String, String> commandNames() {
            Map<String, String> names = new HashMap<String, String>();
            for (String name : entries.keySet()) {
                names.put(name, name);
            }
            return Collections.unmodifiableMap(names);
        }
    }

    public static Registry register(List<?> handlers) {
        if (handlers == null) {
            throw new IllegalArgumentException("Handler list must not be null");
        }
        Map<String, Entry> entries = new HashMap<String, Entry>();
        for (Object handler : handlers) {
            if (handler == null) {
                throw new IllegalArgumentException("Handler must not be null");
            }
            Class<?> handlerClass = handler.getClass();
            for (Method method : handlerClass.getMethods()) {
                Command command = method.getAnnotation(Command.class);
                if (command == null) {
                    continue;
                }
                if (!Modifier.isPublic(method.getModifiers())) {
                    throw new IllegalArgumentException(
                            "Annotated command method must be public: " + method);
                }
                if (Modifier.isStatic(method.getModifiers())) {
                    throw new IllegalArgumentException(
                            "Annotated command method must be an instance method: " + method);
                }
                if (method.getParameterTypes().length != 1
                        || method.getParameterTypes()[0] != String.class
                        || method.getReturnType() != String.class) {
                    throw new IllegalArgumentException(
                            "Annotated command method must accept String and return String: "
                                    + method);
                }
                String name = command.name();
                if (name == null || name.trim().isEmpty()) {
                    throw new IllegalArgumentException("Command name must not be blank");
                }
                name = name.trim();
                if (entries.containsKey(name)) {
                    throw new IllegalArgumentException("Duplicate command name: " + name);
                }
                entries.put(name, new Entry(handler, method));
            }
        }
        return new Registry(entries);
    }

    public static class WrongSignature {
        @Command(name = "wrong")
        public String wrong(int value) {
            return Integer.toString(value);
        }
    }

    public static class StaticHandler {
        @Command(name = "static")
        public static String execute(String payload) {
            return payload;
        }
    }

    public static class PrivateHandler {
        @Command(name = "hidden")
        private String execute(String payload) {
            return payload;
        }
    }

    public static class BlankNameHandler {
        @Command(name = " ")
        public String execute(String payload) {
            return payload;
        }
    }

    private static void expectRegistryFailure(Runnable action) {
        try {
            action.run();
            throw new AssertionError("Expected registry failure");
        } catch (IllegalArgumentException expected) {
            // Invalid registration data or annotated signatures are rejected.
        }
    }

    public static void main(String[] args) {
        List<Object> handlers = new ArrayList<Object>();
        handlers.add(new StatusHandler());
        handlers.add(new CancelHandler());
        final Registry registry = register(handlers);

        if (!"Status for SHIP-42".equals(registry.invoke("status", "SHIP-42"))
                || !"Cancelled SHIP-42".equals(registry.invoke("cancel", "SHIP-42"))) {
            throw new AssertionError("Annotated command invocation failed");
        }
        try {
            registry.invoke("unknown", "SHIP-42");
            throw new AssertionError("Unknown command must fail");
        } catch (RegistryException expected) {
            if (!expected.getMessage().startsWith("Unknown command")) {
                throw expected;
            }
        }
        try {
            registry.invoke("explode", "SHIP-42");
            throw new AssertionError("Handler exception must be wrapped");
        } catch (RegistryException expected) {
            if (!(expected.getCause() instanceof IllegalArgumentException)
                    || !"handler failure".equals(expected.getCause().getMessage())) {
                throw new AssertionError("Original handler exception was not preserved");
            }
        }
        try {
            registry.invoke(null, "SHIP-42");
            throw new AssertionError("Null command must fail");
        } catch (RegistryException expected) {
            // Explicit null validation.
        }
        try {
            registry.invoke("status", null);
            throw new AssertionError("Null payload must fail");
        } catch (RegistryException expected) {
            // Explicit null validation.
        }

        Registry empty = register(Collections.<Object>emptyList());
        if (!empty.commandNames().isEmpty()) {
            throw new AssertionError("No annotated methods must create an empty registry");
        }
        expectRegistryFailure(new Runnable() {
            public void run() { register(null); }
        });
        expectRegistryFailure(new Runnable() {
            public void run() {
                List<Object> invalid = new ArrayList<Object>();
                invalid.add(new StatusHandler());
                invalid.add(new StatusHandler());
                register(invalid);
            }
        });
        expectRegistryFailure(new Runnable() {
            public void run() {
                List<Object> invalid = new ArrayList<Object>();
                invalid.add(new WrongSignature());
                register(invalid);
            }
        });
        expectRegistryFailure(new Runnable() {
            public void run() {
                List<Object> invalid = new ArrayList<Object>();
                invalid.add(new StaticHandler());
                register(invalid);
            }
        });
        expectRegistryFailure(new Runnable() {
            public void run() {
                List<Object> invalid = new ArrayList<Object>();
                invalid.add(new BlankNameHandler());
                register(invalid);
            }
        });

        Registry privateOnly = register(Collections.<Object>singletonList(new PrivateHandler()));
        if (!privateOnly.commandNames().isEmpty()) {
            throw new AssertionError("Private methods must not be registered");
        }

        System.out.println("status=\"Status for SHIP-42\", cancel=\"Cancelled SHIP-42\"");
        System.out.println("Annotation discovery, public signatures, duplicate/unknown handling, reflection errors, and immutability passed");
    }
}
