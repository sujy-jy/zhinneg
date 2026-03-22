package com.atguigu.zhinenglajifenleizhushousheji.controller;

import com.atguigu.zhinenglajifenleizhushousheji.entity.UpcycleComment;
import com.atguigu.zhinenglajifenleizhushousheji.entity.UpcycleProject;
import com.atguigu.zhinenglajifenleizhushousheji.entity.UpcycleStep;
import com.atguigu.zhinenglajifenleizhushousheji.entity.UpcycleSubmission;
import com.atguigu.zhinenglajifenleizhushousheji.service.UpcycleService;
import com.atguigu.zhinenglajifenleizhushousheji.repository.UpcycleLikeRepository;
import com.atguigu.zhinenglajifenleizhushousheji.repository.UpcycleCollectionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpSession;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/upcycle")
@CrossOrigin
public class UpcycleController {
    @Autowired
    private UpcycleService upcycleService;
    @Autowired
    private UpcycleLikeRepository likeRepository;
    @Autowired
    private UpcycleCollectionRepository collectionRepository;

    @GetMapping("/projects")
    public Page<UpcycleProject> list(@RequestParam(required = false) String category,
                                     @RequestParam(required = false) Integer difficulty,
                                     @RequestParam(required = false) String q,
                                     @RequestParam(required = false) Double minCarbon,
                                     @RequestParam(defaultValue = "latest") String sort,
                                     @RequestParam(defaultValue = "0") int page,
                                     @RequestParam(defaultValue = "10") int size) {
        return upcycleService.list(category, difficulty, q, minCarbon, sort, page, size);
    }

    @GetMapping("/projects/{id}")
    public Map<String, Object> detail(@PathVariable Long id, HttpSession session) {
        UpcycleProject p = upcycleService.get(id).orElseThrow();
        if (p.getStatus() != null && !"APPROVED".equals(p.getStatus())) {
            Long userId = (Long) session.getAttribute("userId");
            String role = (String) session.getAttribute("role");
            boolean admin = "COMMUNITY_ADMIN".equals(role) || "SUPER_ADMIN".equals(role);
            if (!admin && (userId == null || !userId.equals(p.getUserId()))) throw new IllegalStateException("无权限");
        }
        List<UpcycleStep> steps = upcycleService.steps(id);
        return Map.of("project", p, "steps", steps);
    }

    @GetMapping("/admin/pending")
    public Page<UpcycleProject> pending(@RequestParam(required = false) String category,
                                        @RequestParam(required = false) Integer difficulty,
                                        @RequestParam(required = false) String q,
                                        @RequestParam(required = false) Double minCarbon,
                                        @RequestParam(defaultValue = "latest") String sort,
                                        @RequestParam(defaultValue = "0") int page,
                                        @RequestParam(defaultValue = "10") int size,
                                        HttpSession session) {
        String role = (String) session.getAttribute("role");
        if (role == null || !"COMMUNITY_ADMIN".equals(role)) throw new IllegalStateException("无权限");
        return upcycleService.listByStatus("PENDING", category, difficulty, q, minCarbon, sort, page, size);
    }

    @PostMapping("/projects")
    public UpcycleProject create(@RequestBody Map<String, Object> body, HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) throw new IllegalStateException("用户未登录");
        UpcycleProject p = new UpcycleProject();
        p.setTitle((String) body.get("title"));
        p.setCategory((String) body.get("category"));
        Object d = body.get("difficulty");
        if (d instanceof Number) p.setDifficulty(((Number) d).intValue());
        Object c = body.get("estimatedCarbonSave");
        if (c instanceof Number) p.setEstimatedCarbonSave(((Number) c).doubleValue());
        p.setRequiredTools((String) body.get("requiredTools"));
        p.setTags((String) body.get("tags"));
        p.setCoverImageUrl((String) body.get("coverImageUrl"));
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> steps = (List<Map<String, Object>>) body.get("steps");
        List<UpcycleStep> stepEntities = steps == null ? null : steps.stream().map(m -> {
            UpcycleStep s = new UpcycleStep();
            s.setDescription((String) m.get("description"));
            Object so = m.get("stepOrder");
            if (so instanceof Number) s.setStepOrder(((Number) so).intValue());
            s.setImageUrl((String) m.get("imageUrl"));
            return s;
        }).toList();
        return upcycleService.create(userId, p, stepEntities);
    }

    @PutMapping("/projects/{id}")
    public UpcycleProject update(@PathVariable Long id, @RequestBody Map<String, Object> body, HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) throw new IllegalStateException("用户未登录");
        UpcycleProject input = new UpcycleProject();
        input.setTitle((String) body.get("title"));
        input.setCategory((String) body.get("category"));
        Object d = body.get("difficulty");
        if (d instanceof Number) input.setDifficulty(((Number) d).intValue());
        Object c = body.get("estimatedCarbonSave");
        if (c instanceof Number) input.setEstimatedCarbonSave(((Number) c).doubleValue());
        input.setRequiredTools((String) body.get("requiredTools"));
        input.setTags((String) body.get("tags"));
        input.setCoverImageUrl((String) body.get("coverImageUrl"));

        @SuppressWarnings("unchecked")
        List<Map<String, Object>> steps = (List<Map<String, Object>>) body.get("steps");
        List<UpcycleStep> stepEntities = steps == null ? null : steps.stream().map(m -> {
            UpcycleStep s = new UpcycleStep();
            s.setDescription((String) m.get("description"));
            Object so = m.get("stepOrder");
            if (so instanceof Number) s.setStepOrder(((Number) so).intValue());
            s.setImageUrl((String) m.get("imageUrl"));
            return s;
        }).toList();

        return upcycleService.update(userId, id, input, stepEntities);
    }

    @PostMapping("/projects/{id}/submit")
    public UpcycleProject submit(@PathVariable Long id, HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) throw new IllegalStateException("用户未登录");
        return upcycleService.submit(userId, id);
    }

    @PostMapping("/projects/{id}/approve")
    public UpcycleProject approve(@PathVariable Long id, HttpSession session) {
        String role = (String) session.getAttribute("role");
        if (role == null || !"COMMUNITY_ADMIN".equals(role)) throw new IllegalStateException("无权限");
        return upcycleService.approve(id);
    }

    @PostMapping("/projects/{id}/reject")
    public UpcycleProject reject(@PathVariable Long id, HttpSession session) {
        String role = (String) session.getAttribute("role");
        if (role == null || !"COMMUNITY_ADMIN".equals(role)) throw new IllegalStateException("无权限");
        return upcycleService.reject(id);
    }

    @PostMapping("/projects/{id}/like")
    public Integer like(@PathVariable Long id, HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) throw new IllegalStateException("用户未登录");
        return upcycleService.like(id, userId);
    }

    @DeleteMapping("/projects/{id}/like")
    public Integer unlike(@PathVariable Long id, HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) throw new IllegalStateException("用户未登录");
        return upcycleService.unlike(id, userId);
    }

    @PostMapping("/projects/{id}/collect")
    public boolean collect(@PathVariable Long id, HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) throw new IllegalStateException("用户未登录");
        return upcycleService.collect(id, userId);
    }

    @DeleteMapping("/projects/{id}/collect")
    public boolean uncollect(@PathVariable Long id, HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) throw new IllegalStateException("用户未登录");
        return upcycleService.uncollect(id, userId);
    }

    @GetMapping("/projects/{id}/comments")
    public List<UpcycleComment> listComments(@PathVariable Long id) { return upcycleService.listComments(id); }

    @PostMapping("/projects/{id}/comments")
    public UpcycleComment addComment(@PathVariable Long id, @RequestParam String content, HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) throw new IllegalStateException("用户未登录");
        return upcycleService.addComment(id, userId, content);
    }

    @PostMapping("/submissions")
    public UpcycleSubmission submitCompletion(@RequestParam Long projectId,
                                              @RequestParam(required = false) Double measuredCarbonSave,
                                              @RequestParam(required = false) String beforeImageUrl,
                                              @RequestParam(required = false) String afterImageUrl,
                                              @RequestParam(required = false) String note,
                                              HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) throw new IllegalStateException("用户未登录");
        return upcycleService.submitCompletion(projectId, userId, measuredCarbonSave, beforeImageUrl, afterImageUrl, note);
    }

    @GetMapping("/admin/submissions")
    public org.springframework.data.domain.Page<com.atguigu.zhinenglajifenleizhushousheji.vo.UpcycleSubmissionVO> adminSubmissions(
            @RequestParam(required = false) Long projectId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            HttpSession session) {
        String role = (String) session.getAttribute("role");
        if (role == null || !"COMMUNITY_ADMIN".equals(role)) throw new IllegalStateException("无权限");
        return upcycleService.listSubmissions(projectId, page, size);
    }

    @GetMapping("/comments")
    public org.springframework.data.domain.Page<com.atguigu.zhinenglajifenleizhushousheji.vo.UpcycleCommentVO> comments(
            @RequestParam(required = false) Long projectId,
            @RequestParam(required = false) String q,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return upcycleService.listCommentsAll(projectId, q, page, size);
    }

    @GetMapping("/projects/{id}/user-status")
    public java.util.Map<String, Boolean> userStatus(@PathVariable Long id, HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        boolean liked = false, collected = false;
        if (userId != null) {
            liked = likeRepository.existsByProjectIdAndUserId(id, userId);
            collected = collectionRepository.existsByProjectIdAndUserId(id, userId);
        }
        return java.util.Map.of("liked", liked, "collected", collected);
    }
}
