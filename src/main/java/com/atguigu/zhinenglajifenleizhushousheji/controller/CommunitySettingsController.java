package com.atguigu.zhinenglajifenleizhushousheji.controller;

import com.atguigu.zhinenglajifenleizhushousheji.entity.SystemSetting;
import com.atguigu.zhinenglajifenleizhushousheji.repository.SystemSettingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpSession;
import java.util.Map;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/community/settings")
@CrossOrigin
public class CommunitySettingsController {

    @Autowired
    private SystemSettingRepository systemSettingRepository;

    private void checkCommunityAdmin(HttpSession session) {
        String role = (String) session.getAttribute("role");
        if (!"COMMUNITY_ADMIN".equals(role)) {
            throw new RuntimeException("无权访问");
        }
    }

    @GetMapping
    public ResponseEntity<?> getSettings(@RequestParam Long communityId, HttpSession session) {
        checkCommunityAdmin(session);
        List<SystemSetting> settings = systemSettingRepository.findByCommunityId(communityId);
        // Convert list to map
        Map<String, String> result = settings.stream()
                .collect(Collectors.toMap(SystemSetting::getConfigKey, SystemSetting::getConfigValue));
        return ResponseEntity.ok(result);
    }

    @PostMapping
    public ResponseEntity<?> saveSettings(@RequestBody Map<String, Object> body, HttpSession session) {
        checkCommunityAdmin(session);
        Long communityId = Long.valueOf(body.get("communityId").toString());
        Map<String, Object> settings = (Map<String, Object>) body.get("settings");
        
        for (Map.Entry<String, Object> entry : settings.entrySet()) {
            String key = entry.getKey();
            String value = entry.getValue() != null ? entry.getValue().toString() : "";
            
            SystemSetting setting = systemSettingRepository.findByCommunityIdAndConfigKey(communityId, key)
                    .orElse(new SystemSetting());
            
            if (setting.getId() == null) {
                setting.setCommunityId(communityId);
                setting.setConfigKey(key);
            }
            setting.setConfigValue(value);
            systemSettingRepository.save(setting);
        }
        
        return ResponseEntity.ok(Map.of("success", true));
    }
}
