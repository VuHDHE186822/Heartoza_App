package com.sapphire.heartoza_app.data.dto.paging;

import com.google.gson.annotations.SerializedName;

import java.util.List;

public class PagedResponse<T> {
    @SerializedName(value = "page", alternate = {"Page"})
    public Integer page;

    @SerializedName(value = "pageSize", alternate = {"PageSize"})
    public Integer pageSize;

    @SerializedName(value = "total", alternate = {"Total"})
    public Integer total;

    @SerializedName(value = "items", alternate = {"Items"})
    public List<T> items;
}