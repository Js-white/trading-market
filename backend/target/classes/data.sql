-- 测试用户数据（密码均为123456）
INSERT IGNORE INTO users (id, username, password, email, phone, avatar, role_id, created_at) VALUES 
(1, 'admin', '$2a$10$N9qo8uLOickgx2ZMRZoMye.IjzqAKL9xL5jvMFVdNJHvGCgTq/VEq', 'admin@example.com', '13800138001', 'https://images.unsplash.com/photo-1472099645785-5658abf4ff4e?w=200&h=200&fit=crop', 1, NOW()),
(2, 'zhangsan', '$2a$10$N9qo8uLOickgx2ZMRZoMye.IjzqAKL9xL5jvMFVdNJHvGCgTq/VEq', 'zhangsan@example.com', '13800138002', 'https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=200&h=200&fit=crop', 2, NOW()),
(3, 'lisi', '$2a$10$N9qo8uLOickgx2ZMRZoMye.IjzqAKL9xL5jvMFVdNJHvGCgTq/VEq', 'lisi@example.com', '13800138003', 'https://images.unsplash.com/photo-1438761681033-6461ffad8d80?w=200&h=200&fit=crop', 2, NOW()),
(4, 'wangwu', '$2a$10$N9qo8uLOickgx2ZMRZoMye.IjzqAKL9xL5jvMFVdNJHvGCgTq/VEq', 'wangwu@example.com', '13800138004', 'https://images.unsplash.com/photo-1500648767791-00dcc994a43e?w=200&h=200&fit=crop', 2, NOW()),
(5, 'zhaoliu', '$2a$10$N9qo8uLOickgx2ZMRZoMye.IjzqAKL9xL5jvMFVdNJHvGCgTq/VEq', 'zhaoliu@example.com', '13800138005', 'https://images.unsplash.com/photo-1494790108377-be9c29b29330?w=200&h=200&fit=crop', 2, NOW());

-- 测试商品数据
INSERT IGNORE INTO products (id, title, description, price, original_price, stock, status, images, category_id, user_id, contact_info, views, version, created_at) VALUES 
-- 电子产品类
(1, 'iPhone 13 Pro 256G 蓝色', '个人自用iPhone 13 Pro，256GB蓝色，成色95新，电池健康度89%，无磕碰划痕，配件齐全。', 4500.00, 8999.00, 1, 1, 'https://picsum.photos/id/1/400/300', 1, 2, '微信：zhangsan_2024', 328, 1, NOW()),
(2, 'MacBook Pro 14寸 M2 Pro', '公司配发的MacBook Pro，14寸M2 Pro芯片，16GB内存+512GB硬盘，使用1年，屏幕完美。', 12000.00, 16999.00, 1, 1, 'https://picsum.photos/id/20/400/300', 1, 3, '电话：13800138003', 256, 1, NOW()),
(8, '索尼WH-1000XM4耳机', '索尼降噪耳机WH-1000XM4，黑色，音质出色，降噪效果好，使用一年，电池耐用。', 1200.00, 2499.00, 1, 1, 'https://picsum.photos/id/96/400/300', 1, 5, '电话：13800138005', 567, 1, NOW()),
(12, '华为MatePad 11', '华为平板MatePad 11，128GB，WiFi版，带原装笔，学习办公神器。', 1800.00, 2999.00, 1, 1, 'https://picsum.photos/id/48/400/300', 1, 5, '电话：13800138005', 345, 1, NOW()),

-- 家居用品类
(3, '小米台灯Pro', '小米护眼台灯Pro，无蓝光危害，亮度可调节，适合学习办公，使用半年，功能完好。', 89.00, 199.00, 1, 1, 'https://picsum.photos/id/24/400/300', 2, 4, 'QQ：123456789', 145, 1, NOW()),
(4, '宜家书架', '宜家BILLY书架，白色，高度2米，带两个抽屉，搬家转让，需自提。', 200.00, 499.00, 1, 1, 'https://picsum.photos/id/42/400/300', 2, 5, '微信：zhaoliu_wx', 89, 1, NOW()),
(9, '复古台灯', '北欧风格复古台灯，暖光，适合卧室床头使用，颜值高。', 65.00, 159.00, 3, 1, 'https://picsum.photos/id/30/400/300', 2, 2, '微信：zhangsan_deco', 78, 1, NOW()),

-- 服装配饰类
(5, 'Nike Air Jordan 1 高帮', 'AJ1芝加哥配色，42码，正品保证，穿过几次，鞋底干净，配件全。', 1800.00, 2599.00, 1, 1, 'https://picsum.photos/id/21/400/300', 3, 2, '电话：13800138002', 412, 1, NOW()),

-- 图书教材类
(6, '《Java编程思想》第四版', '经典Java学习书籍，第四版，几乎全新，无划线笔记，适合入门学习。', 35.00, 109.00, 1, 1, 'https://picsum.photos/id/24/400/300', 4, 3, 'QQ：987654321', 67, 1, NOW()),
(10, '《三体》全集', '刘慈欣科幻巨作，三本全套，正版书籍，无破损。', 45.00, 93.00, 2, 1, 'https://picsum.photos/id/25/400/300', 4, 3, 'QQ：111222333', 156, 1, NOW()),

-- 运动户外类
(7, '尤尼克斯羽毛球拍套装', '尤尼克斯羽毛球拍，送3个球和球包，拍线已穿好，适合初学者。', 120.00, 299.00, 2, 1, 'https://picsum.photos/id/36/400/300', 5, 4, '微信：wangwu_sport', 234, 1, NOW()),
(11, '迪卡侬登山背包', '40L大容量登山背包，防水材质，带防雨罩，适合短途旅行。', 150.00, 299.00, 1, 1, 'https://picsum.photos/id/43/400/300', 5, 4, '微信：wangwu_outdoor', 89, 1, NOW()),

-- 其他商品
(13, '二手任天堂Switch Lite', '黄色Switch Lite，成色9新，无拆无修，正常使用，带128G内存卡。', 850.00, 1299.00, 1, 1, 'https://picsum.photos/id/96/400/300', 1, 2, '微信：zhangsan_game', 456, 1, NOW()),
(14, '宜家小方桌', '拉克边桌，白色，尺寸55x55cm，使用半年，轻微使用痕迹，搬家转让。', 35.00, 99.00, 2, 1, 'https://picsum.photos/id/48/400/300', 2, 3, '电话：13800138003', 123, 1, NOW()),
(15, '《活着》余华作品', '余华代表作《活着》，精装版，全新未拆封，正版图书。', 28.00, 49.00, 3, 1, 'https://picsum.photos/id/24/400/300', 4, 4, 'QQ：123456789', 98, 1, NOW()),
(16, '小米手环7', '小米手环7，黑色，使用半年，功能正常，续航给力，表带轻微使用痕迹。', 99.00, 249.00, 1, 1, 'https://picsum.photos/id/3/400/300', 1, 3, '微信：lisi_band', 312, 1, NOW()),
(17, '瑜伽垫+弹力带套装', '迪卡侬瑜伽垫，厚度8mm，送2条弹力带，健身塑形，搬家打包转让。', 60.00, 129.00, 1, 1, 'https://picsum.photos/id/14/400/300', 5, 5, '电话：13800138005', 234, 1, NOW()),
(18, '机械键盘', '青轴机械键盘，104键，RGB背光，使用一年，按键清脆，打字手感好。', 180.00, 399.00, 1, 1, 'https://picsum.photos/id/4/400/300', 1, 4, 'QQ：987654321', 445, 1, NOW()),
(19, '落地扇', '美的落地扇，三档风速，静音模式，使用两年，搬家转让，功能完好。', 120.00, 299.00, 1, 1, 'https://picsum.photos/id/10/400/300', 2, 2, '微信：zhangsan_fan', 156, 1, NOW()),
(20, '《红楼梦》脂砚斋评本', '脂砚斋重评石头记，全本四册，竖排繁体，收藏佳品。', 128.00, 298.00, 1, 1, 'https://picsum.photos/id/25/400/300', 4, 3, '电话：13800138003', 87, 1, NOW()),
(21, 'Adidas跑步鞋', 'Adidas Ultraboost，42码，正品，穿过几次，鞋底磨损很小，透气舒适。', 450.00, 1299.00, 1, 1, 'https://picsum.photos/id/21/400/300', 3, 4, '微信：wangwu_shoes', 234, 1, NOW()),
(22, '电热水壶', '美的电热水壶，1.7L容量，自动断电，快速烧水，使用一年，搬家转让。', 45.00, 99.00, 1, 1, 'https://picsum.photos/id/28/400/300', 2, 5, '电话：13800138005', 189, 1, NOW()),
(23, '《代码大全》第2版', '经典软件开发书籍，第2版，内容全面，适合进阶学习，几乎全新。', 88.00, 168.00, 1, 1, 'https://picsum.photos/id/48/400/300', 4, 2, 'QQ：123456789', 267, 1, NOW()),
(24, '空气炸锅', '九阳空气炸锅，3.5L容量，无油烹饪，烤鸡翅薯条都很好用，使用半年。', 180.00, 399.00, 1, 1, 'https://picsum.photos/id/29/400/300', 2, 3, '微信：lisi_cook', 345, 1, NOW()),
(25, '羽毛球', '尤尼克斯AS-05羽毛球，一桶12只，全新未拆封，耐打性好。', 60.00, 120.00, 2, 1, 'https://picsum.photos/id/36/400/300', 5, 4, '电话：13800138004', 98, 1, NOW());

-- 测试评论数据
INSERT IGNORE INTO comments (id, product_id, user_id, content, created_at) VALUES 
(1, 1, 3, '手机成色很好，卖家很靠谱，交易顺利！', NOW()),
(2, 1, 4, '价格合理，手机使用正常，推荐购买。', NOW()),
(3, 2, 5, '电脑很新，性能强劲，办公效率提升很多。', NOW()),
(4, 3, 2, '台灯质量不错，灯光柔和不刺眼。', NOW()),
(5, 5, 4, '鞋子是正品，穿着很舒服，卖家包装很用心。', NOW()),
(6, 8, 2, '降噪效果确实厉害，地铁上完全听不到噪音。', NOW()),
(7, 10, 3, '经典科幻小说，值得一读！', NOW()),
(8, 6, 5, '这本书对Java学习帮助很大，内容很全面。', NOW()),
(9, 7, 2, '羽毛球拍手感很好，适合初学者。', NOW()),
(10, 12, 4, '平板学习很方便，手写笔很灵敏。', NOW()),
(11, 13, 3, 'Switch成色很新，玩起来没问题。', NOW()),
(12, 15, 5, '《活着》真的很感人，值得反复读。', NOW()),
(13, 18, 2, '机械键盘打字手感超好，青轴很带感。', NOW()),
(14, 21, 5, 'Adidas跑鞋确实舒服，价格也实惠。', NOW());

-- 测试购物车数据
INSERT IGNORE INTO cart_items (id, user_id, product_id, quantity, created_at) VALUES 
(1, 2, 3, 1, NOW()),
(2, 2, 7, 1, NOW()),
(3, 3, 6, 2, NOW()),
(4, 4, 11, 1, NOW()),
(5, 5, 12, 1, NOW()),
(6, 2, 18, 1, NOW()),
(7, 3, 15, 1, NOW()),
(8, 4, 21, 1, NOW());

-- 测试订单数据（1=待支付, 2=已支付, 3=发货中, 4=已完成）
INSERT IGNORE INTO orders (id, order_no, user_id, total_amount, status, created_at, pay_time, ship_time, complete_time) VALUES 
(1, 'TM202401010001', 2, 4500.00, 4, NOW() - INTERVAL 5 DAY, NOW() - INTERVAL 5 DAY, NOW() - INTERVAL 4 DAY, NOW() - INTERVAL 3 DAY),
(2, 'TM202401020002', 3, 12000.00, 3, NOW() - INTERVAL 3 DAY, NOW() - INTERVAL 3 DAY, NOW() - INTERVAL 2 DAY, NULL),
(3, 'TM202401030003', 4, 120.00, 2, NOW() - INTERVAL 1 DAY, NOW() - INTERVAL 1 DAY, NULL, NULL),
(4, 'TM202401040004', 5, 1200.00, 1, NOW(), NULL, NULL, NULL),
(5, 'TM202401050005', 2, 180.00, 4, NOW() - INTERVAL 7 DAY, NOW() - INTERVAL 7 DAY, NOW() - INTERVAL 6 DAY, NOW() - INTERVAL 5 DAY),
(6, 'TM202401060006', 3, 450.00, 4, NOW() - INTERVAL 10 DAY, NOW() - INTERVAL 10 DAY, NOW() - INTERVAL 9 DAY, NOW() - INTERVAL 8 DAY),
(7, 'TM202401070007', 4, 850.00, 3, NOW() - INTERVAL 4 DAY, NOW() - INTERVAL 4 DAY, NOW() - INTERVAL 3 DAY, NULL);

-- 测试订单项数据
INSERT IGNORE INTO order_items (id, order_id, product_id, product_name, price, quantity) VALUES 
(1, 1, 1, 'iPhone 13 Pro 256G 蓝色', 4500.00, 1),
(2, 2, 2, 'MacBook Pro 14寸 M2 Pro', 12000.00, 1),
(3, 3, 7, '尤尼克斯羽毛球拍套装', 120.00, 1),
(4, 4, 8, '索尼WH-1000XM4耳机', 1200.00, 1),
(5, 5, 18, '机械键盘', 180.00, 1),
(6, 6, 21, 'Adidas跑步鞋', 450.00, 1),
(7, 7, 13, '二手任天堂Switch Lite', 850.00, 1);

-- 测试支付数据（1=待支付, 2=已支付）
INSERT IGNORE INTO payments (id, order_id, pay_no, amount, status, pay_method, created_at) VALUES 
(1, 1, 'PAY202401010001', 4500.00, 2, 'WECHAT', NOW() - INTERVAL 5 DAY),
(2, 2, 'PAY202401020002', 12000.00, 2, 'ALIPAY', NOW() - INTERVAL 3 DAY),
(3, 3, 'PAY202401030003', 120.00, 2, 'WECHAT', NOW() - INTERVAL 1 DAY),
(4, 4, 'PAY202401040004', 1200.00, 1, 'ALIPAY', NOW()),
(5, 5, 'PAY202401050005', 180.00, 2, 'WECHAT', NOW() - INTERVAL 7 DAY),
(6, 6, 'PAY202401060006', 450.00, 2, 'ALIPAY', NOW() - INTERVAL 10 DAY),
(7, 7, 'PAY202401070007', 850.00, 2, 'WECHAT', NOW() - INTERVAL 4 DAY);

-- 测试收藏数据
INSERT IGNORE INTO favorites (id, user_id, product_id, created_at) VALUES 
(1, 2, 5, NOW()),
(2, 2, 8, NOW()),
(3, 3, 1, NOW()),
(4, 3, 12, NOW()),
(5, 4, 2, NOW()),
(6, 4, 10, NOW()),
(7, 5, 3, NOW()),
(8, 5, 7, NOW()),
(9, 2, 13, NOW()),
(10, 3, 15, NOW()),
(11, 4, 18, NOW()),
(12, 5, 21, NOW());
