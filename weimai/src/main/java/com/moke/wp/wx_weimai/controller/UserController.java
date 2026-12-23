package com.moke.wp.wx_weimai.controller;

import com.alibaba.fastjson.JSONObject;
import com.moke.wp.wx_weimai.config.util.Constant;
import com.moke.wp.wx_weimai.config.util.HttpClientUtil;
import com.moke.wp.wx_weimai.config.util.Result;
import com.moke.wp.wx_weimai.config.shiro.WxToken;
import com.moke.wp.wx_weimai.entity.User;
import com.moke.wp.wx_weimai.service.UserService;
import org.apache.shiro.SecurityUtils;
import org.apache.shiro.subject.Subject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

@RestController
@RequestMapping("/user")
public class UserController {

    private final static Logger logger = LoggerFactory.getLogger(UserController.class);

    @Resource
    private UserService userService;

    @PostMapping("/wxLogin")
    public Result wxLogin(@RequestParam("code") String code,
                          @RequestParam("nickName") String nickName,
                          @RequestParam("avatarUrl") String avatarUrl,
                          @RequestParam("gender") String gender) {
        //发送请求完成登录
        Map<String, String> param = new HashMap<>();
        param.put("appid", Constant.WX_LOGIN_APPID);
        param.put("secret", Constant.WX_LOGIN_SECRET);
        param.put("js_code", code);
        param.put("grant_type", Constant.WX_LOGIN_GRANT_TYPE);
        String wxResult = HttpClientUtil.doGet(Constant.WX_LOGIN_URL, param);
        JSONObject jsonObject = JSONObject.parseObject(wxResult);
        String session_key = jsonObject.get("session_key").toString();
        String open_id = jsonObject.get("openid").toString();

        // 根据返回的user实体类，判断用户是否是新用户，不是的话，更新最新登录时间，是的话，将用户信息存到数据库
        Subject subject = SecurityUtils.getSubject();
        User user = new User();
        user.setAvatarUrl(avatarUrl);
        user.setNickName(nickName);
        if (gender.equals("1"))
            user.setGender("男");
        else
            user.setGender("女");
        user.setLastLogin(new Date());
        user.setOpenId(open_id);
        WxToken wxToken = new WxToken(user);
        subject.login(wxToken);

        // 封装返回小程序
        Map<String, String> result = new HashMap<>();
        result.put("token", subject.getSession().getId().toString());

        return new Result(result);
    }

    @PostMapping("/login")
    public Result login(@RequestParam("name") String name,
                           @RequestParam("password") String password) {

        User userDb = userService.selectByName(name);
        if (userDb == null || !Objects.equals(userDb.getPassword(), password)) {
            return new Result(Result.ERROR, "登录失败或密码错误！");
        }

        if (userDb.getIsBanned()) {
            return new Result(Result.ERROR, "用户异常已被禁用！");
        }

        if (!userDb.getIsAudit()) {
            return new Result(Result.ERROR, "用户没有审核通过！");
        }

        Subject subject = SecurityUtils.getSubject();
        User user = new User();
        user.setPhone(userDb.getPhone());
        user.setName(name);
        user.setGender(userDb.getGender());
        user.setLastLogin(new Date());
        WxToken wxToken = new WxToken(user);
        subject.login(wxToken);

        // 封装返回小程序
        Map<String, String> result = new HashMap<>();
        result.put("token", subject.getSession().getId().toString());
        result.put("avatarUrl", userDb.getAvatarUrl());

        return new Result(result);

    }

    @PostMapping("/register")
    public Result register(@RequestParam("name") String name,
                           @RequestParam("password") String password,
                           @RequestParam("phone") String phone,
                           @RequestParam("gender") String gender) {
        User userDb = userService.selectByName(name);
        if (userDb != null) {
            return new Result(Result.ERROR, "用户已存在！");
        }

        User user = new User();
        user.setPhone(phone);
        user.setName(name);
        user.setGender(gender);
        user.setPassword(password);
        userService.insertUser(user);

        return new Result(Result.SUCCESS, "注册成功！");

    }

    @PostMapping("/updatePwd")
    public Result updatePwd(@RequestParam("oldPassword") String oldPassword,
                        @RequestParam("password") String password) {
        Subject subject = SecurityUtils.getSubject();
        if (!subject.isAuthenticated()) {
            return new Result(Result.NOAUTHC, "未登录");
        }
        User userDb = userService.selectByName(((User)subject.getPrincipal()).getName());
        if (userDb == null || !Objects.equals(userDb.getPassword(), oldPassword)) {
            return new Result(Result.ERROR, "原密码错误！");
        }

        User user = new User();
        user.setPassword(password);
        user.setName(userDb.getName());
        userService.updatePwdByName(user);

        return new Result(Result.SUCCESS, "修改成功！");
    }

    @PostMapping("/updateUserInfo")
    public Result phone(@RequestParam("phone") String phone,
                            @RequestParam("gender") String gender) {
        Subject subject = SecurityUtils.getSubject();
        if (!subject.isAuthenticated()) {
            return new Result(Result.NOAUTHC, "未登录");
        }

        User user = new User();
        user.setGender(gender);
        user.setPhone(phone);
        user.setName(((User)subject.getPrincipal()).getName());
        userService.updateUserByName(user);

        return new Result(Result.SUCCESS, "修改成功！");
    }

    @GetMapping("/isAuth")
    public Result isAuth() {
        Subject subject = SecurityUtils.getSubject();
        if (!subject.isAuthenticated()) {
            return new Result(Result.NOAUTHC, "未登录");
        }
        Map<String, String> result = new HashMap<>();
        result.put("name", ((User)subject.getPrincipal()).getName());
        return new Result(result);
    }

    @GetMapping("/getUserInfo")
    public Result getUserInfo() {
        Subject subject = SecurityUtils.getSubject();
        if (!subject.isAuthenticated()) {
            return new Result(Result.NOAUTHC, "未登录");
        }
        User userDb = userService.selectByName(((User)subject.getPrincipal()).getName());
        return new Result(userDb);
    }
}
