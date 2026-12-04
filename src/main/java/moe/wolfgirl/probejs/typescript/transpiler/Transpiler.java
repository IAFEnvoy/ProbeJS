package moe.wolfgirl.probejs.typescript.transpiler;

import com.mojang.datafixers.util.Pair;
import moe.wolfgirl.probejs.ProbeJS;
import moe.wolfgirl.probejs.java.members.ClassInfo;
import moe.wolfgirl.probejs.java.members.ConstructorInfo;
import moe.wolfgirl.probejs.java.members.FieldInfo;
import moe.wolfgirl.probejs.java.members.MethodInfo;
import moe.wolfgirl.probejs.plugin.ProbeJSPlugin;
import moe.wolfgirl.probejs.typescript.Documents;
import moe.wolfgirl.probejs.typescript.document.ClassDecl;
import moe.wolfgirl.probejs.typescript.document.base.Code;
import moe.wolfgirl.probejs.typescript.document.base.KindAware;
import moe.wolfgirl.probejs.typescript.document.base.Type;
import moe.wolfgirl.probejs.typescript.document.members.ConstructorDecl;
import moe.wolfgirl.probejs.typescript.document.members.FieldDecl;
import moe.wolfgirl.probejs.typescript.document.members.MethodDecl;
import moe.wolfgirl.probejs.typescript.document.types.VariableType;
import moe.wolfgirl.probejs.typescript.transpiler.members.ConstructorConverter;
import moe.wolfgirl.probejs.typescript.transpiler.members.Converter;
import moe.wolfgirl.probejs.typescript.transpiler.members.FieldConverter;
import moe.wolfgirl.probejs.typescript.transpiler.members.MethodConverter;
import moe.wolfgirl.probejs.utils.GameUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class Transpiler extends Converter<ClassInfo, ClassDecl> {
    private final FieldConverter field;
    private final ConstructorConverter constructor;
    private final MethodConverter method;

    public Transpiler(TypeConverter converter) {
        super(converter);
        this.field = new FieldConverter(converter);
        this.constructor = new ConstructorConverter(converter);
        this.method = new MethodConverter(converter);
    }

    @Override
    public ClassDecl convert(ClassInfo source) {
        boolean isInterface = source.attributes().isInterface();
        Type superClass = converter.convertType(source.superClass());
        List<Type> interfaces = source.interfaces().stream().map(converter::convertType).toList();
        List<VariableType> variableTypes = source.asVariableTypeInfos()
                .stream()
                .map(converter::convertType)
                .map(c -> (VariableType) c)
                .toList();

        List<Pair<FieldInfo, FieldDecl>> fieldPairs = new ArrayList<>();
        List<Pair<MethodInfo, MethodDecl>> methodPairs = new ArrayList<>();
        List<Pair<ConstructorInfo, ConstructorDecl>> constructorPairs = new ArrayList<>();

        List<Code> members = new ArrayList<>();
        // We have to hide the fields or the methods will be inaccessible
        // super class methods considered too
        Set<String> usedNames = source.getMethodNames();
        for (var method : source.methods()) {
            try {
                var methodDecl = this.method.convert(method);
                methodDecl.setKind(isInterface ? KindAware.Kind.INTERFACE : KindAware.Kind.CLASS);
                members.add(methodDecl);
                methodPairs.add(Pair.of(method, methodDecl));
            } catch (Throwable t) {
                // A single unresolvable member (e.g. referencing classes of an absent optional mod) must not
                // abort the whole class, let alone the whole dump.
                ProbeJS.LOGGER.error("Failed to convert method %s in %s".formatted(method.name(), source.classPath()));
                GameUtils.logException(t);
            }
        }
        for (var field : source.fields()) {
            try {
                var fieldDecl = this.field.convert(field);
                if (usedNames.contains(fieldDecl.name)) continue;
                fieldDecl.setKind(isInterface ? KindAware.Kind.INTERFACE : KindAware.Kind.CLASS);
                members.add(fieldDecl);
                fieldPairs.add(Pair.of(field, fieldDecl));
            } catch (Throwable t) {
                ProbeJS.LOGGER.error("Failed to convert field %s in %s".formatted(field.name(), source.classPath()));
                GameUtils.logException(t);
            }
        }
        for (var constructor : source.constructors()) {
            try {
                var constructorDecl = this.constructor.convert(constructor);
                members.add(constructorDecl);
                constructorPairs.add(Pair.of(constructor, constructorDecl));
            } catch (Throwable t) {
                ProbeJS.LOGGER.error("Failed to convert constructor %s in %s".formatted(constructor.descriptor(), source.classPath()));
                GameUtils.logException(t);
            }
        }

        var classDecl = new ClassDecl(
                true,
                source.attributes().isInterface() ? KindAware.Kind.INTERFACE : KindAware.Kind.CLASS,
                source.classPath().getClassName(),
                superClass,
                interfaces,
                new ArrayList<>(variableTypes),
                members
        );

        ProbeJSPlugin.forEachWithPriority("transformClass", plugin -> plugin.transformClass(new Documents.ClassDocument(
                source, classDecl, converter,
                fieldPairs, constructorPairs, methodPairs
        )));

        return classDecl;
    }
}
