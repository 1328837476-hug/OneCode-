package com.supidan.supidanaicodemother.service.impl;
import java.io.File;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.StrUtil;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import com.supidan.supidanaicodemother.ai.AiCodeGenTypeRoutingService;
import com.supidan.supidanaicodemother.ai.AiCodeGeneratorFacade;
import com.supidan.supidanaicodemother.constant.AppConstant;
import com.supidan.supidanaicodemother.core.parser.CodeparserExecutor;
import com.supidan.supidanaicodemother.core.saver.CodeFileSaverExecutor;
import com.supidan.supidanaicodemother.entity.dto.app.AppAddRequest;
import com.supidan.supidanaicodemother.entity.dto.app.AppQueryRequest;
import com.supidan.supidanaicodemother.entity.po.App;
import com.supidan.supidanaicodemother.entity.po.User;
import com.supidan.supidanaicodemother.entity.vo.AppVO;
import com.supidan.supidanaicodemother.entity.vo.UserVO;
import com.supidan.supidanaicodemother.enums.ChatHistoryMessageTypeEnum;
import com.supidan.supidanaicodemother.enums.CodeGenTypeEnum;
import com.supidan.supidanaicodemother.exception.BusinessException;
import com.supidan.supidanaicodemother.exception.ErrorCode;
import com.supidan.supidanaicodemother.exception.ThrowUtils;
import com.supidan.supidanaicodemother.mapper.AppMapper;
import com.supidan.supidanaicodemother.service.AppService;
import com.supidan.supidanaicodemother.service.ChatHistoryService;
import com.supidan.supidanaicodemother.service.UserService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import net.bytebuddy.implementation.bytecode.Throw;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

/**
 * 应用 服务层实现。
 *
 * @author <a href="https://github.com/3128837476-hug">程序员supidan</a>
 */
@Service
@Slf4j
public class AppServiceImpl extends ServiceImpl<AppMapper, App>  implements AppService{

    @Resource
    private UserService userService;

    @Resource
    private ChatHistoryService chatHistoryService;
    @Resource
    private AiCodeGeneratorFacade aiCodeGeneratorFacade;
    @Resource
    private ScreenshotServiceImpl screenshotService;
    @Autowired
    private ScreenshotServiceImpl screenshotServiceImpl;
    @Autowired
    private AiCodeGenTypeRoutingService aiCodeGenTypeRoutingService;

    @Override
    public AppVO getAppVo(App app) {
        if (app == null){
            return null;
        }
        AppVO appVO = new AppVO();
        BeanUtil.copyProperties(app, appVO);
        //关联查询用户信息
        Long userId = app.getUserId();
        if (userId != null){
            User user = userService.getById(userId);
            UserVO userVO = userService.getUserVO(user);
            appVO.setUser(userVO);
        }
        return appVO;
    }

    @Override
    public QueryWrapper getQueryWrapper(AppQueryRequest queryRequest) {
        if (queryRequest == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        Long id = queryRequest.getId();
        String appName = queryRequest.getAppName();
        String cover = queryRequest.getCover();
        String initPrompt = queryRequest.getInitPrompt();
        String codeGenType = queryRequest.getCodeGenType();
        String deployKey = queryRequest.getDeployKey();
        Integer priority = queryRequest.getPriority();
        Long userId = queryRequest.getUserId();
        String sortField = queryRequest.getSortField();
        String sortOrder = queryRequest.getSortOrder();
        return  QueryWrapper.create()
                .eq("id", id)
                .like("appName", appName)
                .like("cover", cover)
                .like("initPrompt", initPrompt)
                .eq("codeGenType", codeGenType)
                .eq("deployKey", deployKey)
                .eq("priority", priority)
                .eq("userId", userId)
                .orderBy(sortField, "ascend".equals(sortOrder));

    }

    @Override
    public List<AppVO> getAppVoList(List<App> appList) {
        if (CollUtil.isEmpty(appList)){
            return new ArrayList();
        }
        //批量获取用户信息
        Set<Long> userIdSet = appList.stream()
                .map(App::getUserId)
                .filter(userId -> userId != null)
                .collect(Collectors.toSet());
        Map<Long, UserVO> userVoMap = userService.listByIds(userIdSet).stream()
                .collect(Collectors.toMap(User::getId, user -> userService.getUserVO(user)));
        return appList.stream()
                .map(app -> {
                    AppVO appVO = getAppVo(app);
                    UserVO userVO = userVoMap.get(app.getUserId());
                    appVO.setUser(userVO);
                    return appVO;
                }).collect(Collectors.toList());
    }

    @Override
    public Flux<String> chatToGenCode(Long appId, String message, User loginAppUser) {
        //1.参数校验
        if (appId == null || loginAppUser == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        //2.查询应用信息
        App app = this.getById(appId);
        ThrowUtils.throwIf(app == null, ErrorCode.NOT_FOUND_ERROR,"应用不存在");
        //3.验证用户是否有权限访问该应用，仅本人可以生成代码
        ThrowUtils.throwIf(!app.getUserId().equals(loginAppUser.getId()), ErrorCode.NO_AUTH_ERROR,"无权限访问该应用");
        //4.获取应用的代码生成类型
        String codeGenType = app.getCodeGenType();
        CodeGenTypeEnum codeGenTypeEnum = CodeGenTypeEnum.getTypeEnumByValue(codeGenType);
        if (codeGenTypeEnum == null){
            throw new BusinessException(ErrorCode.SYSTEM_ERROR,"不支持的代码生成类型");
        }
        //5.通过校验后，添加用户消息记录到对话历史
        chatHistoryService.addChatMessage(appId, message, ChatHistoryMessageTypeEnum.USER.getValue(), loginAppUser.getId());
        //6.调用AI代码生成
        Flux<String> contentFlux = aiCodeGeneratorFacade.generateAndSaveCodeStream(message, codeGenTypeEnum, appId);
        //7.收集AI响应内容并在完成记录后记录到对话历史
        StringBuilder aiRespopnseBuilder = new StringBuilder();
        return contentFlux
                .map(chunk ->{
                //实时收集代码块
                aiRespopnseBuilder.append(chunk);
                return chunk;
                })
                .doOnComplete(() ->{
                String aiResponse = aiRespopnseBuilder.toString();
                if (StrUtil.isNotBlank(aiResponse)){
                    chatHistoryService.addChatMessage(appId, aiResponse, ChatHistoryMessageTypeEnum.AI.getValue(), loginAppUser.getId());
                };
                })
                .doOnError(error ->{
                    //如果Ai回复失败也要记录
                    String errorMessage = "AI回复失败"+error.getMessage();
                    chatHistoryService.addChatMessage(appId, errorMessage, ChatHistoryMessageTypeEnum.AI.getValue(), loginAppUser.getId());
                });
    }

    @Override
    public String deploy(Long appId, User loginAppUser) {
        //1.参数校验
        ThrowUtils.throwIf(appId == null || loginAppUser == null, ErrorCode.PARAMS_ERROR,"应用ID不能为空");
        ThrowUtils.throwIf(loginAppUser == null, ErrorCode.NO_AUTH_ERROR,"用户未登录");
        //2.查询应用信息
        App app = this.getById(appId);
        ThrowUtils.throwIf(app == null, ErrorCode.NOT_FOUND_ERROR,"应用不存在");
        //3.验证用户是否有权限访问该应用，仅本人可以部署应用
        if (!app.getUserId().equals(loginAppUser.getId())){
            throw new BusinessException(ErrorCode.NO_AUTH_ERROR,"无权限访问该应用");
        }
        //4.检查是否有deployKey
        String deployKey = app.getDeployKey();
        //没有则生成6位deployKey
        if (StrUtil.isBlank(deployKey)){
            deployKey = RandomUtil.randomString(6);
        }
        //5，获取代码生成类型，构建源目录路径
        String codeGenType = app.getCodeGenType();
        String sourceDirName = codeGenType + File.separator + appId;
        String sourceDirPath = AppConstant.CODE_OUTPUT_ROOT_DIR+ File.separator + sourceDirName;
        //6.检查源目录路径是否存在
        File sourceDir = new File(sourceDirPath);
        if (!sourceDir.exists() || !sourceDir.isDirectory()){
            throw new BusinessException(ErrorCode.SYSTEM_ERROR,"应用代码不存在，请先生成代码");
        }
        //7.复制文件至部署路径
        String deployDirPath = AppConstant.CODE_DEPLOY_ROOT_DIR+ File.separator + deployKey;
        try {

            //复制文件
            FileUtil.copyContent(sourceDir, new File(deployDirPath), true);
        } catch (Exception e) {
            throw new BusinessException(ErrorCode.SYSTEM_ERROR,"部署失败"+e.getMessage());
        }
        //8.更新应用的deployKey和部署时间
        App updateApp = new App();
        updateApp.setId(appId);
        updateApp.setDeployKey(deployKey);
        updateApp.setDeployedTime(LocalDateTime.now());
        boolean updateResult = this.updateById(updateApp);
        ThrowUtils.throwIf(!updateResult, ErrorCode.SYSTEM_ERROR,"更新应用部署信息失败");
        //9.构建应用访问url
        String appDeployUrl = String.format("%s/%s/", AppConstant.CODE_DEPLOY_HOST, deployKey);
        //10.异步生成截图并更新应用封面
        generateAppScreenshotAsync(appId, appDeployUrl);
        //11.返回可访问的url
        return appDeployUrl;
    }

    @Override
    public Long createApp(AppAddRequest appAddRequest, User loginAppUser) {
        // 参数校验
        String initPrompt = appAddRequest.getInitPrompt();
        ThrowUtils.throwIf(StrUtil.isBlank(initPrompt), ErrorCode.PARAMS_ERROR,"初始化提示不能为空");
        // 构造入库对象
        App app = new App();
        BeanUtil.copyProperties(appAddRequest, app);
        app.setUserId(loginAppUser.getId());
        // 应用名称暂时为initPrompt 前12位
        app.setAppName(initPrompt.substring(0,Math.min(initPrompt.length(),12)));
        // 使用 AI 智能选择代码生成类型
        CodeGenTypeEnum selectCodeGenType = aiCodeGenTypeRoutingService.routeCodeGenType(initPrompt);
        // 插入数据库
        boolean saveResult = this.save(app);
        ThrowUtils.throwIf(!saveResult, ErrorCode.SYSTEM_ERROR,"创建应用失败");
        log.info("创建应用成功，应用ID：{},类型：{}", app.getId(), selectCodeGenType.getValue());
        return app.getId();

    }

    private  void generateAppScreenshotAsync(Long appId, String appUrl) {
        // 使用虚拟线程异步执行
        Thread.startVirtualThread(() -> {
            //调用截图服务生成截图并上传
            String screenshotUrl = screenshotService.generateAndUploadScreenshot(appUrl);
            // 更新应用封面字段
            App updateApp = new App();
            updateApp.setId(appId);
            updateApp.setCover(screenshotUrl);
            boolean updateResult = this.updateById(updateApp);
            ThrowUtils.throwIf(!updateResult, ErrorCode.SYSTEM_ERROR,"更新应用封面失败");
        });

    }
    @Override
    public boolean removeById(Serializable id) {
        if (id == null){
            return false;
        }
        // 转换为Long类型
        Long appId = Long.valueOf(id.toString());
        if (appId <= 0){
            return false;
        }
        // 先删除关联的对话历史
        try{
            chatHistoryService.deleteByAppId(appId);
        } catch (Exception e){
            log.error("删除应用关联的对话历史失败", e.getMessage());
        }
        // 删除应用
        return super.removeById(id);
    }
}
