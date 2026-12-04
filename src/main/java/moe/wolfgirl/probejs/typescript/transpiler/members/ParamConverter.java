package moe.wolfgirl.probejs.typescript.transpiler.members;


import moe.wolfgirl.probejs.java.members.other.ParamInfo;
import moe.wolfgirl.probejs.typescript.document.Types;
import moe.wolfgirl.probejs.typescript.document.members.ParamDecl;
import moe.wolfgirl.probejs.typescript.transpiler.TypeConverter;

import java.lang.annotation.Annotation;
import java.util.Set;

public class ParamConverter extends Converter<ParamInfo, ParamDecl> {
    // Referenced by name on purpose: the annotation classes are supplied by Minecraft (/dev classpath),
    // and referencing javax.annotation.Nullable directly crashed when the class was absent at runtime.
    private static final Set<String> NULLABLE_ANNOTATIONS = Set.of(
            "org.jspecify.annotations.Nullable",
            "javax.annotation.Nullable",
            "org.jetbrains.annotations.Nullable"
    );

    public ParamConverter(TypeConverter converter) {
        super(converter);
    }

    @Override
    public ParamDecl convert(ParamInfo source) {
        var type = converter.convertType(source.typeInfo());
        return new ParamDecl(
                source.name(),
                isNullable(source.annotations()) ? Types.union(type, Types.NULL) : type,
                source.varArgs()
        );
    }

    private static boolean isNullable(Annotation[] annotations) {
        for (Annotation annotation : annotations) {
            if (NULLABLE_ANNOTATIONS.contains(annotation.annotationType().getName())) return true;
        }
        return false;
    }
}
