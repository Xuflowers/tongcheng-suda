package com.tongcheng.suda.dto;

import lombok.Data;

import java.util.List;

/**
 * 分页结果：总数 + 当前页数据，所有列表型接口统一使用该结构。
 */
@Data
public class PageResult<T> {

    private long total;
    private List<T> list;

    public static <T> PageResult<T> of(long total, List<T> list) {
        PageResult<T> result = new PageResult<>();
        result.setTotal(total);
        result.setList(list);
        return result;
    }
}
