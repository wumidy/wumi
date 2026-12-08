package com.wumi.common;

import org.apache.ibatis.executor.Executor;
import org.apache.ibatis.mapping.MappedStatement;
import org.apache.ibatis.mapping.SqlCommandType;
import org.apache.ibatis.plugin.Interceptor;
import org.apache.ibatis.plugin.Intercepts;
import org.apache.ibatis.plugin.Invocation;
import org.apache.ibatis.plugin.Plugin;
import org.apache.ibatis.plugin.Signature;
import org.springframework.stereotype.Component;

import java.lang.reflect.Field;
import java.time.LocalDateTime;
import java.util.Properties;

/**
 * MyBatis 拦截器：insert 自动填充 createTime/updateTime，update 填充 updateTime。
 * 约定：实体字段名 createTime / updateTime（LocalDateTime），对应列 create_time / update_time。
 */
@Intercepts({
        @Signature(type = Executor.class, method = "update", args = {MappedStatement.class, Object.class})
})
@Component
public class MetaObjectHandler implements Interceptor {

    /** 拦截 Executor.update，对非 Map/Collection 的实体参数填充公共字段 */
    @Override
    public Object intercept(Invocation invocation) throws Throwable {
        MappedStatement ms = (MappedStatement) invocation.getArgs()[0];
        Object param = invocation.getArgs()[1];
        if (param != null && !(param instanceof java.util.Map) && !(param instanceof java.util.Collection)) {
            fill(param, ms.getSqlCommandType());
        }
        return invocation.proceed();
    }

    /** 根据 SQL 类型填充 createTime/updateTime */
    private void fill(Object obj, SqlCommandType type) {
        LocalDateTime now = LocalDateTime.now();
        try {
            if (type == SqlCommandType.INSERT) {
                setIfAbsent(obj, "createTime", now);
                setIfAbsent(obj, "updateTime", now);
            } else if (type == SqlCommandType.UPDATE) {
                setIfAbsent(obj, "updateTime", now);
            }
        } catch (Exception ignored) {
            // 无对应字段时忽略
        }
    }

    /** 字段不存在或已赋值则跳过，否则写入当前时间 */
    private void setIfAbsent(Object obj, String fieldName, LocalDateTime value) throws Exception {
        Field f = findField(obj.getClass(), fieldName);
        if (f == null) {
            return;
        }
        f.setAccessible(true);
        if (f.get(obj) == null) {
            f.set(obj, value);
        }
    }

    /** 沿继承链向上查找字段 */
    private Field findField(Class<?> clazz, String name) {
        while (clazz != null) {
            try {
                return clazz.getDeclaredField(name);
            } catch (NoSuchFieldException e) {
                clazz = clazz.getSuperclass();
            }
        }
        return null;
    }

    @Override
    public Object plugin(Object target) {
        return Plugin.wrap(target, this);
    }

    @Override
    public void setProperties(Properties properties) {
    }
}
