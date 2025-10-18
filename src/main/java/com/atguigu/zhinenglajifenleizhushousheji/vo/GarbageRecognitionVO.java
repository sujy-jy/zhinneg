package com.atguigu.zhinenglajifenleizhushousheji.vo;

import lombok.Data;

import java.util.List;

@Data
public class GarbageRecognitionVO {
    /**
     * 识别结果列表
     */
    private List<RecognitionResult> results;
    
    /**
     * 是否识别成功
     */
    private Boolean success;
    
    /**
     * 错误信息
     */
    private String errorMsg;
    
    @Data
    public static class RecognitionResult {
        /**
         * 垃圾类别
         */
        private String category;
        
        /**
         * 置信度
         */
        private Double confidence;
        
        /**
         * 垃圾名称
         */
        private String name;
        
        /**
         * 处理建议
         */
        private String suggestion;
    }
}