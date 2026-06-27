package com.campuseats.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.campuseats.user.entity.User;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户数据访问层 —— 继承 BaseMapper 自动获得 CRUD 能力
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {
}
