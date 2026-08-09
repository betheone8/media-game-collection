package com.betheone8.mediagamecollection.web.error;

import com.betheone8.mediagamecollection.service.CollectionItemNotFoundException;
import com.betheone8.mediagamecollection.service.TagNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.resource.NoResourceFoundException;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(CollectionItemNotFoundException.class)
    public ModelAndView handleNotFound(CollectionItemNotFoundException exception) {
        return errorView(HttpStatus.NOT_FOUND, "404", "页面不存在", exception.getMessage());
    }

    @ExceptionHandler(TagNotFoundException.class)
    public ModelAndView handleTagNotFound(TagNotFoundException exception) {
        return errorView(HttpStatus.NOT_FOUND, "404", "页面不存在", exception.getMessage());
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ModelAndView handleTypeMismatch(MethodArgumentTypeMismatchException exception) {
        return errorView(HttpStatus.BAD_REQUEST, "400", "请求参数不正确", "请求中的参数格式不正确，请检查后重试。");
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ModelAndView handleNoResource(NoResourceFoundException exception) {
        return errorView(HttpStatus.NOT_FOUND, "404", "页面不存在", "你要找的内容不存在或已被删除。");
    }

    @ExceptionHandler(Exception.class)
    public ModelAndView handleUnexpected(Exception exception) {
        return errorView(HttpStatus.INTERNAL_SERVER_ERROR, "500", "服务器开小差了", "服务暂时不可用，请稍后重试。");
    }

    private static ModelAndView errorView(HttpStatus status, String code, String title, String message) {
        ModelAndView modelAndView = new ModelAndView("error/" + code);
        modelAndView.setStatus(status);
        modelAndView.addObject("status", status.value());
        modelAndView.addObject("errorTitle", title);
        modelAndView.addObject("message", message);
        return modelAndView;
    }
}
