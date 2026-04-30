package com.supidan.supidanaicodemother.entity.dto.user;

import lombok.Data;

import java.io.Serializable;

@Data
public class UserDeleteRequest implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;

}
