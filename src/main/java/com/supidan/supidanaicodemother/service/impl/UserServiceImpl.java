package com.supidan.supidanaicodemother.service.impl;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import com.supidan.supidanaicodemother.constant.UserConstant;
import com.supidan.supidanaicodemother.entity.dto.user.UserQueryRequest;
import com.supidan.supidanaicodemother.entity.po.User;
import com.supidan.supidanaicodemother.entity.vo.LoginUserVO;
import com.supidan.supidanaicodemother.entity.vo.UserVO;
import com.supidan.supidanaicodemother.enums.UserRoleEnum;
import com.supidan.supidanaicodemother.exception.BusinessException;
import com.supidan.supidanaicodemother.exception.ErrorCode;
import com.supidan.supidanaicodemother.mapper.UserMapper;
import com.supidan.supidanaicodemother.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;

/**
 * 用户服务层实现。
 *
 * @author <a href="https://github.com/3128837476-hug">程序员supidan</a>
 */
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User>  implements UserService{

    /**
     * 用户注册
     *
     * @param userAccount   用户账户
     * @param userPassword  用户密码
     * @param checkPassword 校验密码
     * @return 新用户 id
     */
    @Override
    public long register(String userAccount, String userPassword, String checkPassword) {
        //1.校验传输内容
        if (userAccount == null || userAccount.length() < 4) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "用户账号过短");
        }
        if (userPassword == null || userPassword.length() < 8){
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "用户密码过短");
        }
        if (checkPassword == null || checkPassword.length() < 8){
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "确认密码过短");
        }
        if (!userPassword.equals(checkPassword)){
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "密码不一致");
        }
        //2.检查存在用户
        QueryWrapper queryWrapper = QueryWrapper.create();
        queryWrapper.eq(User::getUserAccount, userAccount);
        long count = this.mapper.selectCountByQuery(queryWrapper);
        if(count>0){
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "用户已存在");
        }
        //3。加密密码
        String encreptedPassword = getEncreptedPassword(userPassword);
        //4.保存用户
        User user = new User();
        user.setId(0L);
        user.setUserAccount(userAccount);
        user.setUserPassword(encreptedPassword);
        user.setUserName("无名");
        user.setUserRole(UserRoleEnum.USER.getValue());
        boolean result = this.save( user);
        if(! result){
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "注册失败,数据库失败");
        }
        return user.getId();
    }
    @Override
    public LoginUserVO getLoginUserVO(User user){
        if (user == null){
            return null;
        }
        LoginUserVO loginUserVO = new LoginUserVO();
        BeanUtil.copyProperties(user, loginUserVO);
        return loginUserVO;
    }

    @Override
    public LoginUserVO userLogin(String userAccount, String userPassword, HttpServletRequest request) {
        //1.校验传输内容
        if(StrUtil.hasBlank(userAccount, userPassword)){
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "参数为空");
        }
        if (userAccount.length() < 4){
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "用户账号错误");
        }
        if (userPassword.length() < 8){
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "用户密码错误");
        }
        //2.检查用户信息
        QueryWrapper queryWrapper = QueryWrapper.create();
        queryWrapper.eq(User::getUserAccount, userAccount);
        User user = this.mapper.selectOneByQuery(queryWrapper);
        if(user == null){
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "用户不存在");
        }
        String encreptedPassword = getEncreptedPassword(userPassword);
        if(! encreptedPassword.equals(user.getUserPassword())){
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "密码错误");
        }
        //3.将当前登录态存入
        request.getSession().setAttribute(UserConstant.USER_LOGIN_STATE,user);
        //4.返回脱敏用户信息
        return getLoginUserVO( user);
    }

    @Override
    public boolean userLogout(HttpServletRequest request) {
        Object objuser = request.getSession().getAttribute(UserConstant.USER_LOGIN_STATE);
        //先判断是否登录
        if (objuser == null){
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "未登录");
        }
        //移除登录态
        request.getSession().removeAttribute(UserConstant.USER_LOGIN_STATE);
        return true;
    }

    @Override
    public User getLoginUser(HttpServletRequest request) {

        //检验是否登录Object
        Object userobj = request.getSession().getAttribute(UserConstant.USER_LOGIN_STATE);
        if(userobj == null){
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "未登录");
        }
        User currentUser = (User) userobj;
        if(currentUser.getId() == null){
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "未登录");
        }
        //从数据库查询(追求性能的话可以注释，直接返回上述结果)
        long userId = currentUser.getId();
        currentUser = this.getById(userId);
        if (currentUser == null){
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR);
        }
        return currentUser;
    }

    @Override
    public UserVO getUserVO(User user) {
        if (user == null){
            return null;
        }
        UserVO userVO = new UserVO();
        BeanUtil.copyProperties(user, userVO);
        return userVO;
    }

    @Override
    public List<UserVO> getUserVOList(List<User> userList) {
        if(CollUtil.isEmpty(userList)){
            return new ArrayList<>();
        }
        return userList.stream().map(this::getUserVO).collect(Collectors.toList());
    }

    @Override
    public QueryWrapper getQueryWrapper(UserQueryRequest userQueryRequest) {
     if(userQueryRequest== null){
         throw new BusinessException(ErrorCode.PARAMS_ERROR);
     }
        Long id = userQueryRequest.getId();
        String userAccount = userQueryRequest.getUserAccount();
        String userName = userQueryRequest.getUserName();
        String userProfile = userQueryRequest.getUserProfile();
        String userRole = userQueryRequest.getUserRole();
        String sortField = userQueryRequest.getSortField();
        String sortOrder = userQueryRequest.getSortOrder();

        return  QueryWrapper.create()
                .eq("id", id)
                .eq("userAccount", userAccount)
                .like("userName", userName)
                .like("userProfile", userProfile)
                .like("userRole", userRole)
                .orderBy(sortField, "ascend".equals(sortOrder));

    }

    /**
     * 获取加密密码
     * @param userPassword
     * @return
     */
    @Override
     public   String getEncreptedPassword(String userPassword) {
     final  String salt = "supidan";
     return DigestUtils.md5DigestAsHex((salt + userPassword).getBytes());
    }
}
