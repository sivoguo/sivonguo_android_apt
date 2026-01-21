package com.sivon.annotations;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * View绑定注解，用于标记需要自动绑定的View组件
 * 使用此注解可以避免手动调用findViewById
 */
@Target(ElementType.FIELD) // 指定注解应用在字段上
@Retention(RetentionPolicy.CLASS) // 注解保留在编译时，不会出现在运行时
public @interface ViewBind {
    /**
     * @return 绑定的视图ID，默认为-1表示必须指定ID
     */
    String value();
}