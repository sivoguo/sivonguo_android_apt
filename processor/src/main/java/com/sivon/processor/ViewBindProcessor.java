package com.sivon.processor;

import com.google.auto.service.AutoService;
import com.sivon.annotations.ViewBind;

import javax.annotation.processing.*;
import javax.lang.model.SourceVersion;
import javax.lang.model.element.*;
import javax.lang.model.util.Elements;
import javax.tools.Diagnostic;
import javax.tools.JavaFileObject;
import java.io.IOException;
import java.io.Writer;
import java.util.*;

/**
 * ViewBindProcessor 是一个注解处理器，用于处理 @ViewBind 注解并自动生成视图绑定代码。
 * 它会在编译时扫描带有 @ViewBind 注解的字段，并生成对应的绑定类，从而避免手动编写 findViewById 代码。
 */
@AutoService(Processor.class)
@SupportedAnnotationTypes("com.sivon.annotations.ViewBind")
@SupportedSourceVersion(SourceVersion.RELEASE_11)
public class ViewBindProcessor extends AbstractProcessor {

    private Messager messager; // 用于在编译时输出诊断信息
    private Elements elementUtils; // 用于处理元素（类、字段等）
    private Filer filer; // 用于生成新的Java文件

    /**
     * 初始化处理器，获取必要的工具类。
     * @param processingEnv 处理环境，提供各种工具和服务
     */
    @Override
    public synchronized void init(ProcessingEnvironment processingEnv) {
        super.init(processingEnv);
        messager = processingEnv.getMessager(); // 获取消息输出工具
        elementUtils = processingEnv.getElementUtils(); // 获取元素处理工具
        filer = processingEnv.getFiler(); // 获取文件生成工具
    }

    /**
     * 处理注解的核心方法，扫描并处理所有带有 @ViewBind 注解的元素。
     * @param annotations 要处理的注解类型集合
     * @param roundEnv 编译回合环境，提供访问被注解元素的能力
     * @return 是否处理了这些注解
     */
    @Override
    public boolean process(Set<? extends TypeElement> annotations, RoundEnvironment roundEnv) {
        // 获取所有被 @ViewBind 注解标记的元素
        Set<? extends Element> elements = roundEnv.getElementsAnnotatedWith(ViewBind.class);

        // 按类名分组存储需要处理的字段
        Map<String, List<Element>> groupByClass = new HashMap<>();

        // 遍历所有被注解的元素
        for (Element element : elements) {
            // 检查元素是否是字段
            if (!element.getKind().isField()) {
                // 如果不是字段，输出错误信息
                messager.printMessage(Diagnostic.Kind.ERROR, "Only fields can be annotated with @ViewBind", element);
                return true;
            }

            // 获取包含该字段的类名
            String className = element.getEnclosingElement().toString();
            // 将字段按类名分组
            groupByClass.computeIfAbsent(className, k -> new ArrayList<>()).add(element);
        }

        // 为每个类生成视图绑定代码
        for (Map.Entry<String, List<Element>> entry : groupByClass.entrySet()) {
            try {
                generateViewBinder(entry.getKey(), entry.getValue());
            } catch (IOException e) {
                // 输出生成文件时的错误信息
                messager.printMessage(Diagnostic.Kind.ERROR, "Error generating view binder: " + e.getMessage());
            }
        }

        return true;
    }

    /**
     * 生成视图绑定类的代码。
     * @param className 目标类的完整类名
     * @param elements 该类中需要绑定的字段列表
     * @throws IOException 生成文件时可能抛出的异常
     */
    private void generateViewBinder(String className, List<Element> elements) throws IOException {
        // 获取类所在的包名
        String packageName = elementUtils.getPackageOf(elements.get(0)).getQualifiedName().toString();
        // 提取简单类名（不含包名）
        String simpleClassName = className.substring(className.lastIndexOf('.') + 1);
        // 生成绑定类名，格式为 "原类名_ViewBinder"
        String binderClassName = simpleClassName + "_ViewBinder";

        // 创建新的Java文件
        JavaFileObject javaFile = filer.createSourceFile(packageName + "." + binderClassName);
        Writer writer = javaFile.openWriter();

        try {
            // 写入包声明
            writer.write("package " + packageName + ";\n\n");

            // 写入导入语句
            writer.write("import com.sivon.api.ViewBinder;\n");
            writer.write("import android.app.Activity;\n");
            writer.write("import android.view.View;\n\n");

            // 写入类声明
            writer.write("public class " + binderClassName + " implements ViewBinder<" + simpleClassName + "> {\n\n");

            // 写入bind方法（针对Activity）
            writer.write("    @Override\n");
            writer.write("    public void bind(" + simpleClassName + " activity) {\n");
            writer.write("        bind(activity, activity);\n");
            writer.write("    }\n\n");

            // 写入bind方法（通用版本）
            writer.write("    @Override\n");
            writer.write("    public void bind(" + simpleClassName + " target, Object source) {\n");

            // 为每个字段生成绑定代码
            for (Element element : elements) {
                ViewBind annotation = element.getAnnotation(ViewBind.class);
                String resourceName = annotation.value();
                String fieldName = element.getSimpleName().toString();
                String fieldType = element.asType().toString();

                // 生成字段绑定代码
                writer.write("        target." + fieldName + " = (" + fieldType + ") ");
                writer.write("((source instanceof Activity) ? ");
                writer.write("((Activity) source).findViewById(((Activity) source).getResources().getIdentifier(");
                writer.write("\"" + resourceName + "\", \"id\", ((Activity) source).getPackageName())) : ");
                writer.write("((View) source).findViewById(((View) source).getResources().getIdentifier(");
                writer.write("\"" + resourceName + "\", \"id\", ((View) source).getContext().getPackageName())));\n");
            }

            // 结束bind方法
            writer.write("    }\n");

            // 结束类
            writer.write("}\n");
        } finally {
            // 关闭写入器
            writer.close();
        }
    }
}