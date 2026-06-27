package com.campuseats.rider.service;

import com.campuseats.rider.entity.Rider;

import java.util.List;

/**
 * 骑手业务逻辑接口
 */
public interface RiderService {

    /**
     * 注册骑手
     * @param rider 骑手信息
     * @return 保存后的骑手记录 (含自增ID)
     */
    Rider register(Rider rider);

    /**
     * 更新骑手状态 (上线/下线/忙碌)
     * @param riderId 骑手ID
     * @param status  新状态: OFFLINE / ONLINE / BUSY
     */
    void updateStatus(Long riderId, String status);

    /**
     * 获取所有可接单的在线骑手
     * 按评分从高到低排序, 订单服务可优先分配高评分骑手
     * @return 在线骑手列表
     */
    List<Rider> getAvailableRiders();

    /**
     * 根据ID查询骑手信息
     * @param id 骑手ID
     * @return 骑手实体
     */
    Rider getRiderById(Long id);
}
