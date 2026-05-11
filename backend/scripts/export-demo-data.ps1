# 从 MySQL 导出演示数据到 H2 SQL 格式
$output = @"

-- ========== 用户数据 ==========
INSERT INTO user (id, username, password, real_name, phone, email, role, status, violation_count, ban_until, create_time, update_time) VALUES
(1, 'admin', '\$2a\$10\$.kz3nqEQ//zDvTaJgtk8rOQClPVBNzNeKwSsavqfdTxIh9l7Dgy9i', '系统管理员', NULL, NULL, 1, 1, 0, NULL, '2026-05-11 13:50:50', '2026-05-11 13:50:50'),
(2, '2024001', '\$2a\$10\$a9WapmaIPVDo7SSrWw.dTu7XVBs8eJbo4ve2cPzd1RjLUnrEjce/i', '张三', '13800138001', 'zhangsan@test.com', 0, 1, 0, NULL, '2026-05-11 13:50:50', '2026-05-11 13:50:50'),
(3, '2024002', '\$2a\$10\$a9WapmaIPVDo7SSrWw.dTu7XVBs8eJbo4ve2cPzd1RjLUnrEjce/i', '李四', '13800138002', 'lisi@test.com', 0, 1, 0, NULL, '2026-05-11 13:50:50', '2026-05-11 13:50:50');

-- ========== 自习室数据 ==========
INSERT INTO room (id, room_name, building, floor, total_seats, open_time, close_time, status, create_time, update_time) VALUES
(1, 'A栋一楼自习室', 'A栋', 1, 50, '08:00:00', '22:00:00', 1, '2026-05-11 13:50:50', '2026-05-11 13:50:50'),
(2, 'A栋二楼自习室', 'A栋', 2, 60, '08:00:00', '22:00:00', 1, '2026-05-11 13:50:50', '2026-05-11 13:50:50'),
(3, 'B栋一楼自习室', 'B栋', 1, 40, '08:00:00', '22:00:00', 1, '2026-05-11 13:50:50', '2026-05-11 13:50:50');

-- ========== 公告数据 ==========
INSERT INTO notice (id, title, content, publisher_id, publish_time, status) VALUES
(1, '自习室使用须知', '请同学们自觉维护自习室环境，保持安静，禁止占座。预约后请按时签到，超时未签到将记为违约。', 1, '2026-05-11 13:50:50', 1),
(2, '关于期末期间延长开放时间的通知', '期末考试期间(6月15日-6月30日)，所有自习室开放时间延长至24:00，请同学们合理安排学习时间。', 1, '2026-05-11 13:50:50', 1);
"@

$output | Out-File -FilePath d:\market-handsome\SeatSelection\backend\src\main\resources\data-h2.sql -Encoding UTF8

# 导出座位数据
Write-Host "正在导出座位数据..." -ForegroundColor Green

$seats = mysql -u root -p050618 -B -N -e "SELECT id, room_id, seat_number, zone, row_num, col_num, has_socket, is_window, IFNULL(qr_code,''), status, create_time, update_time FROM seat_selection.seat ORDER BY id" 2>$null

if ($LASTEXITCODE -eq 0 -and $seats) {
    Add-Content -Path d:\market-handsome\SeatSelection\backend\src\main\resources\data-h2.sql -Value "`n-- ========== 座位数据 =========="
    Add-Content -Path d:\market-handsome\SeatSelection\backend\src\main\resources\data-h2.sql -Value "INSERT INTO seat (id, room_id, seat_number, zone, row_num, col_num, has_socket, is_window, qr_code, status, create_time, update_time) VALUES"
    
    $batchSize = 20
    $lines = $seats -split "`n"
    $total = $lines.Count
    for ($i = 0; $i -lt $lines.Count; $i += $batchSize) {
        $batchLines = @()
        for ($j = $i; $j -lt [Math]::Min($i + $batchSize, $lines.Count); $j++) {
            if ([string]::IsNullOrWhiteSpace($lines[$j])) { continue }
            $fields = $lines[$j] -split "`t"
            if ($fields.Count -ge 12) {
                # Handle null qr_codes
                $qrCode = $fields[8]
                if ([string]::IsNullOrWhiteSpace($qrCode) -or $qrCode -eq 'NULL') {
                    $qrCode = "NULL"
                } else {
                    $qrCode = "'$qrCode'"
                }
                $separator = if ($j -lt $lines.Count - 1) { "," } else { ";" }
                $batchLines += "($($fields[0]), $($fields[1]), '$($fields[2])', '$($fields[3])', $($fields[4]), $($fields[5]), $($fields[6]), $($fields[7]), $qrCode, $($fields[9]), '$($fields[10])', '$($fields[11])')$separator"
            }
        }
        if ($batchLines.Count -gt 0) {
            Add-Content -Path d:\market-handsome\SeatSelection\backend\src\main\resources\data-h2.sql -Value ($batchLines -join "`n")
        }
    }
    Write-Host "座位数据导出完成！共 $total 条" -ForegroundColor Green
} else {
    Write-Host "MySQL 未运行，座位数据将留空，请手动补充" -ForegroundColor Yellow
    Add-Content -Path d:\market-handsome\SeatSelection\backend\src\main\resources\data-h2.sql -Value "`n-- 座位数据需要从 MySQL 导出，或使用管理后台批量生成"
}
