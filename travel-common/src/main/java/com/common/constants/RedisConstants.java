package com.common.constants;

public interface RedisConstants {

    // 评论点赞
    String LIKE_KEY_PREFIX = "travel:like:";

    String LIKE_COUNT_KEY_PREFIX = "travel:like:count:";

    String DIRTY_KEY = "travel:dirty";

    // 景点收藏喜欢
    String COLLECTION_VIEW_KEY = "travel:view:collection:";

    String COLLECTION_COUNT_VIEW_KEY = "travel:view:collection:count:";

    String ENJOY_VIEW_KEY = "travel:view:enjoy:";

    String ENJOY_COUNT_VIEW_KEY = "travel:view:enjoy:count:";

    // 酒店收藏喜欢
    String COLLECTION_HOTEL_KEY = "travel:hotel:collection:";

    String COLLECTION_COUNT_HOTEL_KEY = "travel:hotel:collection:count:";

    String ENJOY_HOTEL_KEY = "travel:hotel:enjoy:";

    String ENJOY_COUNT_HOTEL_KEY = "travel:hotel:enjoy:count:";


    // 景点酒店访问量
    String VIEW_COUNT_ATTRACTION_KEY = "travel:attraction:views:";
    String HOTEL_COUNT_ATTRACTION_KEY = "travel:attraction:hotel:";
}
