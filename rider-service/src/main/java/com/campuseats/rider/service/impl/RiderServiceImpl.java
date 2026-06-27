package com.campuseats.rider.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campuseats.common.exception.BusinessException;
import com.campuseats.rider.entity.Rider;
import com.campuseats.rider.mapper.RiderMapper;
import com.campuseats.rider.service.RiderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 骑手业务逻辑实现类
 */
@Service
public class RiderServiceImpl implements RiderService {

    @Autowired
    private RiderMapper riderMapper;

    /**
     * 注册骑手
     * 将骑手信息保存到数据库, MyBatis-Plus会自动回填自增ID
     */
    @Override
    public Rider register(Rider rider) {
        // insert方法执行后, MyBatis-Plus会自动将生成的ID回填到rider对象中
        riderMapper.insert(rider);
        return rider;
    }

    /**
     * 更新骑手状态
     * 先查后改, 若骑手不存在则抛出业务异常
     */
    @Override
    public void updateStatus(Long riderId, String status) {
        // 先查询骑手是否存在
        Rider rider = riderMapper.selectById(riderId);
        if (rider == null) {
            throw new BusinessException("骑手不存在, ID: " + riderId);
        }
        // 设置新状态并更新
        rider.setStatus(status);
        riderMapper.updateById(rider);
    }

    /**
     * 获取所有可接单的在线骑手
     * 条件: status = 'ONLINE', 按评分降序排列
     * LambdaQueryWrapper 使用Lambda表达式绑定字段, 避免硬编码字段名字符串,
     * 数据库字段名变更时编译器会直接报错, 提高代码健壮性
     */
    @Override
    public List<Rider> getAvailableRiders() {
        LambdaQueryWrapper<Rider> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Rider::getStatus, "ONLINE")           // 筛选在线骑手
               .orderByDesc(Rider::getRating);           // 按评分降序, 优先分配高分骑手
        return riderMapper.selectList(wrapper);
    }

    /**
     * 根据ID查询骑手信息
     */
    @Override
    public Rider getRiderById(Long id) {
        return riderMapper.selectById(id);
    }
}
