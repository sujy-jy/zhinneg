const pptxgen = require("pptxgenjs");

// 创建演示文稿
let pres = new pptxgen();
pres.layout = 'LAYOUT_16x9';
pres.author = '绿源智分团队';
pres.title = '绿源智分 - 智能垃圾分类助手';
pres.subject = '计算机设计大赛参赛作品';

// 定义配色方案 - 环保绿色主题
const colors = {
    primary: "2C5F2D",      // 森林绿
    secondary: "97BC62",    // 苔藓绿
    accent: "4CAF50",       // 明亮绿
    light: "F5F5F5",        // 奶油白
    dark: "1B4332",         // 深绿
    text: "333333",         // 深灰文字
    white: "FFFFFF"
};

// ===== 第1页：封面 =====
let slide1 = pres.addSlide();
// 背景色块
slide1.addShape(pres.shapes.RECTANGLE, {
    x: 0, y: 0, w: 10, h: 5.625,
    fill: { color: colors.primary }
});
// 装饰圆形
slide1.addShape(pres.shapes.OVAL, {
    x: 7.5, y: -1, w: 4, h: 4,
    fill: { color: colors.secondary, transparency: 30 }
});
slide1.addShape(pres.shapes.OVAL, {
    x: -1, y: 3.5, w: 3, h: 3,
    fill: { color: colors.accent, transparency: 20 }
});
// 标题
slide1.addText("绿源智分", {
    x: 0.5, y: 1.5, w: 9, h: 1,
    fontSize: 54, fontFace: "微软雅黑", bold: true,
    color: colors.white, align: "center"
});
// 副标题
slide1.addText("智能垃圾分类助手系统", {
    x: 0.5, y: 2.6, w: 9, h: 0.6,
    fontSize: 28, fontFace: "微软雅黑",
    color: colors.secondary, align: "center"
});
// 参赛信息
slide1.addText("计算机设计大赛参赛作品", {
    x: 0.5, y: 3.8, w: 9, h: 0.5,
    fontSize: 18, fontFace: "微软雅黑",
    color: colors.white, align: "center"
});

// ===== 第2页：项目背景 =====
let slide2 = pres.addSlide();
// 标题栏
slide2.addShape(pres.shapes.RECTANGLE, {
    x: 0, y: 0, w: 10, h: 1.2,
    fill: { color: colors.primary }
});
slide2.addText("项目背景", {
    x: 0.5, y: 0.3, w: 9, h: 0.7,
    fontSize: 32, fontFace: "微软雅黑", bold: true,
    color: colors.white
});
// 内容区域
slide2.addText([
    { text: "垃圾分类政策推进", options: { bold: true, breakLine: true } },
    { text: "国家大力推进垃圾分类制度，但公众对分类标准认知不足", options: { breakLine: true, bullet: true } },
    { text: "", options: { breakLine: true } },
    { text: "现有解决方案痛点", options: { bold: true, breakLine: true } },
    { text: "传统查询方式效率低，缺乏趣味性和互动性", options: { breakLine: true, bullet: true } },
    { text: "缺少激励机制，用户参与度不高", options: { breakLine: true, bullet: true } },
    { text: "", options: { breakLine: true } },
    { text: "我们的解决方案", options: { bold: true, breakLine: true } },
    { text: "AI图像识别 + 语音交互 + 游戏化设计 + 社区运营", options: { breakLine: true, bullet: true } }
], {
    x: 0.5, y: 1.5, w: 9, h: 3.8,
    fontSize: 18, fontFace: "微软雅黑",
    color: colors.text, lineSpacing: 28
});

// ===== 第3页：系统架构 =====
let slide3 = pres.addSlide();
// 标题栏
slide3.addShape(pres.shapes.RECTANGLE, {
    x: 0, y: 0, w: 10, h: 1.2,
    fill: { color: colors.primary }
});
slide3.addText("技术架构", {
    x: 0.5, y: 0.3, w: 9, h: 0.7,
    fontSize: 32, fontFace: "微软雅黑", bold: true,
    color: colors.white
});
// 后端技术栈
slide3.addShape(pres.shapes.ROUNDED_RECTANGLE, {
    x: 0.5, y: 1.5, w: 4.2, h: 3.8,
    fill: { color: colors.light },
    rectRadius: 0.1
});
slide3.addText("后端技术栈", {
    x: 0.7, y: 1.7, w: 3.8, h: 0.5,
    fontSize: 20, fontFace: "微软雅黑", bold: true,
    color: colors.primary
});
slide3.addText([
    { text: "Spring Boot 3.2.5", options: { breakLine: true, bullet: true } },
    { text: "Spring AI 0.8.1", options: { breakLine: true, bullet: true } },
    { text: "Spring Data JPA", options: { breakLine: true, bullet: true } },
    { text: "MyBatis-Plus", options: { breakLine: true, bullet: true } },
    { text: "MySQL 8.0 + Redis 6.2", options: { breakLine: true, bullet: true } },
    { text: "阿里云百炼平台API", options: { breakLine: true, bullet: true } }
], {
    x: 0.7, y: 2.3, w: 3.8, h: 2.8,
    fontSize: 16, fontFace: "微软雅黑",
    color: colors.text
});
// 前端技术栈
slide3.addShape(pres.shapes.ROUNDED_RECTANGLE, {
    x: 5.3, y: 1.5, w: 4.2, h: 3.8,
    fill: { color: colors.light },
    rectRadius: 0.1
});
slide3.addText("前端技术栈", {
    x: 5.5, y: 1.7, w: 3.8, h: 0.5,
    fontSize: 20, fontFace: "微软雅黑", bold: true,
    color: colors.primary
});
slide3.addText([
    { text: "Vue 3 + Vite 5.0", options: { breakLine: true, bullet: true } },
    { text: "Element Plus (PC端)", options: { breakLine: true, bullet: true } },
    { text: "Vant (移动端)", options: { breakLine: true, bullet: true } },
    { text: "响应式布局设计", options: { breakLine: true, bullet: true } },
    { text: "CSS Media Queries", options: { breakLine: true, bullet: true } }
], {
    x: 5.5, y: 2.3, w: 3.8, h: 2.8,
    fontSize: 16, fontFace: "微软雅黑",
    color: colors.text
});

// ===== 第4页：核心功能 =====
let slide4 = pres.addSlide();
slide4.addShape(pres.shapes.RECTANGLE, {
    x: 0, y: 0, w: 10, h: 1.2,
    fill: { color: colors.primary }
});
slide4.addText("核心功能模块", {
    x: 0.5, y: 0.3, w: 9, h: 0.7,
    fontSize: 32, fontFace: "微软雅黑", bold: true,
    color: colors.white
});
// 功能卡片
const features = [
    { title: "AI图像识别", desc: "拍照识别垃圾种类", icon: "📷" },
    { title: "语音交互", desc: "语音查询分类信息", icon: "🎤" },
    { title: "文字查询", desc: "快速搜索垃圾类型", icon: "🔍" },
    { title: "知识科普", desc: "环保知识学习", icon: "📚" }
];
features.forEach((f, i) => {
    let x = 0.5 + (i % 2) * 4.8;
    let y = 1.5 + Math.floor(i / 2) * 2;
    slide4.addShape(pres.shapes.ROUNDED_RECTANGLE, {
        x: x, y: y, w: 4.3, h: 1.8,
        fill: { color: colors.light },
        rectRadius: 0.1
    });
    slide4.addText(f.icon, {
        x: x + 0.2, y: y + 0.4, w: 0.8, h: 0.8,
        fontSize: 36, align: "center"
    });
    slide4.addText(f.title, {
        x: x + 1.2, y: y + 0.3, w: 2.8, h: 0.6,
        fontSize: 20, fontFace: "微软雅黑", bold: true,
        color: colors.primary
    });
    slide4.addText(f.desc, {
        x: x + 1.2, y: y + 0.9, w: 2.8, h: 0.6,
        fontSize: 14, fontFace: "微软雅黑",
        color: colors.text
    });
});

// ===== 第5页：特色功能 =====
let slide5 = pres.addSlide();
slide5.addShape(pres.shapes.RECTANGLE, {
    x: 0, y: 0, w: 10, h: 1.2,
    fill: { color: colors.primary }
});
slide5.addText("特色功能", {
    x: 0.5, y: 0.3, w: 9, h: 0.7,
    fontSize: 32, fontFace: "微软雅黑", bold: true,
    color: colors.white
});
// 挑战功能
slide5.addShape(pres.shapes.ROUNDED_RECTANGLE, {
    x: 0.5, y: 1.5, w: 4.4, h: 3.8,
    fill: { color: colors.secondary, transparency: 20 },
    rectRadius: 0.1
});
slide5.addText("🎯 挑战功能", {
    x: 0.7, y: 1.7, w: 4, h: 0.6,
    fontSize: 22, fontFace: "微软雅黑", bold: true,
    color: colors.primary
});
slide5.addText([
    { text: "个人挑战赛", options: { bold: true, breakLine: true } },
    { text: "测试垃圾分类知识水平", options: { breakLine: true } },
    { text: "", options: { breakLine: true } },
    { text: "社区PK赛", options: { bold: true, breakLine: true } },
    { text: "与社区用户竞技互动", options: { breakLine: true } },
    { text: "", options: { breakLine: true } },
    { text: "积分排名系统", options: { bold: true, breakLine: true } },
    { text: "实时更新成绩排名", options: { breakLine: true } }
], {
    x: 0.7, y: 2.4, w: 4, h: 2.8,
    fontSize: 15, fontFace: "微软雅黑",
    color: colors.text
});
// 社区功能
slide5.addShape(pres.shapes.ROUNDED_RECTANGLE, {
    x: 5.1, y: 1.5, w: 4.4, h: 3.8,
    fill: { color: colors.secondary, transparency: 20 },
    rectRadius: 0.1
});
slide5.addText("🏘️ 社区功能", {
    x: 5.3, y: 1.7, w: 4, h: 0.6,
    fontSize: 22, fontFace: "微软雅黑", bold: true,
    color: colors.primary
});
slide5.addText([
    { text: "社区加入与管理", options: { bold: true, breakLine: true } },
    { text: "基于地理位置的社区划分", options: { breakLine: true } },
    { text: "", options: { breakLine: true } },
    { text: "投放点预约", options: { bold: true, breakLine: true } },
    { text: "智能预约垃圾投放时间", options: { breakLine: true } },
    { text: "", options: { breakLine: true } },
    { text: "绿色生活中心", options: { bold: true, breakLine: true } },
    { text: "环保产品兑换与推荐", options: { breakLine: true } }
], {
    x: 5.3, y: 2.4, w: 4, h: 2.8,
    fontSize: 15, fontFace: "微软雅黑",
    color: colors.text
});

// ===== 第6页：创新点 =====
let slide6 = pres.addSlide();
slide6.addShape(pres.shapes.RECTANGLE, {
    x: 0, y: 0, w: 10, h: 1.2,
    fill: { color: colors.primary }
});
slide6.addText("创新亮点", {
    x: 0.5, y: 0.3, w: 9, h: 0.7,
    fontSize: 32, fontFace: "微软雅黑", bold: true,
    color: colors.white
});
// 创新点列表
const innovations = [
    { num: "01", title: "多模态AI识别", desc: "融合图像识别与语音交互，提供便捷的查询体验" },
    { num: "02", title: "游戏化设计", desc: "挑战模式与积分系统，提升用户参与度和粘性" },
    { num: "03", title: "社区化运营", desc: "构建垃圾分类社区，促进邻里互动与环保意识" },
    { num: "04", title: "碳足迹追踪", desc: "记录用户环保贡献，可视化展示减碳成果" }
];
innovations.forEach((item, i) => {
    let y = 1.4 + i * 1;
    // 编号圆圈
    slide6.addShape(pres.shapes.OVAL, {
        x: 0.5, y: y + 0.1, w: 0.6, h: 0.6,
        fill: { color: colors.accent }
    });
    slide6.addText(item.num, {
        x: 0.5, y: y + 0.15, w: 0.6, h: 0.5,
        fontSize: 14, fontFace: "微软雅黑", bold: true,
        color: colors.white, align: "center"
    });
    // 标题
    slide6.addText(item.title, {
        x: 1.3, y: y, w: 3, h: 0.5,
        fontSize: 18, fontFace: "微软雅黑", bold: true,
        color: colors.primary
    });
    // 描述
    slide6.addText(item.desc, {
        x: 1.3, y: y + 0.45, w: 8, h: 0.5,
        fontSize: 14, fontFace: "微软雅黑",
        color: colors.text
    });
});

// ===== 第7页：界面展示 =====
let slide7 = pres.addSlide();
slide7.addShape(pres.shapes.RECTANGLE, {
    x: 0, y: 0, w: 10, h: 1.2,
    fill: { color: colors.primary }
});
slide7.addText("界面展示", {
    x: 0.5, y: 0.3, w: 9, h: 0.7,
    fontSize: 32, fontFace: "微软雅黑", bold: true,
    color: colors.white
});
// 添加示例图片占位说明
slide7.addShape(pres.shapes.ROUNDED_RECTANGLE, {
    x: 0.5, y: 1.5, w: 2.8, h: 3.8,
    fill: { color: colors.light },
    rectRadius: 0.1,
    line: { color: colors.secondary, width: 2 }
});
slide7.addText("首页", {
    x: 0.5, y: 3.2, w: 2.8, h: 0.5,
    fontSize: 16, fontFace: "微软雅黑",
    color: colors.text, align: "center"
});
slide7.addShape(pres.shapes.ROUNDED_RECTANGLE, {
    x: 3.6, y: 1.5, w: 2.8, h: 3.8,
    fill: { color: colors.light },
    rectRadius: 0.1,
    line: { color: colors.secondary, width: 2 }
});
slide7.addText("AI识别", {
    x: 3.6, y: 3.2, w: 2.8, h: 0.5,
    fontSize: 16, fontFace: "微软雅黑",
    color: colors.text, align: "center"
});
slide7.addShape(pres.shapes.ROUNDED_RECTANGLE, {
    x: 6.7, y: 1.5, w: 2.8, h: 3.8,
    fill: { color: colors.light },
    rectRadius: 0.1,
    line: { color: colors.secondary, width: 2 }
});
slide7.addText("挑战模式", {
    x: 6.7, y: 3.2, w: 2.8, h: 0.5,
    fontSize: 16, fontFace: "微软雅黑",
    color: colors.text, align: "center"
});

// ===== 第8页：工作量统计 =====
let slide8 = pres.addSlide();
slide8.addShape(pres.shapes.RECTANGLE, {
    x: 0, y: 0, w: 10, h: 1.2,
    fill: { color: colors.primary }
});
slide8.addText("工作量统计", {
    x: 0.5, y: 0.3, w: 9, h: 0.7,
    fontSize: 32, fontFace: "微软雅黑", bold: true,
    color: colors.white
});
// 统计数据
const stats = [
    { num: "50+", label: "后端接口", desc: "RESTful API设计" },
    { num: "30+", label: "前端页面", desc: "Vue组件开发" },
    { num: "40+", label: "数据库表", desc: "MySQL表设计" },
    { num: "20+", label: "功能模块", desc: "核心业务功能" }
];
stats.forEach((s, i) => {
    let x = 0.5 + i * 2.4;
    slide8.addShape(pres.shapes.ROUNDED_RECTANGLE, {
        x: x, y: 1.6, w: 2.2, h: 3.5,
        fill: { color: colors.light },
        rectRadius: 0.1
    });
    slide8.addText(s.num, {
        x: x, y: 2, w: 2.2, h: 1,
        fontSize: 42, fontFace: "微软雅黑", bold: true,
        color: colors.accent, align: "center"
    });
    slide8.addText(s.label, {
        x: x, y: 3.1, w: 2.2, h: 0.5,
        fontSize: 18, fontFace: "微软雅黑", bold: true,
        color: colors.primary, align: "center"
    });
    slide8.addText(s.desc, {
        x: x, y: 3.7, w: 2.2, h: 0.8,
        fontSize: 13, fontFace: "微软雅黑",
        color: colors.text, align: "center"
    });
});

// ===== 第9页：延展设计 =====
let slide9 = pres.addSlide();
slide9.addShape(pres.shapes.RECTANGLE, {
    x: 0, y: 0, w: 10, h: 1.2,
    fill: { color: colors.primary }
});
slide9.addText("延展设计与未来规划", {
    x: 0.5, y: 0.3, w: 9, h: 0.7,
    fontSize: 32, fontFace: "微软雅黑", bold: true,
    color: colors.white
});
// 时间线
slide9.addShape(pres.shapes.LINE, {
    x: 1, y: 2.5, w: 8, h: 0,
    line: { color: colors.secondary, width: 3 }
});
const plans = [
    { phase: "近期", content: "小程序版本开发\n扩大用户覆盖", x: 1.5 },
    { phase: "中期", content: "智能硬件对接\n垃圾桶联动", x: 4 },
    { phase: "远期", content: "城市级部署\n数据可视化平台", x: 6.5 }
];
plans.forEach((p) => {
    // 节点
    slide9.addShape(pres.shapes.OVAL, {
        x: p.x - 0.15, y: 2.35, w: 0.3, h: 0.3,
        fill: { color: colors.accent }
    });
    // 阶段
    slide9.addText(p.phase, {
        x: p.x - 0.5, y: 1.8, w: 1, h: 0.4,
        fontSize: 16, fontFace: "微软雅黑", bold: true,
        color: colors.primary, align: "center"
    });
    // 内容
    slide9.addText(p.content, {
        x: p.x - 0.8, y: 2.8, w: 1.6, h: 1.5,
        fontSize: 13, fontFace: "微软雅黑",
        color: colors.text, align: "center"
    });
});

// ===== 第10页：总结 =====
let slide10 = pres.addSlide();
slide10.addShape(pres.shapes.RECTANGLE, {
    x: 0, y: 0, w: 10, h: 5.625,
    fill: { color: colors.primary }
});
// 装饰
slide10.addShape(pres.shapes.OVAL, {
    x: 8, y: -1, w: 3, h: 3,
    fill: { color: colors.secondary, transparency: 20 }
});
slide10.addText("项目总结", {
    x: 0.5, y: 1, w: 9, h: 0.8,
    fontSize: 40, fontFace: "微软雅黑", bold: true,
    color: colors.white, align: "center"
});
slide10.addText("绿源智分通过AI技术与游戏化设计的结合，", {
    x: 0.5, y: 2, w: 9, h: 0.6,
    fontSize: 20, fontFace: "微软雅黑",
    color: colors.secondary, align: "center"
});
slide10.addText("让垃圾分类变得简单、有趣、有意义", {
    x: 0.5, y: 2.6, w: 9, h: 0.6,
    fontSize: 20, fontFace: "微软雅黑",
    color: colors.secondary, align: "center"
});
slide10.addText("助力绿色环保，共建美好家园", {
    x: 0.5, y: 3.8, w: 9, h: 0.6,
    fontSize: 24, fontFace: "微软雅黑", bold: true,
    color: colors.white, align: "center"
});

// 保存文件
pres.writeFile({ fileName: "绿源智分-参赛作品展示.pptx" })
    .then(() => {
        console.log("PPT生成成功！");
    })
    .catch((err) => {
        console.error("生成失败:", err);
    });
