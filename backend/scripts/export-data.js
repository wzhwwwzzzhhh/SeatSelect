const fs = require('fs');
const mysql = require('mysql2/promise');

async function main() {
    const conn = await mysql.createConnection({
        host: 'localhost', user: 'root', password: '050618', database: 'seat_selection'
    });
    const [rows] = await conn.execute('SELECT id, room_id, seat_number, zone, row_num, col_num, has_socket, is_window FROM seat ORDER BY id');
    
    let sql = fs.readFileSync('d:/market-handsome/SeatSelection/backend/src/main/resources/data-h2.sql', 'utf-8');
    sql += '\n\n-- ========== 座位数据 ==========\n';
    sql += 'INSERT INTO seat (id, room_id, seat_number, zone, row_num, col_num, has_socket, is_window, qr_code, status, create_time, update_time) VALUES\n';
    
    for (let i = 0; i < rows.length; i++) {
        const r = rows[i];
        const comma = (i < rows.length - 1) ? ',' : ';';
        sql += `(${r.id}, ${r.room_id}, '${r.seat_number}', '${r.zone}', ${r.row_num}, ${r.col_num}, ${r.has_socket}, ${r.is_window}, 'seat://${r.id}', 1, '2026-05-11 13:50:50', '2026-05-11 13:50:50')${comma}\n`;
    }
    
    fs.writeFileSync('d:/market-handsome/SeatSelection/backend/src/main/resources/data-h2.sql', sql, 'utf-8');
    console.log(`成功导出 ${rows.length} 条座位数据`);
    await conn.end();
}

main().catch(e => console.error(e));
