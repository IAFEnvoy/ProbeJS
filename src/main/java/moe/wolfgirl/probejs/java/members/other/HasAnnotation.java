package moe.wolfgirl.probejs.java.members.other;

import org.jetbrains.annotations.Nullable;

import java.lang.annotation.Annotation;
import java.util.Arrays;
import java.util.List;

public interface HasAnnotation {
    Annotation[] getAnnotations();

    default boolean hasAnnotation(Class<? extends Annotation> annotationClass) {
        return hasAnnotation(annotationClass.getName());
    }

    default boolean hasAnnotation(String annotationClassName) {
        for (Annotation annotation : getAnnotations()) {
            try {
                if (annotation.annotationType().getName().equals(annotationClassName)) {
                    return true;
                }
            } catch (Throwable ignored) {
                // Annotation class not present at runtime, skip it
            }
        }
        return false;
    }

    @SuppressWarnings("unchecked")
    default <T extends Annotation> List<T> getAnnotations(Class<T> annotationClass) {
        return Arrays.stream(getAnnotations())
                .filter(annotation -> {
                    try {
                        return annotationClass.isInstance(annotation);
                    } catch (Throwable ignored) {
                        return false;
                    }
                })
                .map(annotation -> (T) annotation)
                .toList();
    }

    @Nullable
    default <T extends Annotation> T getAnnotation(Class<T> annotationClass) {
        return getAnnotations(annotationClass).stream().findFirst().orElse(null);
    }
}
