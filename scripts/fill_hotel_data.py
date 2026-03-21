import mysql.connector
import random

db_config = {
    'host': 'localhost',
    'user': 'root',
    'password': '12345678',
    'database': 'travel'
}

def run():
    try:
        conn = mysql.connector.connect(**db_config)
        cursor = conn.cursor(dictionary=True)
        print("Successfully connected to database.")

        cursor.execute("SELECT id, name, brand, characteristic, opentime_today, opentime_week, description, image_url, rating, min_price FROM hotel")
        hotels = cursor.fetchall()
        print(f"Found {len(hotels)} total hotels. Checking and filling missing data...")

        update_sql = """
            UPDATE hotel 
            SET brand = %s, 
                characteristic = %s, 
                opentime_today = %s, 
                opentime_week = %s,
                description = %s,
                image_url = %s,
                rating = %s,
                min_price = %s
            WHERE id = %s
        """

        characteristics_pool = [
            "免费取消", "立即确认", "含早餐", "免费停车", "游泳池", "健身房", "行李寄存", "24小时前台", "叫醒服务"
        ]

        # 从 generate_hotel_rooms.py 中借用图片池
        ROOM_IMAGES = [
            "https://images.unsplash.com/photo-1611892440504-42a792e24d32",
            "https://images.unsplash.com/photo-1590490360182-c33d57733427",
            "https://images.unsplash.com/photo-1582719478250-c89cae4dc85b",
            "https://images.unsplash.com/photo-1566665797739-1674de7a421a",
            "https://images.unsplash.com/photo-1596394516093-501ba68a0ba6",
            "https://images.unsplash.com/photo-1591088398332-8a7791972843",
            "https://images.unsplash.com/photo-1578683010236-d716f9a3f461",
            "https://images.unsplash.com/photo-1566073771259-6a8506099945",
            "https://images.unsplash.com/photo-1595526114035-0d45ed16cfbf"
        ]

        descriptions = [
            "酒店位置优越，交通便利，周边配套设施齐全，是您商务出行和休闲旅游的理想下榻之所。",
            "酒店环境优雅，客房布置温馨舒适，提供高品质的床品和洗浴用品，让您享受宾至如归的体验。",
            "酒店拥有多种房型供您选择，设施完善，服务周到，致力于为您打造一个安静、舒适的休息空间。",
            "酒店地理位置极佳，靠近核心商圈和著名景点，出行十分便捷，是探索这座城市的绝佳起点。",
            "本酒店以其卓越的服务和现代化的设施闻名，无论是短暂亦或是长期住宿，都能满足您的各项需求。"
        ]

        for hotel in hotels:
            name = hotel['name'] or ""
            
            # Determine brand from name (only if it's currently null)
            brand = hotel['brand']
            if brand is None:
                if "汉庭" in name:
                    brand = 1
                elif "如家" in name:
                    brand = 2
                elif "维也纳" in name:
                    brand = 3
                elif "全季" in name:
                    brand = 4
                elif "格林豪泰" in name:
                    brand = 5
                elif "七天" in name or "7天" in name:
                    brand = 6
                
            # Random characteristics (only if currently null)
            characteristic = hotel['characteristic']
            if characteristic is None or characteristic.strip() == "":
                char_list = random.sample(characteristics_pool, random.randint(2, 4))
                characteristic = ",".join(char_list)
            
            # Open times 描述优化 (only if currently null)
            opentime_today = hotel['opentime_today']
            if opentime_today is None or opentime_today.strip() == "":
                opentime_today = "24小时营业"
                
            opentime_week = hotel['opentime_week']
            if opentime_week is None or opentime_week.strip() == "":
                opentime_week = "周一至周日 00:00-24:00"
            
            # 描述 (only if currently null)
            description = hotel['description']
            if description is None or description.strip() == "":
                description = random.choice(descriptions)

            # 图片 (only if currently null)
            image_url = hotel['image_url']
            if image_url is None or image_url.strip() == "":
                image_url = random.choice(ROOM_IMAGES)

            # 评分 3.5 ~ 5.0 (only if currently null)
            rating = hotel['rating']
            if rating is None or str(rating).strip() == "":
                rating = str(round(random.uniform(3.5, 5.0), 1))
            else:
                rating = str(rating)

            # 重新生成 min_price 确保每家酒店价格不同且符合实际
            # 根据品牌来估算一个基础的合理底价范围
            if brand == 1 or brand == 2 or brand == 6: # 汉庭，如家，七天 等快捷酒店
                min_price = random.randint(120, 250)
            elif brand == 3 or brand == 4 or brand == 5: # 维也纳，全季，格林豪泰 等中端酒店
                min_price = random.randint(220, 450)
            else:
                # 针对名字中含有豪华/大酒店/国际的，设置高一点
                if "豪华" in name or "国际" in name or "大酒店" in name or "温泉" in name or "度假" in name:
                    min_price = random.randint(400, 1500)
                elif "客栈" in name or "青旅" in name or "青年旅舍" in name or "民宿" in name:
                    min_price = random.randint(50, 150)
                else:
                    min_price = random.randint(100, 350)

            cursor.execute(update_sql, (brand, characteristic, opentime_today, opentime_week, description, image_url, rating, min_price, hotel['id']))

        conn.commit()
        print("Updated successfully.")

    except mysql.connector.Error as err:
        print(f"Error: {err}")
    finally:
        if 'conn' in locals() and conn.is_connected():
            cursor.close()
            conn.close()

if __name__ == "__main__":
    run()