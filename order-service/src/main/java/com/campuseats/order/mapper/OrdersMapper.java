package com.campuseats.order.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.campuseats.order.entity.Orders;
import org.apache.ibatis.annotations.Mapper;

/**
 * 订单表 Mapper
 * 继承BaseMapper即可获得MyBatis-Plus内置的CRUD方法, 无需编写XML
 */
@Mapper
public interface OrdersMapper extends BaseMapper<Orders> {
}
