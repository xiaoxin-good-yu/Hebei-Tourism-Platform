import mysql.connector
import random
import decimal

#python scripts/generate_hotel_rooms.py

# 数据库配置 - 请根据实际情况修改
db_config = {
    'host': 'localhost',
    'user': 'root',
    'password': '12345678',
    'database': 'travel'
}

# 高德地图 typeCode 映射
# 根据图片：100101-奢华, 100102-五星, 100103-四星, 100104-三星, 100105-经济型, 100200/100201-低端
TYPE_CODE_MAP = {
    '100101': 'LUXURY',    # 奢华
    '100102': 'LUXURY',    # 五星
    '100103': 'UPSCALE',   # 四星
    '100104': 'MIDSCALE',  # 三星
    '100105': 'ECONOMY',   # 经济型
    '100200': 'BUDGET',    # 招待所
    '100201': 'BUDGET',    # 青年旅舍
    '100100': 'ECONOMY',   # 普通宾馆
}

# 房型图片池 (精选有效图片)
ROOM_IMAGES = [
    "https://images.unsplash.com/photo-1611892440504-42a792e24d32",
    "https://images.unsplash.com/photo-1590490360182-c33d57733427",
    "https://images.unsplash.com/photo-1582719478250-c89cae4dc85b",
    "https://images.unsplash.com/photo-1566665797739-1674de7a421a",
    "https://images.unsplash.com/photo-1596394516093-501ba68a0ba6",
    "https://images.unsplash.com/photo-1591088398332-8a7791972843",
    "https://images.unsplash.com/photo-1578683010236-d716f9a3f461",
    "https://images.unsplash.com/photo-1566073771259-6a8506099945",
    "https://images.unsplash.com/photo-1595526114035-0d45ed16cfbf",
    "https://images.unsplash.com/photo-1590073242678-70ee3fc28e8e",
    "https://images.unsplash.com/photo-1576675784201-0e142b423952",
    "https://images.unsplash.com/photo-1560448204-e02f11c3d0e2",
]

# 房型模板定义
ROOM_TEMPLATES = {
    'LUXURY': [
        {'name': '行政大床房', 'area': '45㎡', 'bed': '1张2.0米特大床', 'mult': 1.0},
        {'name': '豪华全景双床房', 'area': '50㎡', 'bed': '2张1.35米双人床', 'mult': 1.2},
        {'name': '尊贵行政套房', 'area': '85㎡', 'bed': '1张2.0米特大床', 'mult': 2.5},
        {'name': '大使套房', 'area': '120㎡', 'bed': '1张2.4米超大床', 'mult': 5.0}
    ],
    'UPSCALE': [
        {'name': '高级大床房', 'area': '35㎡', 'bed': '1张1.8米大床', 'mult': 1.0},
        {'name': '豪华双床房', 'area': '38㎡', 'bed': '2张1.35米双人床', 'mult': 1.15},
        {'name': '商务行政房', 'area': '45㎡', 'bed': '1张1.8米大床', 'mult': 1.5},
        {'name': '精选家庭房', 'area': '50㎡', 'bed': '1张大床+1张小床', 'mult': 1.8}
    ],
    'MIDSCALE': [
        {'name': '舒适大床房', 'area': '28㎡', 'bed': '1张1.8米大床', 'mult': 1.0},
        {'name': '标准双床房', 'area': '30㎡', 'bed': '2张1.2米单人床', 'mult': 1.1},
        {'name': '高级商务房', 'area': '35㎡', 'bed': '1张1.8米大床', 'mult': 1.3}
    ],
    'ECONOMY': [
        {'name': '标准大床房', 'area': '20㎡', 'bed': '1张1.5米大床', 'mult': 1.0},
        {'name': '标准双床房', 'area': '22㎡', 'bed': '2张1.2米单人床', 'mult': 1.1},
        {'name': '特惠无窗房', 'area': '18㎡', 'bed': '1张1.5米大床', 'mult': 0.8}
    ],
    'BUDGET': [
        {'name': '大床房', 'area': '15㎡', 'bed': '1张1.5米大床', 'mult': 1.0},
        {'name': '双人间', 'area': '18㎡', 'bed': '2张1.2米单人床', 'mult': 1.1},
        {'name': '三人间', 'area': '22㎡', 'bed': '3张1.0米单人床', 'mult': 1.5}
    ]
}

def get_hotel_tier(type_code, cost):
    """根据 typeCode 和 cost 综合判断酒店档次"""
    # 优先根据 typeCode 判断
    tier = TYPE_CODE_MAP.get(str(type_code))
    
    # 如果没有映射或者为了更准确，结合价格进行微调
    if cost > 1000:
        return 'LUXURY'
    if cost > 600:
        return 'UPSCALE' if tier != 'LUXURY' else 'LUXURY'
    if cost > 300:
        return 'MIDSCALE'
    if cost > 150:
        return 'ECONOMY'
    
    return tier if tier else 'ECONOMY'

def run():
    try:
        conn = mysql.connector.connect(**db_config)
        cursor = conn.cursor(dictionary=True)
        print("Successfully connected to database.")

        # 1. 获取酒店列表
        cursor.execute("SELECT id, name, typeCode, cost FROM hotel")
        hotels = cursor.fetchall()
        print(f"Found {len(hotels)} hotels.")

        # 2. 清理旧数据 (可选)
        cursor.execute("DELETE FROM hotel_room_type")
        
        insert_sql = """
            INSERT INTO hotel_room_type (hotel_id, name, area, bed_type, is_window, max_people, base_price, image_url)
            VALUES (%s, %s, %s, %s, %s, %s, %s, %s)
        """

        count = 0
        for hotel in hotels:
            hotel_id = hotel['id']
            type_code = hotel['typeCode']
            cost = float(hotel['cost']) if hotel['cost'] else 200.0
            
            # 判断档次
            tier = get_hotel_tier(type_code, cost)
            templates = ROOM_TEMPLATES.get(tier, ROOM_TEMPLATES['ECONOMY'])
            
            # 为每个酒店生成不重复的随机图片 ID 偏移
            # 使用酒店 ID 作为随机种子的一部分，保证每个酒店生成的图片集不同但固定
            random.seed(hotel_id + 888) 
            
            for t in templates:
                # 随机挑选一张图
                # Unsplash 的图片 ID 后面不能随意加参数，会导致 404
                # 我们直接使用随机选出的基础 URL，Unsplash Source API 已废弃，必须使用精确的 photo ID URL
                img_url = f"{random.choice(ROOM_IMAGES)}?q=80&w=800&auto=format&fit=crop"
                
                # 计算价格
                price = int(cost * t['mult'])
                
                # 其它属性
                is_window = 0 if '无窗' in t['name'] else 1
                max_p = 3 if '三人' in t['name'] or '家庭' in t['name'] else 2
                
                cursor.execute(insert_sql, (
                    hotel_id,
                    t['name'],
                    t['area'],
                    t['bed'],
                    is_window,
                    max_p,
                    price,
                    img_url
                ))
                count += 1
        
        conn.commit()
        print(f"Success! Inserted {count} room type records.")

    except mysql.connector.Error as err:
        print(f"Error: {err}")
    finally:
        if 'conn' in locals() and conn.is_connected():
            cursor.close()
            conn.close()

if __name__ == "__main__":
    run()
