package org.elasticsearch.compute.gen;

import com.squareup.javapoet.ClassName;
import com.squareup.javapoet.CodeBlock;
import com.squareup.javapoet.FieldSpec;
import com.squareup.javapoet.JavaFile;
import com.squareup.javapoet.MethodSpec;
import com.squareup.javapoet.TypeName;
import com.squareup.javapoet.TypeSpec;

import org.elasticsearch.compute.ann.Aggregator;
import org.elasticsearch.compute.ann.IntermediateState;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;

import javax.lang.model.element.ExecutableElement;
import javax.lang.model.element.Modifier;
import javax.lang.model.element.TypeElement;
import javax.lang.model.util.Elements;

import static java.util.stream.Collectors.joining;
import static org.elasticsearch.compute.gen.Methods.findMethod;
import static org.elasticsearch.compute.gen.Methods.findRequiredMethod;
import static org.elasticsearch.compute.gen.Methods.vectorAccessorName;
import static org.elasticsearch.compute.gen.Types.AGGREGATOR_FUNCTION;
import static org.elasticsearch.compute.gen.Types.BIG_ARRAYS;
import static org.elasticsearch.compute.gen.Types.BLOCK;
import static org.elasticsearch.compute.gen.Types.BLOCK_ARRAY;
import static org.elasticsearch.compute.gen.Types.BOOLEAN_BLOCK;
import static org.elasticsearch.compute.gen.Types.BOOLEAN_VECTOR;
import static org.elasticsearch.compute.gen.Types.BYTES_REF;
import static org.elasticsearch.compute.gen.Types.BYTES_REF_BLOCK;
import static org.elasticsearch.compute.gen.Types.BYTES_REF_VECTOR;
import static org.elasticsearch.compute.gen.Types.DOUBLE_BLOCK;
import static org.elasticsearch.compute.gen.Types.DOUBLE_VECTOR;
import static org.elasticsearch.compute.gen.Types.DRIVER_CONTEXT;
import static org.elasticsearch.compute.gen.Types.ELEMENT_TYPE;
import static org.elasticsearch.compute.gen.Types.INTERMEDIATE_STATE_DESC;
import static org.elasticsearch.compute.gen.Types.INT_BLOCK;
import static org.elasticsearch.compute.gen.Types.INT_VECTOR;
import static org.elasticsearch.compute.gen.Types.LIST_AGG_FUNC_DESC;
import static org.elasticsearch.compute.gen.Types.LIST_INTEGER;
import static org.elasticsearch.compute.gen.Types.LONG_BLOCK;
import static org.elasticsearch.compute.gen.Types.LONG_VECTOR;
import static org.elasticsearch.compute.gen.Types.PAGE;
import static org.elasticsearch.compute.gen.Types.blockType;
import static org.elasticsearch.compute.gen.Types.vectorType;

/**
 * Implements "AggregationFunction" from a class containing static methods
 * annotated with {@link Aggregator}.
 * <p>The goal here is the implement an AggregationFunction who's inner loops
 * don't contain any {@code invokevirtual}s. Instead, we generate a class
 * that calls static methods in the inner loops.
 * <p>A secondary goal is to make the generated code as readable, debuggable,
 * and break-point-able as possible.
 */
public class AggregatorImplementer {
    private final TypeElement declarationType;
    private final ExecutableElement init;
    private final ExecutableElement combine;
    private final ExecutableElement combineValueCount;
    private final ExecutableElement combineIntermediate;
    private final ExecutableElement evaluateFinal;
    private final ClassName implementation;
    private final TypeName stateType;
    private final boolean stateTypeHasSeen;
    private final boolean valuesIsBytesRef;
    private final List<IntermediateStateDesc> intermediateState;
    private final List<Parameter> createParameters;

    public AggregatorImplementer(Elements elements, TypeElement declarationType, IntermediateState[] interStateAnno) {
        this.declarationType = declarationType;

        this.init = findRequiredMethod(declarationType, new String[] { "init", "initSingle" }, e -> true);
        this.stateType = choseStateType();
        stateTypeHasSeen = elements.getAllMembers(elements.getTypeElement(stateType.toString()))
                .stream()
                .anyMatch(e -> e.toString().equals("seen()"));

        this.combine = findRequiredMethod(declarationType, new String[] { "combine" }, e -> {
            if (e.getParameters().isEmpty()) {
                return false;
            }
            TypeName firstParamType = TypeName.get(e.getParameters().get(0).asType());
            return firstParamType.isPrimitive() || firstParamType.toString().equals(stateType.toString());
        });
        this.combineValueCount = findMethod(declarationType, "combineValueCount");
        this.combineIntermediate = findMethod(declarationType, "combineIntermediate");
        this.evaluateFinal = findMethod(declarationType, "evaluateFinal");
        this.createParameters = init.getParameters()
                .stream()
                .map(Parameter::from)
                .filter(f -> !f.type().equals(BIG_ARRAYS))
                .toList();

        this.implementation = ClassName.get(
                elements.getPackageOf(declarationType).toString(),
                (declarationType.getSimpleName() + "AggregatorFunction").replace("AggregatorAggregator", "Aggregator")
        );
        this.valuesIsBytesRef = BYTES_REF.equals(TypeName.get(combine.getParameters().get(combine.getParameters().size() - 1).asType()));
        intermediateState = Arrays.stream(interStateAnno).map(state -> new IntermediateStateDesc(state.name(), state.type())).toList();
    }

    record IntermediateStateDesc(String name, String elementType) {}

    ClassName implementation() { return implementation; }

    List<Parameter> createParameters() { return createParameters; }

    private TypeName choseStateType() {
        TypeName initReturn = TypeName.get(init.getReturnType());
        if (!initReturn.isPrimitive()) {
            return initReturn;
        }
        return ClassName.get("org.elasticsearch.compute.aggregation", firstUpper(initReturn.toString()) + "State");
    }

    static String valueType(ExecutableElement init, ExecutableElement combine) {
        if (combine != null) {
            return combine.getParameters().get(combine.getParameters().size() - 1).asType().toString();
        }
        return switch (init.getReturnType().toString()) {
            case "double", "long", "int", "boolean" -> init.getReturnType().toString();
            default -> throw new IllegalArgumentException("unknown primitive type for " + init.getReturnType());
        };
    }

    static ClassName valueBlockType(ExecutableElement init, ExecutableElement combine) {
        return switch (valueType(init, combine)) {
            case "boolean" -> BOOLEAN_BLOCK;
            case "double" -> DOUBLE_BLOCK;
            case "long" -> LONG_BLOCK;
            case "int" -> INT_BLOCK;
            case "org.apache.lucene.util.BytesRef" -> BYTES_REF_BLOCK;
            default -> throw new IllegalArgumentException("unknown block type for " + valueType(init, combine));
        };
    }

    static ClassName valueVectorType(ExecutableElement init, ExecutableElement combine) {
        return switch (valueType(init, combine)) {
            case "boolean" -> BOOLEAN_VECTOR;
            case "double" -> DOUBLE_VECTOR;
            case "long" -> LONG_VECTOR;
            case "int" -> INT_VECTOR;
            case "org.apache.lucene.util.BytesRef" -> BYTES_REF_VECTOR;
            default -> throw new IllegalArgumentException("unknown vector type for " + valueType(init, combine));
        };
    }

    public static String firstUpper(String s) {
        return s.substring(0, 1).toUpperCase(Locale.ROOT) + s.substring(1);
    }

    public JavaFile sourceFile() {
        return JavaFile.builder(implementation.packageName(), type())
                .addFileComment("""
                    Copyright Elasticsearch B.V. and/or licensed to Elasticsearch B.V. under one
                    or more contributor license agreements. Licensed under the Elastic License
                    2.0; you may not use this file except in compliance with the Elastic License
                    2.0.""")
                .build();
    }

    private TypeSpec type() {
        TypeSpec.Builder builder = TypeSpec.classBuilder(implementation)
                .addJavadoc("{@link $T} implementation for {@link $T}.\n", AGGREGATOR_FUNCTION, declarationType)
                .addJavadoc("This class is generated. Do not edit it.")
                .addModifiers(Modifier.PUBLIC, Modifier.FINAL)
                .addSuperinterface(AGGREGATOR_FUNCTION)
                .addField(FieldSpec.builder(LIST_AGG_FUNC_DESC, "INTERMEDIATE_STATE_DESC", Modifier.PRIVATE, Modifier.STATIC, Modifier.FINAL)
                        .initializer(initInterState())
                        .build())
                .addField(DRIVER_CONTEXT, "driverContext", Modifier.PRIVATE, Modifier.FINAL)
                .addField(stateType, "state", Modifier.PRIVATE, Modifier.FINAL)
                .addField(LIST_INTEGER, "channels", Modifier.PRIVATE, Modifier.FINAL);

        for (Parameter p : createParameters) {
            builder.addField(p.type(), p.name(), Modifier.PRIVATE, Modifier.FINAL);
        }

        return builder.addMethod(create())
                .addMethod(ctor())
                .addMethod(intermediateStateDesc())
                .addMethod(intermediateBlockCount())
                .addMethod(addRawInput())
                .addMethod(addRawVector())
                .addMethod(addRawBlock())
                .addMethod(addIntermediateInput())
                .addMethod(evaluateIntermediate())
                .addMethod(evaluateFinal())
                .addMethod(toStringMethod())
                .addMethod(close())
                .build();
    }

    private MethodSpec create() {
        MethodSpec.Builder builder = MethodSpec.methodBuilder("create")
                .addModifiers(Modifier.PUBLIC, Modifier.STATIC)
                .returns(implementation)
                .addParameter(DRIVER_CONTEXT, "driverContext")
                .addParameter(LIST_INTEGER, "channels");
        for (Parameter p : createParameters) {
            builder.addParameter(p.type(), p.name());
        }
        String params = createParameters.stream().map(Parameter::name).collect(joining(", "));
        builder.addStatement("return new $T(driverContext, channels, $L" + (params.isEmpty() ? "" : ", $L") + ")", 
                implementation, callInit(), params);
        return builder.build();
    }

    private String initParameters() {
        return init.getParameters()
                .stream()
                .map(p -> TypeName.get(p.asType()).equals(BIG_ARRAYS) ? "driverContext.bigArrays()" : p.getSimpleName().toString())
                .collect(joining(", "));
    }

    private CodeBlock callInit() {
        if (init.getReturnType().toString().equals(stateType.toString())) {
            return CodeBlock.of("$T.$L($L)", declarationType, init.getSimpleName(), initParameters());
        }
        return CodeBlock.of("new $T($T.$L($L))", stateType, declarationType, init.getSimpleName(), initParameters());
    }

    private CodeBlock initInterState() {
        CodeBlock.Builder builder = CodeBlock.builder().add("List.of(");
        for (int i = 0; i < intermediateState.size(); i++) {
            var interState = intermediateState.get(i);
            builder.add((i > 0 ? "," : "") + "$Wnew $T($S, $T." + interState.elementType() + ")", INTERMEDIATE_STATE_DESC, interState.name(), ELEMENT_TYPE);
        }
        return builder.add("$W$W)").build();
    }

    private MethodSpec ctor() {
        MethodSpec.Builder builder = MethodSpec.constructorBuilder().addModifiers(Modifier.PUBLIC)
                .addParameter(DRIVER_CONTEXT, "driverContext")
                .addParameter(LIST_INTEGER, "channels")
                .addParameter(stateType, "state")
                .addStatement("this.driverContext = driverContext")
                .addStatement("this.channels = channels")
                .addStatement("this.state = state");
        for (Parameter p : createParameters()) {
            builder.addParameter(p.type(), p.name()).addStatement("this.$N = $N", p.name(), p.name());
        }
        return builder.build();
    }

    private MethodSpec intermediateStateDesc() {
        return MethodSpec.methodBuilder("intermediateStateDesc")
                .addModifiers(Modifier.PUBLIC, Modifier.STATIC)
                .returns(LIST_AGG_FUNC_DESC)
                .addStatement("return INTERMEDIATE_STATE_DESC")
                .build();
    }

    private MethodSpec intermediateBlockCount() {
        return MethodSpec.methodBuilder("intermediateBlockCount")
                .addAnnotation(Override.class).addModifiers(Modifier.PUBLIC).returns(TypeName.INT)
                .addStatement("return INTERMEDIATE_STATE_DESC.size()")
                .build();
    }

    private MethodSpec addRawInput() {
        return MethodSpec.methodBuilder("addRawInput")
                .addAnnotation(Override.class).addModifiers(Modifier.PUBLIC).addParameter(PAGE, "page")
                .addStatement("$T block = page.getBlock(channels.get(0))", valueBlockType(init, combine))
                .addStatement("$T vector = block.asVector()", valueVectorType(init, combine))
                .beginControlFlow("if (vector != null)").addStatement("addRawVector(vector)")
                .nextControlFlow("else").addStatement("addRawBlock(block)").endControlFlow()
                .build();
    }

    private MethodSpec addRawVector() {
        MethodSpec.Builder builder = MethodSpec.methodBuilder("addRawVector")
                .addModifiers(Modifier.PRIVATE).addParameter(valueVectorType(init, combine), "vector");
        if (stateTypeHasSeen) builder.addStatement("state.seen(true)");
        if (valuesIsBytesRef) builder.addStatement("$T scratch = new $T()", BYTES_REF, BYTES_REF);
        builder.beginControlFlow("for (int i = 0; i < vector.getPositionCount(); i++)")
                .addStatement(combineRawInputCode("vector"))
                .endControlFlow();
        if (combineValueCount != null) builder.addStatement("$T.combineValueCount(state, vector.getPositionCount())", declarationType);
        return builder.build();
    }

    private MethodSpec addRawBlock() {
        MethodSpec.Builder builder = MethodSpec.methodBuilder("addRawBlock")
                .addModifiers(Modifier.PRIVATE).addParameter(valueBlockType(init, combine), "block");
        if (valuesIsBytesRef) builder.addStatement("$T scratch = new $T()", BYTES_REF, BYTES_REF);
        builder.beginControlFlow("for (int p = 0; p < block.getPositionCount(); p++)")
                .beginControlFlow("if (block.isNull(p))").addStatement("continue").endControlFlow();
        if (stateTypeHasSeen) builder.addStatement("state.seen(true)");
        builder.addStatement("int start = block.getFirstValueIndex(p)")
                .addStatement("int end = start + block.getValueCount(p)")
                .beginControlFlow("for (int i = start; i < end; i++)")
                .addStatement(combineRawInputCode("block"))
                .endControlFlow()
                .endControlFlow();
        if (combineValueCount != null) builder.addStatement("$T.combineValueCount(state, block.getTotalValueCount())", declarationType);
        return builder.build();
    }

    private String combineRawInputCode(String blockVariable) {
        if (valuesIsBytesRef) return String.format("%s.combine(state, %s.getBytesRef(i, scratch))", declarationType.simpleName(), blockVariable);
        TypeName returnType = TypeName.get(combine.getReturnType());
        String accessor = "get" + firstUpper(combine.getParameters().get(1).asType().toString());
        if (returnType.isPrimitive()) {
            return String.format("state.%sValue(%s.combine(state.%sValue(), %s.%s(i)))", returnType, declarationType.simpleName(), returnType, blockVariable, accessor);
        }
        return String.format("%s.combine(state, %s.%s(i))", declarationType.simpleName(), blockVariable, accessor);
    }

    private MethodSpec addIntermediateInput() {
        MethodSpec.Builder builder = MethodSpec.methodBuilder("addIntermediateInput")
                .addAnnotation(Override.class).addModifiers(Modifier.PUBLIC).addParameter(PAGE, "page")
                .addStatement("assert channels.size() == intermediateBlockCount()")
                .addStatement("assert page.getBlockCount() >= channels.get(0) + intermediateStateDesc().size()");
        for (int i = 0; i < intermediateState.size(); i++) {
            var is = intermediateState.get(i);
            builder.addStatement("Block $L = page.getBlock(channels.get($L))", is.name() + "Uncast", i)
                    .beginControlFlow("if ($L.areAllValuesNull())", is.name() + "Uncast").addStatement("return").endControlFlow()
                    .addStatement("$T $L = (($T) $L).asVector()", vectorType(is.elementType()), is.name(), blockType(is.elementType()), is.name() + "Uncast")
                    .addStatement("assert $L.getPositionCount() == 1", is.name());
        }
        if (combineIntermediate != null) {
            if (intermediateState.stream().anyMatch(n -> n.elementType().equals("BYTES_REF"))) builder.addStatement("$T scratch = new $T()", BYTES_REF, BYTES_REF);
            builder.addStatement("$T.combineIntermediate(state, " + intermediateState.stream().map(AggregatorImplementer::vectorAccess).collect(joining(", ")) + ")", declarationType);
        } else if (hasPrimitiveState()) {
            builder.beginControlFlow("if (seen.getBoolean(0))")
                    .addStatement("state.$L($T.combine(state.$L(), " + intermediateState.get(0).name() + "." + vectorAccessorName(intermediateState.get(0).elementType()) + "(0)))", primitiveStateMethod(), declarationType, primitiveStateMethod())
                    .addStatement("state.seen(true)").endControlFlow();
        }
        return builder.build();
    }

    private static String vectorAccess(IntermediateStateDesc isd) {
        String s = isd.name() + "." + vectorAccessorName(isd.elementType()) + "(0";
        return isd.elementType().equals("BYTES_REF") ? s + ", scratch)" : s + ")";
    }

    private String primitiveStateMethod() {
        return switch (stateType.toString()) {
            case "org.elasticsearch.compute.aggregation.IntState" -> "intValue";
            case "org.elasticsearch.compute.aggregation.LongState" -> "longValue";
            case "org.elasticsearch.compute.aggregation.DoubleState" -> "doubleValue";
            default -> throw new IllegalArgumentException("unknown primitive state: " + stateType);
        };
    }

    private MethodSpec evaluateIntermediate() {
        return MethodSpec.methodBuilder("evaluateIntermediate")
                .addAnnotation(Override.class).addModifiers(Modifier.PUBLIC)
                .addParameter(BLOCK_ARRAY, "blocks").addParameter(TypeName.INT, "offset").addParameter(DRIVER_CONTEXT, "driverContext")
                .addStatement("state.toIntermediate(blocks, offset, driverContext)")
                .build();
    }

    private MethodSpec evaluateFinal() {
        MethodSpec.Builder builder = MethodSpec.methodBuilder("evaluateFinal")
                .addAnnotation(Override.class).addModifiers(Modifier.PUBLIC)
                .addParameter(BLOCK_ARRAY, "blocks").addParameter(TypeName.INT, "offset").addParameter(DRIVER_CONTEXT, "driverContext");
        if (stateTypeHasSeen) {
            builder.beginControlFlow("if (state.seen() == false)")
                    .addStatement("blocks[offset] = driverContext.blockFactory().newConstantNullBlock(1)")
                    .addStatement("return").endControlFlow();
        }
        if (evaluateFinal == null) {
            String method = primitiveStateMethod();
            builder.addStatement("blocks[offset] = driverContext.blockFactory().newConstant$LBlockWith(state.$L(), 1)", firstUpper(method.replace("Value", "")), method);
        } else {
            builder.addStatement("blocks[offset] = $T.evaluateFinal(state, driverContext)", declarationType);
        }
        return builder.build();
    }

    private MethodSpec toStringMethod() {
        return MethodSpec.methodBuilder("toString")
                .addAnnotation(Override.class).addModifiers(Modifier.PUBLIC).returns(String.class)
                .addStatement("$T sb = new $T()", StringBuilder.class, StringBuilder.class)
                .addStatement("sb.append(getClass().getSimpleName()).append(\"[\")")
                .addStatement("sb.append(\"channels=\").append(channels)")
                .addStatement("sb.append(\"]\")")
                .addStatement("return sb.toString()")
                .build();
    }

    private MethodSpec close() {
        return MethodSpec.methodBuilder("close").addAnnotation(Override.class).addModifiers(Modifier.PUBLIC)
                .addStatement("state.close()").build();
    }

    private boolean hasPrimitiveState() {
        return switch (stateType.toString()) {
            case "org.elasticsearch.compute.aggregation.IntState", "org.elasticsearch.compute.aggregation.LongState",
                    "org.elasticsearch.compute.aggregation.DoubleState" -> true;
            default -> false;
        };
    }
}