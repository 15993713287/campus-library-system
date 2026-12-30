package com.example.library.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** 图书 */
@Data
@TableName("book")
public class Book {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** ISBN 是业务主键，同一 ISBN 只能登记一次 */
    @NotBlank(message = "ISBN 不能为空")
    @Pattern(regexp = "^[0-9\\-Xx]{10,20}$", message = "ISBN 只能是 10~20 位数字、-、X")
    private String isbn;

    @NotBlank(message = "书名不能为空")
    @Size(max = 100, message = "书名最多 100 字")
    private String title;

    @NotBlank(message = "作者不能为空")
    @Size(max = 50, message = "作者最多 50 字")
    private String author;

    @Size(max = 80, message = "出版社最多 80 字")
    private String publisher;

    @Size(max = 20, message = "分类最多 20 字")
    private String category;

    @DecimalMin(value = "0.0", message = "定价不能为负数")
    private BigDecimal price;

    /** 馆藏总册数 */
    @NotNull(message = "馆藏总数不能为空")
    @Min(value = 1, message = "馆藏总数至少为 1")
    private Integer totalStock;

    /** 当前可借册数：由借还书业务维护，新增图书时等于总册数 */
    private Integer availableStock;

    /** 1 上架 0 下架 */
    private Integer status;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
