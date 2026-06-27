package com.campuseats.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.campuseats.user.entity.UserAddress;
import org.apache.ibatis.annotations.Mapper;

/**
 * 收货地址数据访问层 —— 继承 BaseMapper 自动获得 CRUD 能力
 */
@Mapper
public interface UserAddressMapper extends BaseMapper<UserAddress> {
}
