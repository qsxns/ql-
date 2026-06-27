package com.campuseats.merchant.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.campuseats.merchant.entity.MenuItem;
import org.apache.ibatis.annotations.Mapper;

/**
 * 菜单项 Mapper 接口
 */
@Mapper
public interface MenuItemMapper extends BaseMapper<MenuItem> {
}
