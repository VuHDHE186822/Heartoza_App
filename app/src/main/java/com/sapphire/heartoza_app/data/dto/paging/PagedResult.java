package com.sapphire.heartoza_app.data.dto.paging;

public class PagedResult<T> {
    public java.util.List<T> items;
    public Integer page;
    public Integer pageSize;
    public Integer totalItems;
    public Integer totalPages;
}
