package com.example.library.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

import java.time.LocalDateTime;

/** 读者（这里是“借书证”的持有者，不是登录账号） */
@Data
@TableName("reader")
public class Reader {

    @TableId(type = IdType.AUTO)
    private Long id;

    @NotBlank(message = "借书证号不能为空")
    @Pattern(regexp = "^[0-9A-Za-z]{4,20}$", message = "借书证号为 4~20 位数字或字母")
    private String readerNo;

    @NotBlank(message = "姓名不能为空")
    private String name;

    private String gender;

    @Pattern(regexp = "^$|^1[0-9]{10}$", message = "手机号格式不正确")
    private String phone;

    private String department;

    /** 最多可同时借阅册数 */
    @NotNull(message = "可借册数不能为空")
    @Min(value = 1, message = "可借册数至少为 1")
    @Max(value = 20, message = "可借册数最多为 20")
    private Integer maxBorrow;

    /** 1 正常 0 停用 */
    private Integer status;

    private LocalDateTime createTime;
}
