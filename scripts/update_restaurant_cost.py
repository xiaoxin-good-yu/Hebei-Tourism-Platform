import mysql.connector
import random

db_config = {
    'host': 'localhost',
    'user': 'root',
    'password': '12345678',
    'database': 'travel'
}

def get_estimated_cost(type_code):
    """
    根据高德POI的type_code前缀，估算餐厅的人均消费 (cost)
    0501xx: 中餐厅 -> 随机 50-150
    0502xx: 外国餐厅 -> 随机 80-250
    0503xx: 快餐厅 -> 随机 15-40
    0504xx: 休闲餐饮/咖啡厅/茶馆 -> 随机 30-80
    0505xx: 糕点/甜品店 -> 随机 20-50
    其他餐饮相关 -> 随机 30-100
    """
    if not type_code:
        return random.randint(30, 100)
        
    prefix = str(type_code)[:4]
    if prefix == '0501': # 中餐
        return random.randint(50, 150)
    elif prefix == '0502': # 外国餐厅
        return random.randint(80, 250)
    elif prefix == '0503': # 快餐
        return random.randint(15, 40)
    elif prefix == '0504': # 休闲饮品
        return random.randint(30, 80)
    elif prefix == '0505': # 甜品糕点
        return random.randint(20, 50)
    elif str(type_code).startswith('05'): # 其他餐饮
        return random.randint(30, 100)
    else:
        return random.randint(30, 100)

def run():
    try:
        conn = mysql.connector.connect(**db_config)
        cursor = conn.cursor(dictionary=True)
        print("Successfully connected to database.")

        cursor.execute("SELECT id, type_code FROM restaurant WHERE cost IS NULL OR cost = 0")
        restaurants = cursor.fetchall()
        print(f"Found {len(restaurants)} restaurants needing cost updates.")

        update_sql = "UPDATE restaurant SET cost = %s WHERE id = %s"
        
        count = 0
        for r in restaurants:
            new_cost = get_estimated_cost(r['type_code'])
            cursor.execute(update_sql, (new_cost, r['id']))
            count += 1
            
        conn.commit()
        print(f"Successfully updated {count} rows in restaurant table.")

    except mysql.connector.Error as err:
        print(f"Error: {err}")
    finally:
        if 'conn' in locals() and conn.is_connected():
            cursor.close()
            conn.close()

if __name__ == "__main__":
    run()