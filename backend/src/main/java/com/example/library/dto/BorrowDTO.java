package com.example.library.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/** 借书请求：一条记录 = 一个读者借一本书 */
@Data
public class BorrowDTO {

    @NotNull(message = "请选择读者")
    private Long readerId;

    @NotNull(message = "请选择图书")
    private Long bookId;
}
