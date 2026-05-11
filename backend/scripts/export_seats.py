import mysql.connector
conn = mysql.connector.connect(host='localhost', user='root', password='050618', database='seat_selection')
cursor = conn.cursor()
cursor.execute('SELECT id, room_id, seat_number, zone, row_num, col_num, has_socket, is_window, id FROM seat ORDER BY id')
rows = cursor.fetchall()
with open('d:/market-handsome/SeatSelection/backend/src/main/resources/data-h2.sql', 'a', encoding='utf-8') as f:
    f.write('\n-- ========== 座位数据 ==========\n')
    f.write('INSERT INTO seat (id, room_id, seat_number, zone, row_num, col_num, has_socket, is_window, qr_code, status, create_time, update_time) VALUES\n')
    for i, r in enumerate(rows):
        comma = ',' if i < len(rows) - 1 else ';'
        f.write(f"({r[0]}, {r[1]}, '{r[2]}', '{r[3]}', {r[4]}, {r[5]}, {r[6]}, {r[7]}, 'seat://{r[8]}', 1, '2026-05-11 13:50:50', '2026-05-11 13:50:50'){comma}\n")
cursor.close()
conn.close()
print(f'成功导出 {len(rows)} 条座位数据')
