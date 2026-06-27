-- =====================================================
-- CampusEats 数据库初始化脚本
-- 原则: 每个微服务独立建库, 避免服务间直接访问对方数据库
-- =====================================================

-- 1. 用户服务库
CREATE DATABASE IF NOT EXISTS campus_user DEFAULT CHARSET utf8mb4;
USE campus_user;

CREATE TABLE IF NOT EXISTS `user` (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '用户ID',
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '学号/工号, 用于登录',
    password VARCHAR(255) NOT NULL COMMENT '密码, BCrypt加密存储',
    nickname VARCHAR(50) COMMENT '昵称',
    phone VARCHAR(20) COMMENT '手机号',
    role ENUM('STUDENT','MERCHANT','RIDER','ADMIN') NOT NULL COMMENT '用户角色',
    avatar VARCHAR(200) COMMENT '头像URL',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB COMMENT='用户表';

CREATE TABLE IF NOT EXISTS user_address (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL COMMENT '所属用户',
    address_detail VARCHAR(200) NOT NULL COMMENT '详细地址(如: 3号宿舍楼501)',
    contact_name VARCHAR(50) NOT NULL COMMENT '联系人',
    contact_phone VARCHAR(20) NOT NULL COMMENT '联系电话',
    is_default TINYINT DEFAULT 0 COMMENT '是否默认地址: 0否 1是',
    FOREIGN KEY (user_id) REFERENCES `user`(id)
) ENGINE=InnoDB COMMENT='收货地址表';

-- 2. 商家服务库
CREATE DATABASE IF NOT EXISTS campus_merchant DEFAULT CHARSET utf8mb4;
USE campus_merchant;

CREATE TABLE IF NOT EXISTS merchant (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '商家ID',
    user_id BIGINT NOT NULL COMMENT '关联user表的用户ID(角色为MERCHANT)',
    shop_name VARCHAR(100) NOT NULL COMMENT '店铺名称',
    shop_logo VARCHAR(200) COMMENT '店铺logo',
    status ENUM('OPEN','CLOSED') DEFAULT 'OPEN' COMMENT '营业状态',
    rating DECIMAL(2,1) DEFAULT 5.0 COMMENT '评分',
    open_time TIME DEFAULT '08:00:00' COMMENT '营业开始时间',
    close_time TIME DEFAULT '22:00:00' COMMENT '营业结束时间',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB COMMENT='商家表';

CREATE TABLE IF NOT EXISTS category (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    merchant_id BIGINT NOT NULL COMMENT '所属商家',
    name VARCHAR(50) NOT NULL COMMENT '分类名(如: 米饭、面条、饮品)',
    sort INT DEFAULT 0 COMMENT '排序字段',
    FOREIGN KEY (merchant_id) REFERENCES merchant(id)
) ENGINE=InnoDB COMMENT='菜品分类表';

CREATE TABLE IF NOT EXISTS menu_item (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '菜品ID',
    merchant_id BIGINT NOT NULL,
    category_id BIGINT NOT NULL,
    name VARCHAR(100) NOT NULL COMMENT '菜品名称',
    image VARCHAR(200) COMMENT '菜品图片',
    price DECIMAL(10,2) NOT NULL COMMENT '单价',
    description VARCHAR(500) COMMENT '菜品描述',
    is_available TINYINT DEFAULT 1 COMMENT '是否上架: 0下架 1上架',
    FOREIGN KEY (merchant_id) REFERENCES merchant(id),
    FOREIGN KEY (category_id) REFERENCES category(id)
) ENGINE=InnoDB COMMENT='菜品表';

CREATE TABLE IF NOT EXISTS inventory (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    menu_item_id BIGINT NOT NULL UNIQUE COMMENT '一对一关联菜品',
    stock INT DEFAULT 0 COMMENT '当前库存数量',
    sold_count INT DEFAULT 0 COMMENT '累计已售',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (menu_item_id) REFERENCES menu_item(id)
) ENGINE=InnoDB COMMENT='库存表(与菜品1:1, 便于行锁扣减)';

-- 3. 订单服务库
CREATE DATABASE IF NOT EXISTS campus_order DEFAULT CHARSET utf8mb4;
USE campus_order;

CREATE TABLE IF NOT EXISTS orders (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_no VARCHAR(32) NOT NULL UNIQUE COMMENT '订单号(雪花ID)',
    user_id BIGINT NOT NULL COMMENT '下单用户ID',
    merchant_id BIGINT NOT NULL COMMENT '商家ID',
    rider_id BIGINT COMMENT '骑手ID(配送员接单后赋值)',
    address_detail VARCHAR(200) COMMENT '收货地址快照',
    total_amount DECIMAL(10,2) NOT NULL COMMENT '订单总金额',
    status ENUM('PENDING_PAYMENT','PAID','MERCHANT_ACCEPTED','PREPARING',
                'RIDER_ACCEPTED','DELIVERING','DELIVERED','CANCELLED')
          DEFAULT 'PENDING_PAYMENT' COMMENT '订单状态',
    remark VARCHAR(200) COMMENT '备注',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_user_id (user_id),
    INDEX idx_merchant_id (merchant_id),
    INDEX idx_rider_id (rider_id),
    INDEX idx_status (status)
) ENGINE=InnoDB COMMENT='订单主表';

CREATE TABLE IF NOT EXISTS order_item (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id BIGINT NOT NULL,
    menu_item_id BIGINT NOT NULL COMMENT '菜品ID',
    menu_item_name VARCHAR(100) NOT NULL COMMENT '菜品名快照(下单时的名称, 菜品改名为不影响历史订单)',
    price DECIMAL(10,2) NOT NULL COMMENT '下单时的单价快照',
    quantity INT NOT NULL COMMENT '购买数量',
    FOREIGN KEY (order_id) REFERENCES orders(id)
) ENGINE=InnoDB COMMENT='订单明细表';

-- 4. 骑手服务库
CREATE DATABASE IF NOT EXISTS campus_rider DEFAULT CHARSET utf8mb4;
USE campus_rider;

CREATE TABLE IF NOT EXISTS rider (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '骑手ID',
    user_id BIGINT NOT NULL COMMENT '关联user表(角色为RIDER)',
    real_name VARCHAR(50) NOT NULL COMMENT '真实姓名',
    phone VARCHAR(20) NOT NULL COMMENT '联系电话',
    status ENUM('OFFLINE','ONLINE','BUSY') DEFAULT 'OFFLINE' COMMENT '骑手状态',
    rating DECIMAL(2,1) DEFAULT 5.0 COMMENT '评分',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB COMMENT='骑手表';

-- 5. 消息服务库
CREATE DATABASE IF NOT EXISTS campus_message DEFAULT CHARSET utf8mb4;
USE campus_message;

CREATE TABLE IF NOT EXISTS notification (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL COMMENT '接收通知的用户ID',
    title VARCHAR(100) NOT NULL COMMENT '通知标题',
    content VARCHAR(500) NOT NULL COMMENT '通知内容',
    type ENUM('ORDER','SYSTEM') DEFAULT 'ORDER' COMMENT '通知类型',
    is_read TINYINT DEFAULT 0 COMMENT '是否已读',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_user_id (user_id)
) ENGINE=InnoDB COMMENT='通知表';
