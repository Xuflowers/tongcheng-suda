package com.tongcheng.suda.common;

import lombok.Data;

import java.util.Collections;
import java.util.List;

/**
 * 简易分页返回体，避免为课程项目引入分页插件。
 */
@Data
public class PageResult<T> {

    private long total;
    private List<T> list;

    public static <T> PageResult<T> of(long total, List<T> list) {
        PageResult<T> result = new PageResult<>();
        result.setTotal(total);
        result.setList(list == null ? Collections.emptyList() : list);
        return result;
    }
}
