package com.campuseats.order.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.campuseats.order.entity.OrderItem;
import org.apache.ibatis.annotations.Mapper;

/**
 * 订单明细表 Mapper
 */
@Mapper
public interface OrderItemMapper extends BaseMapper<OrderItem> {
}
