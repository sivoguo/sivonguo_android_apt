package com.sivon.api;


/**
 * View绑定器接口
 * 由注解处理器自动生成具体的实现类
 */
public interface ViewBinder<T> {
    /**
     * 绑定View到Activity
     * @param activity Activity实例
     */
    void bind(T activity);

    /**
     * 绑定View到目标对象
     * @param target 目标对象
     * @param source View源
     */
    void bind(T target, Object source);
}