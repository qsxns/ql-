package com.campuseats.rider.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.campuseats.rider.entity.Rider;
import org.apache.ibatis.annotations.Mapper;

/**
 * 骑手数据访问层
 * 继承MyBatis-Plus的BaseMapper, 自动获得CRUD方法
 * 无需写XML, 即可使用 selectById、insert、updateById、selectList 等方法
 */
@Mapper
public interface RiderMapper extends BaseMapper<Rider> {
}
