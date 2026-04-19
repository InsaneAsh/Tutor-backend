package com.vava.backend.DTO;

import lombok.Data;

@Data
public class PaginationDTO {
    private Integer pageCount;
    private Integer pageSize;
    private Integer currentPage;
    private Long total;
}
