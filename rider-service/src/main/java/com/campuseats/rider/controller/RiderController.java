package com.campuseats.rider.controller;

import com.campuseats.common.Result;
import com.campuseats.rider.entity.Rider;
import com.campuseats.rider.service.RiderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 骑手控制器
 * 对外暴露REST接口, 供网关和其他微服务通过Feign调用
 */
@RestController
@RequestMapping("/api/rider")
public class RiderController {

    @Autowired
    private RiderService riderService;

    /**
     * 注册骑手
     * POST /api/rider/register
     * 请求体: Rider JSON (realName, phone, userId等)
     */
    @PostMapping("/register")
    public Result<Rider> register(@RequestBody Rider rider) {
        Rider saved = riderService.register(rider);
        return Result.ok("注册成功", saved);
    }

    /**
     * 更新骑手状态 (上线/下线/忙碌)
     * PUT /api/rider/status
     * 请求体: { "riderId": 1, "status": "ONLINE" }
     */
    @PutMapping("/status")
    public Result<Void> updateStatus(@RequestBody Map<String, Object> body) {
        Long riderId = Long.valueOf(body.get("riderId").toString());
        String status = (String) body.get("status");
        riderService.updateStatus(riderId, status);
        return Result.ok("状态更新成功", null);
    }

    /**
     * 获取所有可接单的在线骑手
     * GET /api/rider/available
     * 按评分从高到低排序, 供订单系统自动派单使用
     */
    @GetMapping("/available")
    public Result<List<Rider>> getAvailableRiders() {
        List<Rider> riders = riderService.getAvailableRiders();
        return Result.ok(riders);
    }

    /**
     * 根据ID查询骑手详情
     * GET /api/rider/{id}
     */
    @GetMapping("/{id}")
    public Result<Rider> getRiderById(@PathVariable Long id) {
        Rider rider = riderService.getRiderById(id);
        return Result.ok(rider);
    }
}
