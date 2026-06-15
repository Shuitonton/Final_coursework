package com.example.redbooklite.data.local

import com.example.redbooklite.model.Note

object SeedData {

    fun generate(): List<Note> {
        val now = System.currentTimeMillis()
        return listOf(
            Note(id = 1, title = "夏日的晚风与橘子汽水", content = "夏天的傍晚，坐在阳台上喝一瓶冰镇的橘子汽水，看着天空从橙红色渐变成深蓝。", coverUrl = "https://images.unsplash.com/photo-1507525428034-b723cf961d3e?w=400&h=533&fit=crop", authorName = "旅行者小张", category = "travel", likeCount = 128, createdAt = now - 1000000),
            Note(id = 2, title = "周末的咖啡馆", content = "藏在弄堂深处的小咖啡馆，手冲咖啡配上刚出炉的可颂。", coverUrl = "https://images.unsplash.com/photo-1501339847302-ac426a4a7cbb?w=400&h=533&fit=crop", authorName = "咖啡爱好者", category = "food", likeCount = 56, createdAt = now - 2000000),
            Note(id = 3, title = "山间徒步日记", content = "从清晨出发，穿过竹林和小溪，最终在日落前登顶。", coverUrl = "https://images.unsplash.com/photo-1464822759023-fed622ff2c3b?w=400&h=533&fit=crop", authorName = "户外达人Leo", category = "travel", likeCount = 203, createdAt = now - 3000000),
            Note(id = 4, title = "一束花的仪式感", content = "路过花店买了一束洋甘菊，插在窗边的玻璃瓶里。", coverUrl = "https://images.unsplash.com/photo-1490750967868-88aa4f44baee?w=400&h=533&fit=crop", authorName = "花艺师小雨", category = "fashion", likeCount = 89, createdAt = now - 4000000),
            Note(id = 5, title = "深夜厨房：番茄意面", content = "用冰箱里仅剩的番茄、大蒜和意面做了份宵夜。秘密是多放黑胡椒。", coverUrl = "https://images.unsplash.com/photo-1473093295043-cdd812d0e601?w=400&h=533&fit=crop", authorName = "深夜食堂主厨", category = "food", likeCount = 167, createdAt = now - 5000000),
            Note(id = 6, title = "老街的记忆", content = "青石板路，斑驳的墙壁，老奶奶坐在门口摇着蒲扇。", coverUrl = "https://images.unsplash.com/photo-1449824913935-59a10b8d2000?w=400&h=533&fit=crop", authorName = "城市漫游者", category = "travel", likeCount = 145, createdAt = now - 6000000),
            Note(id = 7, title = "云朵收藏家", content = "今天下午的云特别好看，像一团团棉花糖飘在蓝天上。", coverUrl = "https://images.unsplash.com/photo-1534088568595-a066f410bcda?w=400&h=533&fit=crop", authorName = "天空观察员", category = "travel", likeCount = 312, createdAt = now - 7000000),
            Note(id = 8, title = "读书笔记：追风筝的人", content = "\"为你，千千万万遍。\" 重读这本书，依然被哈桑的忠诚深深打动。", coverUrl = "https://images.unsplash.com/photo-1544947950-fa07a98d237f?w=400&h=533&fit=crop", authorName = "书虫小婉", category = "fashion", likeCount = 78, createdAt = now - 8000000),
            Note(id = 9, title = "健身三个月的蜕变", content = "从最开始只能跑1公里到现在轻松5公里，体重减了8公斤。", coverUrl = "https://images.unsplash.com/photo-1571019613454-1cb2f99b2d8b?w=400&h=533&fit=crop", authorName = "健身小白逆袭中", category = "fashion", likeCount = 432, createdAt = now - 9000000),
            Note(id = 10, title = "秋日穿搭分享", content = "卡其色风衣 + 白色针织衫 + 直筒牛仔裤，秋天最舒服的搭配。", coverUrl = "https://images.unsplash.com/photo-1445205170230-053b83016050?w=400&h=533&fit=crop", authorName = "穿搭博主Amber", category = "fashion", likeCount = 256, createdAt = now - 10000000),
            Note(id = 11, title = "自制手账入门", content = "买了胶带、贴纸和各种颜色的笔，正式开始手账之旅！", coverUrl = "https://images.unsplash.com/photo-1517842645767-c639042777db?w=400&h=533&fit=crop", authorName = "手账新手", category = "fashion", likeCount = 94, createdAt = now - 11000000),
            Note(id = 12, title = "家是避风港", content = "窗外下着大雨，窝在被子里看电影，这种天气最适合宅家了。", coverUrl = "https://images.unsplash.com/photo-1484154218962-a197022b5858?w=400&h=533&fit=crop", authorName = "宅家达人", category = "travel", likeCount = 188, createdAt = now - 12000000),
            Note(id = 13, title = "城市夜景拍摄技巧", content = "用三脚架 + 长曝光，拍出流光溢彩的夜景大片。", coverUrl = "https://images.unsplash.com/photo-1477959858617-67f85cf4f1df?w=400&h=533&fit=crop", authorName = "摄影师阿杰", category = "travel", likeCount = 521, createdAt = now - 13000000),
            Note(id = 14, title = "一个人的火锅也要仪式感", content = "小电锅 + 自己喜欢的食材 = 完美的单人火锅。", coverUrl = "https://images.unsplash.com/photo-1504674900247-0877df9cc836?w=400&h=533&fit=crop", authorName = "美食猎人", category = "food", likeCount = 278, createdAt = now - 14000000),
            Note(id = 15, title = "新手养猫指南", content = "接回小猫咪之前，猫砂盆、猫抓板、猫粮、食碗水碗都要提前准备好。", coverUrl = "https://images.unsplash.com/photo-1514888286974-6c03e2ca1dba?w=400&h=533&fit=crop", authorName = "铲屎官小陈", category = "travel", likeCount = 345, createdAt = now - 15000000),
            Note(id = 16, title = "海边日出", content = "凌晨四点半起床，驱车一小时到海边，看太阳从海平面升起。", coverUrl = "https://images.unsplash.com/photo-1507525428034-b723cf961d3e?w=400&h=533&fit=crop", authorName = "追光者", category = "travel", likeCount = 189, createdAt = now - 16000000),
            Note(id = 17, title = "极简生活的第30天", content = "断舍离了一大批东西后，房间变得干净整洁，心情也舒畅了很多。", coverUrl = "https://images.unsplash.com/photo-1494438639946-1ebd1d20bf85?w=400&h=533&fit=crop", authorName = "极简主义者", category = "fashion", likeCount = 156, createdAt = now - 17000000),
            Note(id = 18, title = "绿植养护小技巧", content = "养了半年的龟背竹终于长出新叶子了！关键是疏松透气的土壤。", coverUrl = "https://images.unsplash.com/photo-1483794344563-d27a8d18014e?w=400&h=533&fit=crop", authorName = "植物爱好者", category = "travel", likeCount = 112, createdAt = now - 18000000),
        )
    }
}
