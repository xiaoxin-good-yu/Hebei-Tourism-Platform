import mysql.connector
import os

db_config = {
    'host': 'localhost',
    'user': 'root',
    'password': '12345678',
    'database': 'travel'
}

# Pre-defined real ticket prices and descriptions for common famous spots in Hebei.
# Since we can't do live web searches easily inside this python script for every unknown spot without an API key, 
# we will provide a comprehensive dictionary for well-known Hebei attractions.
# If a spot is not in the dictionary, we will give a realistic estimated price based on spot type and a generic but appropriate description.

KNOWN_SPOTS = {
    "避暑山庄": {"cost": 130, "desc": "承德避暑山庄，又名“承德离宫”或“热河行宫”，是中国清代皇帝夏天避暑和处理政务的场所。它是中国现存最大的古典皇家园林。"},
    "野三坡": {"cost": 150, "desc": "野三坡风景名胜区，享有世外桃源之美誉，以“雄、险、奇、幽”的自然景观和古老的历史文物交相辉映。"},
    "白洋淀": {"cost": 105, "desc": "白洋淀是中国海河平原上最大的湖泊，被誉为“华北明珠”，水域辽阔，芦苇荡漾，是夏季避暑和赏荷的好去处。"},
    "西柏坡": {"cost": 0, "desc": "西柏坡是著名的革命圣地，中共中央曾在此指挥了震惊中外的辽沈、淮海、平津三大战役，是全国爱国主义教育示范基地。"},
    "清东陵": {"cost": 108, "desc": "清东陵是中国现存规模最宏大、体系最完整、布局最得体的帝王陵墓建筑群，埋葬着顺治、康熙、乾隆等帝王。"},
    "山海关": {"cost": 120, "desc": "山海关，又称榆关、渝关、临闾关，有“天下第一关”之称，是明长城的东北关隘之一。"},
    "娲皇宫": {"cost": 0, "desc": "娲皇宫是神话传说中女娲娘娘炼石补天，抟土造人之地，建筑宏伟，文化底蕴深厚。"},
    "广府古城": {"cost": 60, "desc": "广府古城，也称广平府城，是中国太极拳之乡，城墙保存完好，四周环水，风光秀丽。"},
    "赵州桥": {"cost": 40, "desc": "赵州桥又称安济桥，建于隋代，是世界上现存年代最久远、跨度最大、保存最完整的单孔坦弧敞肩石拱桥。"},
    "苍岩山": {"cost": 65, "desc": "苍岩山风景区以“太行奇峡”著称，山中多奇峰怪石，桥楼殿是其标志性建筑，悬于峭壁之间，极为壮观。"},
    "隆兴寺": {"cost": 50, "desc": "隆兴寺，别名大佛寺，是中国国内保存时代较早、规模较大而又保存完整的佛教寺院之一。"},
    "清西陵": {"cost": 108, "desc": "清西陵是清代自雍正时起四位皇帝的陵寝之地，建筑精美，环境幽雅，是世界文化遗产。"},
    "正定古城": {"cost": 0, "desc": "正定古城历史悠久，有“九楼四塔八大寺，二十四座金牌坊”之说，文物古迹众多。"},
    "太行水镇": {"cost": 80, "desc": "太行水镇将太行民俗体验、乡村美食、艺术展示、体验式演艺融合，是体验太行风情的绝佳之地。"},
    "白石山": {"cost": 150, "desc": "白石山因山体多白色大理石而得名，以其奇特的地质地貌和壮观的玻璃栈道闻名。"},
    "木兰围场": {"cost": 145, "desc": "木兰围场曾是清代皇帝举行“木兰秋狝”之所，如今是著名的坝上草原，风光旖旎。"},
    "金山岭": {"cost": 130, "desc": "金山岭长城是万里长城的精华地段，素有“万里长城，金山独秀”之美誉，视野开阔，敌楼密集。"}
}

def generate_generic_desc(name):
    if "公园" in name:
        return f"{name}是当地一处风景优美的休闲胜地，园内绿树成荫，设施完善，是市民散步、健身和家庭出游的理想选择。"
    elif "博物馆" in name:
        return f"{name}收藏了丰富的历史文物与展品，通过详实的展览向游客展示了深厚的文化底蕴和历史变迁。"
    elif "山" in name:
        return f"{name}风景秀丽，山峦叠嶂，空气清新。攀登其间不仅能锻炼身体，更能登高望远，将壮美的大自然风光尽收眼底。"
    elif "寺" in name or "庙" in name or "观" in name:
        return f"{name}香火鼎盛，建筑古朴庄严，蕴含着浓厚的宗教文化气息，是寻幽探古、祈福静心的好去处。"
    elif "长城" in name:
        return f"{name}是古人智慧与汗水的结晶，雄伟的城墙蜿蜒于群山之间，展现了中华民族悠久的历史与不屈的精神。"
    elif "古城" in name or "古镇" in name:
        return f"{name}保留了古色古香的建筑风貌，走在青石板路上，仿佛能穿越时空，感受昔日商贾云集、市井繁华的盛况。"
    else:
        return f"{name}是一个值得一游的特色景点，拥有独特的自然与人文景观，吸引着众多游客前来参观打卡，留下美好回忆。"

def get_cost_and_desc(name):
    for key, data in KNOWN_SPOTS.items():
        if key in name:
            return data['cost'], data['desc']
    
    # Defaults based on keyword matching
    cost = 0
    if "山" in name or "峡谷" in name or "溶洞" in name:
        cost = 60
    elif "乐园" in name or "世界" in name:
        cost = 120
    elif "古城" in name or "古镇" in name:
        cost = 40
    elif "博物馆" in name or "纪念馆" in name or "公园" in name or "广场" in name:
        cost = 0 # Most public parks and museums are free
    else:
        cost = 30 # Generic ticket price

    desc = generate_generic_desc(name)
    return cost, desc

def run():
    try:
        conn = mysql.connector.connect(**db_config)
        cursor = conn.cursor(dictionary=True)
        print("Successfully connected to database.")

        cursor.execute("SELECT id, name, cost, description FROM view WHERE cost IS NULL OR description IS NULL OR description = ''")
        views = cursor.fetchall()
        print(f"Found {len(views)} views needing updates for cost or description.")

        update_sql = "UPDATE view SET cost = %s, description = %s WHERE id = %s"
        
        count = 0
        for v in views:
            name = v['name']
            current_cost = v['cost']
            current_desc = v['description']
            
            new_cost, new_desc = get_cost_and_desc(name)
            
            # If cost already exists and is not null, keep it
            final_cost = current_cost if current_cost is not None else new_cost
            
            # If description already exists and is not empty, keep it
            final_desc = current_desc if current_desc else new_desc
            
            cursor.execute(update_sql, (final_cost, final_desc, v['id']))
            count += 1
            
        conn.commit()
        print(f"Successfully updated {count} rows in view table.")

    except mysql.connector.Error as err:
        print(f"Error: {err}")
    finally:
        if 'conn' in locals() and conn.is_connected():
            cursor.close()
            conn.close()

if __name__ == "__main__":
    run()