package com.betheone8.mediagamecollection.service;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.NOT_FOUND)
public class TagNotFoundException extends RuntimeException {

    public TagNotFoundException(Long id) {
        super("未找到 ID 为 " + id + " 的标签");
    }
}
