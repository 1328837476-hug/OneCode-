package com.supidan.supidanaicodemother.service;

import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.core.service.IService;
import com.supidan.supidanaicodemother.entity.dto.app.AppAddRequest;
import com.supidan.supidanaicodemother.entity.dto.app.AppQueryRequest;
import com.supidan.supidanaicodemother.entity.po.App;
import com.supidan.supidanaicodemother.entity.po.User;
import com.supidan.supidanaicodemother.entity.vo.AppVO;
import reactor.core.publisher.Flux;

import java.util.List;


/**
 * 应用 服务层。
 *
 * @author <a href="https://github.com/3128837476-hug">程序员supidan</a>
 */
public interface AppService extends IService<App> {

    AppVO getAppVo(App app);

    QueryWrapper getQueryWrapper(AppQueryRequest queryRequest);

    List<AppVO> getAppVoList(List<App> appList);

    Flux<String> chatToGenCode(Long appId, String message, User loginAppUser);

    String deploy(Long appId, User loginAppUser);

    Long createApp (AppAddRequest appAddRequest, User loginAppUser);
}
