package com.atguigu.zhinenglajifenleizhushousheji.service;

import com.atguigu.zhinenglajifenleizhushousheji.entity.*;
import com.atguigu.zhinenglajifenleizhushousheji.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UpcycleService {
    @Autowired
    private UpcycleProjectRepository projectRepository;
    @Autowired
    private UpcycleStepRepository stepRepository;
    @Autowired
    private UpcycleSubmissionRepository submissionRepository;
    @Autowired
    private UpcycleLikeRepository likeRepository;
    @Autowired
    private UpcycleCommentRepository commentRepository;
    @Autowired
    private UpcycleCollectionRepository collectionRepository;
    @Autowired
    private VirtualWalletService virtualWalletService;
    @Autowired
    private GarbageRecordRepository garbageRecordRepository;

    public Page<UpcycleProject> list(String category, Integer difficulty, String q, Double minCarbon, String sort, int page, int size) {
        Sort s;
        if ("trending".equalsIgnoreCase(sort)) {
            s = Sort.by(Sort.Order.desc("likeCount"), Sort.Order.desc("completedCount"), Sort.Order.desc("createdAt"));
        } else {
            s = Sort.by(Sort.Order.desc("createdAt"));
        }
        Pageable pageable = PageRequest.of(page, size, s);
        String likeCategory = category == null ? "" : category;
        String likeTitle = q == null ? "" : q;
        Page<UpcycleProject> base = projectRepository.findByStatusAndCategoryContainingAndTitleContaining("APPROVED", likeCategory, likeTitle, pageable);
        List<UpcycleProject> filtered = base.getContent().stream().filter(p -> {
            boolean a = difficulty == null || difficulty.equals(p.getDifficulty());
            boolean b = minCarbon == null || (p.getEstimatedCarbonSave() != null && p.getEstimatedCarbonSave() >= minCarbon);
            return a && b;
        }).collect(Collectors.toList());
        return new org.springframework.data.domain.PageImpl<>(filtered, pageable, base.getTotalElements());
    }

    public Page<UpcycleProject> listByStatus(String status, String category, Integer difficulty, String q, Double minCarbon, String sort, int page, int size) {
        Sort s;
        if ("trending".equalsIgnoreCase(sort)) {
            s = Sort.by(Sort.Order.desc("likeCount"), Sort.Order.desc("completedCount"), Sort.Order.desc("createdAt"));
        } else {
            s = Sort.by(Sort.Order.desc("createdAt"));
        }
        Pageable pageable = PageRequest.of(page, size, s);
        String likeCategory = category == null ? "" : category;
        String likeTitle = q == null ? "" : q;
        Page<UpcycleProject> base = projectRepository.findByStatusAndCategoryContainingAndTitleContaining(status, likeCategory, likeTitle, pageable);
        List<UpcycleProject> filtered = base.getContent().stream().filter(p -> {
            boolean a = difficulty == null || difficulty.equals(p.getDifficulty());
            boolean b = minCarbon == null || (p.getEstimatedCarbonSave() != null && p.getEstimatedCarbonSave() >= minCarbon);
            return a && b;
        }).collect(Collectors.toList());
        return new org.springframework.data.domain.PageImpl<>(filtered, pageable, base.getTotalElements());
    }

    public Optional<UpcycleProject> get(Long id) { return projectRepository.findById(id); }

    public List<UpcycleStep> steps(Long projectId) { return stepRepository.findByProjectIdOrderByStepOrderAsc(projectId); }

    public UpcycleProject create(Long userId, UpcycleProject project, List<UpcycleStep> steps) {
        project.setUserId(userId);
        project.setStatus("DRAFT");
        UpcycleProject saved = projectRepository.save(project);
        if (steps != null) {
            int order = 1;
            for (UpcycleStep s : steps) {
                s.setProjectId(saved.getId());
                if (s.getStepOrder() == null) s.setStepOrder(order++);
            }
            stepRepository.saveAll(steps);
        }
        return saved;
    }

    @Transactional
    public UpcycleProject update(Long userId, Long id, UpcycleProject input, List<UpcycleStep> steps) {
        UpcycleProject p = projectRepository.findById(id).orElseThrow();
        if (!p.getUserId().equals(userId)) throw new IllegalStateException("无权限");
        if (p.getStatus() != null && ("PENDING".equals(p.getStatus()) || "APPROVED".equals(p.getStatus()))) {
            throw new IllegalStateException("当前状态不允许编辑");
        }

        if (input.getTitle() != null) p.setTitle(input.getTitle());
        if (input.getCategory() != null) p.setCategory(input.getCategory());
        if (input.getDifficulty() != null) p.setDifficulty(input.getDifficulty());
        if (input.getEstimatedCarbonSave() != null) p.setEstimatedCarbonSave(input.getEstimatedCarbonSave());
        if (input.getRequiredTools() != null) p.setRequiredTools(input.getRequiredTools());
        if (input.getTags() != null) p.setTags(input.getTags());
        if (input.getCoverImageUrl() != null) p.setCoverImageUrl(input.getCoverImageUrl());

        UpcycleProject saved = projectRepository.save(p);

        if (steps != null) {
            stepRepository.deleteByProjectId(saved.getId());
            int order = 1;
            for (UpcycleStep s : steps) {
                s.setProjectId(saved.getId());
                if (s.getStepOrder() == null) s.setStepOrder(order++);
            }
            stepRepository.saveAll(steps);
        }

        return saved;
    }

    public UpcycleProject submit(Long userId, Long id) {
        UpcycleProject p = projectRepository.findById(id).orElseThrow();
        if (!p.getUserId().equals(userId)) throw new IllegalStateException("无权限");
        p.setStatus("PENDING");
        return projectRepository.save(p);
    }

    public UpcycleProject approve(Long id) {
        UpcycleProject p = projectRepository.findById(id).orElseThrow();
        p.setStatus("APPROVED");
        return projectRepository.save(p);
    }

    public UpcycleProject reject(Long id) {
        UpcycleProject p = projectRepository.findById(id).orElseThrow();
        p.setStatus("REJECTED");
        return projectRepository.save(p);
    }

    public int like(Long projectId, Long userId) {
        if (likeRepository.existsByProjectIdAndUserId(projectId, userId)) return projectRepository.findById(projectId).map(UpcycleProject::getLikeCount).orElse(0);
        UpcycleLike like = new UpcycleLike();
        like.setProjectId(projectId);
        like.setUserId(userId);
        likeRepository.save(like);
        UpcycleProject p = projectRepository.findById(projectId).orElseThrow();
        p.setLikeCount(p.getLikeCount() + 1);
        projectRepository.save(p);
        return p.getLikeCount();
    }

    public int unlike(Long projectId, Long userId) {
        Optional<UpcycleLike> l = likeRepository.findByProjectIdAndUserId(projectId, userId);
        if (l.isPresent()) {
            likeRepository.delete(l.get());
            UpcycleProject p = projectRepository.findById(projectId).orElseThrow();
            p.setLikeCount(Math.max(0, p.getLikeCount() - 1));
            projectRepository.save(p);
            return p.getLikeCount();
        }
        return projectRepository.findById(projectId).map(UpcycleProject::getLikeCount).orElse(0);
    }

    public boolean collect(Long projectId, Long userId) {
        if (collectionRepository.existsByProjectIdAndUserId(projectId, userId)) return true;
        UpcycleCollection c = new UpcycleCollection();
        c.setProjectId(projectId);
        c.setUserId(userId);
        collectionRepository.save(c);
        UpcycleProject p = projectRepository.findById(projectId).orElseThrow();
        p.setCollectCount(p.getCollectCount() + 1);
        projectRepository.save(p);
        return true;
    }

    public boolean uncollect(Long projectId, Long userId) {
        Optional<UpcycleCollection> c = collectionRepository.findByProjectIdAndUserId(projectId, userId);
        if (c.isPresent()) {
            collectionRepository.delete(c.get());
            UpcycleProject p = projectRepository.findById(projectId).orElseThrow();
            p.setCollectCount(Math.max(0, p.getCollectCount() - 1));
            projectRepository.save(p);
            return true;
        }
        return false;
    }

    public UpcycleComment addComment(Long projectId, Long userId, String content) {
        UpcycleComment c = new UpcycleComment();
        c.setProjectId(projectId);
        c.setUserId(userId);
        c.setContent(content);
        return commentRepository.save(c);
    }

    public List<UpcycleComment> listComments(Long projectId) { return commentRepository.findByProjectIdOrderByCreatedAtDesc(projectId); }

    public UpcycleSubmission submitCompletion(Long projectId, Long userId, Double measuredCarbonSave, String beforeImageUrl, String afterImageUrl, String note) {
        
        // 使用事务确保一致性
        
        return doSubmitCompletion(projectId, userId, measuredCarbonSave, beforeImageUrl, afterImageUrl, note);
    }

    @Transactional
    protected UpcycleSubmission doSubmitCompletion(Long projectId, Long userId, Double measuredCarbonSave, String beforeImageUrl, String afterImageUrl, String note) {
        UpcycleSubmission s = new UpcycleSubmission();
        s.setProjectId(projectId);
        s.setUserId(userId);
        s.setMeasuredCarbonSave(measuredCarbonSave);
        s.setBeforeImageUrl(beforeImageUrl);
        s.setAfterImageUrl(afterImageUrl);
        s.setNote(note);
        submissionRepository.save(s);
        UpcycleProject p = projectRepository.findById(projectId).orElseThrow();
        p.setCompletedCount(p.getCompletedCount() + 1);
        projectRepository.save(p);
        int coins = (int) Math.round(5 + (measuredCarbonSave != null ? measuredCarbonSave : (p.getEstimatedCarbonSave() != null ? p.getEstimatedCarbonSave() : 0)) * 2);
        coins = Math.min(coins, 100);
        virtualWalletService.addBalance(userId, coins);
        GarbageRecord gr = new GarbageRecord();
        gr.setUserId(userId);
        gr.setGarbageName(p.getTitle());
        gr.setCategory("其他垃圾");
        gr.setMethod("upcycle");
        gr.setCreateTime(LocalDateTime.now());
        gr.setWeight(null);
        gr.setCarbonReduction(measuredCarbonSave != null ? measuredCarbonSave : p.getEstimatedCarbonSave());
        garbageRecordRepository.save(gr);
        return s;
    }

    public org.springframework.data.domain.Page<com.atguigu.zhinenglajifenleizhushousheji.vo.UpcycleSubmissionVO> listSubmissions(Long projectId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Order.desc("completedAt")));
        org.springframework.data.domain.Page<UpcycleSubmission> base;
        if (projectId != null) {
            base = submissionRepository.findByProjectId(projectId, pageable);
        } else {
            base = submissionRepository.findAll(pageable);
        }
        List<com.atguigu.zhinenglajifenleizhushousheji.vo.UpcycleSubmissionVO> content = base.getContent().stream().map(s -> {
            UpcycleProject p = projectRepository.findById(s.getProjectId()).orElse(null);
            com.atguigu.zhinenglajifenleizhushousheji.vo.UpcycleSubmissionVO vo = new com.atguigu.zhinenglajifenleizhushousheji.vo.UpcycleSubmissionVO();
            vo.setId(s.getId());
            vo.setProjectId(s.getProjectId());
            vo.setUserId(s.getUserId());
            vo.setMeasuredCarbonSave(s.getMeasuredCarbonSave());
            vo.setBeforeImageUrl(s.getBeforeImageUrl());
            vo.setAfterImageUrl(s.getAfterImageUrl());
            vo.setNote(s.getNote());
            vo.setCompletedAt(s.getCompletedAt());
            if (p != null) {
                vo.setProjectTitle(p.getTitle());
                vo.setProjectCategory(p.getCategory());
            }
            return vo;
        }).collect(Collectors.toList());
        return new org.springframework.data.domain.PageImpl<>(content, pageable, base.getTotalElements());
    }

    public org.springframework.data.domain.Page<com.atguigu.zhinenglajifenleizhushousheji.vo.UpcycleCommentVO> listCommentsAll(Long projectId, String q, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Order.desc("createdAt")));
        org.springframework.data.domain.Page<UpcycleComment> base;
        if (projectId != null) {
            base = commentRepository.findByProjectId(projectId, pageable);
        } else if (q != null && !q.isEmpty()) {
            base = commentRepository.findByContentContainingIgnoreCase(q, pageable);
        } else {
            base = commentRepository.findAll(pageable);
        }
        List<com.atguigu.zhinenglajifenleizhushousheji.vo.UpcycleCommentVO> content = base.getContent().stream().map(c -> {
            UpcycleProject p = projectRepository.findById(c.getProjectId()).orElse(null);
            com.atguigu.zhinenglajifenleizhushousheji.vo.UpcycleCommentVO vo = new com.atguigu.zhinenglajifenleizhushousheji.vo.UpcycleCommentVO();
            vo.setId(c.getId());
            vo.setProjectId(c.getProjectId());
            vo.setUserId(c.getUserId());
            vo.setContent(c.getContent());
            vo.setCreatedAt(c.getCreatedAt());
            if (p != null) { vo.setProjectTitle(p.getTitle()); vo.setProjectCategory(p.getCategory()); }
            return vo;
        }).collect(Collectors.toList());
        return new org.springframework.data.domain.PageImpl<>(content, pageable, base.getTotalElements());
    }
}
