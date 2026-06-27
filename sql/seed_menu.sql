USE campus_merchant;

UPDATE menu_item SET name = '宫保鸡丁饭', description = '经典川味宫保鸡丁配米饭' WHERE id = 1;
UPDATE menu_item SET name = '红烧肉饭', description = '软糯红烧肉配时蔬' WHERE id = 2;
UPDATE menu_item SET name = '鱼香肉丝饭', description = '酸甜可口的鱼香肉丝' WHERE id = 3;
UPDATE menu_item SET name = '糖醋里脊饭', description = '外酥里嫩的糖醋里脊' WHERE id = 4;
UPDATE menu_item SET name = '牛肉面', description = '浓郁骨汤配嫩牛肉' WHERE id = 5;
UPDATE menu_item SET name = '酸辣粉', description = '重庆风味酸辣粉' WHERE id = 6;

UPDATE category SET name = '热销推荐' WHERE id = 1;
UPDATE category SET name = '米饭套餐' WHERE id = 2;
UPDATE category SET name = '面食粉类' WHERE id = 3;

UPDATE merchant SET shop_name = '校园美食坊' WHERE id = 1;

USE campus_rider;
UPDATE rider SET real_name = '李四' WHERE id = 1;
UPDATE rider SET real_name = '王五' WHERE id = 2;

SELECT 'Chinese names updated!' AS result;
