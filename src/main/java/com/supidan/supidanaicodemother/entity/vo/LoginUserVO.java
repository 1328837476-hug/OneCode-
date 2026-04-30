package com.supidan.supidanaicodemother.entity.vo;

import com.mybatisflex.annotation.Column;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;
@Data
public class LoginUserVO implements Serializable{
    /**
     * 用户 响应类
     *
     * @author <a href="https://github.com/3128837476-hug">程序员supidan</a>
     */


        private static final long serialVersionUID = 1L;

        /**
         * id
         */
        private Long id;

        /**
         * 账号
         */
        @Column("userAccount")
        private String userAccount;

        /**
         * 用户昵称
         */
        @Column("userName")
        private String userName;

        /**
         * 用户头像
         */
        @Column("userAvatar")
        private String userAvatar;

        /**
         * 用户简介
         */
        @Column("userProfile")
        private String userProfile;

        /**
         * 用户角色：user/admin
         */
        @Column("userRole")
        private String userRole;

        /**
         * 创建时间
         */
        @Column("createTime")
        private LocalDateTime createTime;

        /**
         * 更新时间
         */
        @Column("updateTime")
        private LocalDateTime updateTime;


        /**
         * 会员过期时间
         */
        @Column("vipExpireTime")
        private LocalDateTime vipExpireTime;

        /**
         * 会员编号
         */
        @Column("vipNumber")
        private Long vipNumber;




}
