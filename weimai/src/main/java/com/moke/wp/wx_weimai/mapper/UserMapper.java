package com.moke.wp.wx_weimai.mapper;

import com.baomidou.mybatisplus.mapper.BaseMapper;
import com.moke.wp.wx_weimai.entity.User;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UserMapper extends BaseMapper<User> {

    @Select("select * from department where id=#{id}")
    public String getDeptById(Integer id);

    @Select("select * from t_user where open_id=#{open_id}")
    User selectByOpenId(String open_id);

    @Select("select * from t_user where name=#{name}")
    User selectByName(String open_id);

    @Select("select * from t_user where id=#{id}")
    User selectUserById(Integer id);

    @Update("update t_user set last_login=#{lastLogin} where id=#{id}")
    void updateTimeById(User user);

    @Update("update t_user set is_banned=#{isBanned} where id=#{id}")
    void updateBanById(User user);

    @Update("update t_user set is_audit=#{isAudit} where id=#{id}")
    void updateAuditById(User user);

    @Update("update t_user set password=#{password} where name=#{name}")
    void updatePwdByName(User user);

    @Update("update t_user set gender=#{gender},phone=#{phone} where name=#{name}")
    void updateUserByName(User user);

    @Insert("insert into t_user (password,name,gender,phone,last_login)value(#{password},#{name},#{gender},#{phone},#{lastLogin})")
    void insertUser(User insert_user);

    @Select("select * from t_user where name like '%${keyword}%' or gender like '%${keyword}%' or phone like '%${keyword}%'")
    List<User> getUsers(String keyword);
}
