package com.supidan.supidanaicodemother.aop;

import com.supidan.supidanaicodemother.annotation.AuthCheck;
import com.supidan.supidanaicodemother.entity.po.User;
import com.supidan.supidanaicodemother.enums.UserRoleEnum;
import com.supidan.supidanaicodemother.exception.BusinessException;
import com.supidan.supidanaicodemother.exception.ErrorCode;
import com.supidan.supidanaicodemother.service.UserService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.Arrays;
import java.util.List;

@Aspect
@Component
public class AuthInterceptor {
    @Resource
    private UserService userService;

    /**
     * 不需要登录就能访问的路径（Knife4j文档路径）
     */
    private static final List<String> EXCLUDE_PATHS = Arrays.asList(
            "/doc.html",
            "/swagger-ui",
            "/v3/api-docs",
            "/swagger-resources",
            "/webjars"
    );

    @Around("@annotation(authcheck)")
    public Object doInterceptor(ProceedingJoinPoint joinPoint, AuthCheck authcheck) throws Throwable {
        String mustrole=authcheck.mustRole();
        RequestAttributes requestAttributes = RequestContextHolder.getRequestAttributes();
        HttpServletRequest request=((ServletRequestAttributes) requestAttributes).getRequest();
        
        // 放行 Knife4j 文档路径
        String requestPath = request.getRequestURI();
        for (String excludePath : EXCLUDE_PATHS) {
            if (requestPath.startsWith(excludePath)) {
                return joinPoint.proceed();
            }
        }
        
        //获取当前用户
        User loginUserVO=userService.getLoginUser(request);
        UserRoleEnum mustRoleEnum=UserRoleEnum.getEnumByValue(mustrole);
        //判断权限是否通过，放行
        //不需要权限，放行
        if(mustrole==null){
            return joinPoint.proceed();
        }
        //需要权限，判断权限
        UserRoleEnum userRoleEnum=UserRoleEnum.getEnumByValue(loginUserVO.getUserRole());
        //没有权限，拒绝
        if(userRoleEnum==null){
            throw new BusinessException(ErrorCode.NO_AUTH_ERROR);
        }
       //要求管理员权限，但是没有权限，拒绝
        if(UserRoleEnum.ADMIN.getRole().equals(mustrole)&& !userRoleEnum.equals(UserRoleEnum.ADMIN)){
            throw new BusinessException(ErrorCode.NO_AUTH_ERROR);
        }
        return joinPoint.proceed();
    }
}
