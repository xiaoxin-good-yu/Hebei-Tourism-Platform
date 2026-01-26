import mysql.connector
import random
from datetime import date, timedelta
import decimal

# 数据库配置 - 请根据实际情况修改
db_config = {
    'host': 'localhost',
    'user': 'root',
    'password': '12345678',
    'database': 'travel'
}

# 配置
DAYS_TO_GENERATE = 90  # 生成未来多少天
MIN_STOCK = 5          # 最小库存
MAX_STOCK = 10         # 最大库存
BATCH_SIZE = 5000      # 批量插入的大小

def run():
    try:
        conn = mysql.connector.connect(**db_config)
        cursor = conn.cursor(dictionary=True)
        print("Successfully connected to database.")

        # 1. 检查 hotel_room_inventory 表是否存在，不存在则创建
        create_table_sql = """
        CREATE TABLE IF NOT EXISTS hotel_room_inventory (
            id BIGINT PRIMARY KEY AUTO_INCREMENT,
            hotel_id BIGINT NOT NULL COMMENT '冗余字段，便于查询',
            room_type_id BIGINT NOT NULL COMMENT '关联房型ID',
            date DATE NOT NULL COMMENT '日期',
            price DECIMAL(10,2) NOT NULL COMMENT '当日价格',
            stock INT NOT NULL COMMENT '当日剩余库存',
            status TINYINT DEFAULT 1 COMMENT '状态: 1-开售, 0-停售',
            UNIQUE KEY uk_room_date (room_type_id, date),
            INDEX idx_hotel_date (hotel_id, date)
        );
        """
        cursor.execute(create_table_sql)
        print("Ensured hotel_room_inventory table exists.")

        # 2. 获取所有房型数据
        print("Fetching room types...")
        cursor.execute("SELECT id, hotel_id, base_price FROM hotel_room_type")
        room_types = cursor.fetchall()
        print(f"Found {len(room_types)} room types. Calculating inventory...")

        if not room_types:
            print("No room types found. Please run generate_hotel_rooms.py first.")
            return

        # 3. 准备日期列表 (修改为增量检查逻辑)
        # 不再是简单生成未来90天，而是检查每个房型缺失的日期
        # 为了效率，我们只计算需要补充的日期范围：
        # 策略：总是确保从今天起未来 DAYS_TO_GENERATE 天有数据
        
        today = date.today()
        target_end_date = today + timedelta(days=DAYS_TO_GENERATE)
        
        print(f"Targeting inventory coverage from {today} to {target_end_date}")

        # 4. 生成数据 (使用 INSERT IGNORE 或 ON DUPLICATE KEY UPDATE)
        # 这里我们保持 UPDATE 逻辑，这样如果重复运行可以刷新库存（可选）
        # 如果只想补充缺失的，可以改逻辑。但在开发阶段，覆盖更新是合理的。
        
        insert_sql = """
            INSERT INTO hotel_room_inventory (hotel_id, room_type_id, date, price, stock, status)
            VALUES (%s, %s, %s, %s, %s, 1)
            ON DUPLICATE KEY UPDATE 
                price = VALUES(price) 
                -- 注意：生产环境通常不更新 stock，以免覆盖已消耗的库存。
                -- 但这里作为初始化/重置脚本，我们允许重置库存。
                , stock = VALUES(stock)
        """
        
        # 优化：仅查询已有的最大日期可能不够，因为可能中间缺几天。
        # 简单粗暴且健壮的方法：
        # 直接生成未来90天的所有日期组合，利用数据库的主键冲突来决定是插入还是更新。
        # 如果数据量极大（千万级），则需要先 query max(date) 再 append。
        # 考虑到当前是演示级别，直接循环生成即可。

        date_list = [today + timedelta(days=x) for x in range(DAYS_TO_GENERATE)]
        
        batch_data = []
        total_inserted = 0

        # 为了保证性能，我们使用生成器或者分批处理
        # 这里为了随机性，每个房型都设定一个独立的库存基数
        for room in room_types:
            room_id = room['id']
            hotel_id = room['hotel_id']
            base_price = float(room['base_price']) if room['base_price'] else 200.0
            
            # 为该房型随机生成一个“基准库存”，保证该房型大部分时间的库存水平一致
            # 但也会有日期的波动
            room_base_stock = random.randint(MIN_STOCK, MAX_STOCK)
            
            for day_offset, current_date in enumerate(date_list):
                # 价格波动：周五周六(5,6)价格上涨 20%
                weekday = current_date.weekday()
                day_price = base_price
                if weekday >= 4: # 周五、周六、周日
                    day_price = base_price * 1.2
                
                # 库存波动：随机减少 0-3 个库存，模拟部分已被预订
                # 确保库存不低于 0
                day_stock = max(0, room_base_stock - random.randint(0, 3))
                # 确保库存不超过 MAX_STOCK 且不低于 MIN_STOCK (按题目要求，这里我们理解为初始分配的库存)
                # 修正题目要求逻辑：题目要求每个房间库存不同，介于5-10之间。
                # 我们可以直接随机生成 5-10
                day_stock = random.randint(MIN_STOCK, MAX_STOCK)

                batch_data.append((
                    hotel_id,
                    room_id,
                    current_date,
                    day_price,
                    day_stock
                ))

                if len(batch_data) >= BATCH_SIZE:
                    cursor.executemany(insert_sql, batch_data)
                    conn.commit()
                    total_inserted += len(batch_data)
                    print(f"Inserted {total_inserted} records...", end='\r')
                    batch_data = []

        # 插入剩余数据
        if batch_data:
            cursor.executemany(insert_sql, batch_data)
            conn.commit()
            total_inserted += len(batch_data)
        
        # 5. 清理过期数据 (可选)
        # 删除今天之前的所有库存记录，保持表大小可控
        print("\nCleaning up expired inventory...")
        cleanup_sql = "DELETE FROM hotel_room_inventory WHERE date < %s"
        cursor.execute(cleanup_sql, (today,))
        print(f"Deleted {cursor.rowcount} expired records.")

        print(f"\nSuccess! Total inventory records generated/updated: {total_inserted}")

    except mysql.connector.Error as err:
        print(f"Error: {err}")
    finally:
        if 'conn' in locals() and conn.is_connected():
            cursor.close()
            conn.close()

if __name__ == "__main__":
    run()
