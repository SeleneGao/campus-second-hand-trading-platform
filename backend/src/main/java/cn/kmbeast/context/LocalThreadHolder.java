package cn.kmbeast.context;

import java.util.HashMap;
import java.util.Map;

public class LocalThreadHolder {

    private static final ThreadLocal<Map<String, Integer>> USER_HOLDER = new ThreadLocal<>();

    public static void setUserId(Integer userId, Integer userRole) {
        Map<String, Integer> map = new HashMap<>();
        map.put("userId", userId);
        map.put("userRole", userRole);
        USER_HOLDER.set(map);
    }

    public static Integer getUserId() {
        Map<String, Integer> map = USER_HOLDER.get();
        if (map == null) {
            return null;
        }
        return map.get("userId");
    }

    public static Integer getRoleId() {
        Map<String, Integer> map = USER_HOLDER.get();
        if (map == null) {
            return null;
        }
        return map.get("userRole");
    }

    public static void clear() {
        USER_HOLDER.remove();
    }

}
