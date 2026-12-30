package com.example.library.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/** 系统用户（后台登录账号） */
@Data
@TableName("sys_user")
public class SysUser {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String username;

    /** 数据库中存的是 MD5 摘要，查询时不用把它返回给前端 */
    private String password;

    private String realName;

    private String role;

    private Integer status;

    private LocalDateTime createTime;
}
