项目结构明细

1. 注解模块 (annotations)
2. API模块 (api)
3. 处理器模块 (processor)
4. 应用模块 (app)


注解处理器类编写完后，还需要创建一个 java META_INF 文件来告诉系统具有注解处理功能。Java 代码在编译的时候，系统编译器会查找所有的 META_INF 中的注册的注解处理器来处理注解。

在项目中创建如下目录：
src/main/resources/META_INF/services

```
resources
        - META-INF
              - services
                    - javax.annotation.processing.Processor

```
在 services 目录下面创建一个名字为 “javax.annotation.processing.Processor” 的文本文件，Processor内容如下：

```
com.sivon.processor.ViewBindProcessor   # 指定处理器全类名
```

注解处理器依赖
```
    annotationProcessor 'com.google.auto.service:auto-service:1.0.1'
    compileOnly 'com.google.auto.service:auto-service:1.0.1'
```
