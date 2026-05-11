USE seat_selection;

-- 更新自习室座位数为实际数量
UPDATE room SET total_seats = 10 WHERE id = 1;  -- A栋一楼自习室：实际10个座位
UPDATE room SET total_seats = 0  WHERE id = 2;  -- A栋二楼自习室：尚未添加座位
UPDATE room SET total_seats = 0  WHERE id = 3;  -- B栋一楼自习室：尚未添加座位

-- 验证结果
SELECT id, room_name, total_seats FROM room;
