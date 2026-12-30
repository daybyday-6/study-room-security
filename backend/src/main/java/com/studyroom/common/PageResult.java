package com.studyroom.common;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

/**
 * 简单分页结果
 */
@Data
@AllArgsConstructor
public class PageResult<T> {
    private List<T> list;
    private Long total;
    private Integer pageNum;
    private Integer pageSize;
}
