-- Active: 1771210468766@@127.0.0.1@3306@garbage_db
const pptxgen = require("pptxgenjs");

// 创建演示文稿
let pres = new pptxgen();
pres.layout = 'LAYOUT_16x9';
pres.author = '绿源智分团队';
pres.title = '绿源智分社区 - 智慧垃圾分类与社区治理系统';
pres.subject = '计算机设计大赛参赛作品';

// 定义配色方案 - 环保绿色主题
const colors = {
    primary: "2C5F2D",      // 森林绿
    secondary: "97BC62",    // 苔藓绿
    accent: "4CAF50",       // 明亮绿
    light: "F5F5F5",        // 奶油白
    dark: "1B4332",         // 深绿
    text: "333333",         // 深灰文字
    white: "FFFFFF",
    orange: "FF9800",       // 橙色强调
    blue: "2196F3"          // 蓝色强调
};

// ===== 第1页：封面 =====
let slide1 = pres.addSlide();
slide1.addShape(pres.shapes.RECTANGLE, {
    x: 0, y: 0, w: 10, h: 5.625,
    fill: { color: colors.primary }
});
slide1.addShape(pres.shapes.OVAL, {
    x: 7.5, y: -1, w: 4, h: 4,
    fill: { color: colors.secondary, transparency: 30 }
});
slide1.addShape(pres.shapes.OVAL, {
    x: -1, y: 3.5, w: 3, h: 3,
    fill: { color: colors.accent, transparency: 20 }
});
slide1.addText("绿源智分社区", {
    x: 0.5, y: 1.3, w: 9, h: 1,
    fontSize: 52, fontFace: "微软雅黑", bold: true,
    color: colors.white, align: "center"
});
slide1.addText("智慧垃圾分类与社区治理系统", {
    x: 0.5, y: 2.4, w: 9, h: 0.6,
    fontSize: 26, fontFace: "微软雅黑",
    color: colors.secondary, align: "center"
});
slide1.addText("计算机设计大赛参赛作品", {
    x: 0.5, y: 3.6, w: 9, h: 0.5,
    fontSize: 18, fontFace: "微软雅黑",
    color: colors.white, align: "center"
});

// ===== 第2页：目录 =====
let slide2 = pres.addSlide();
slide2.addShape(pres.shapes.RECTANGLE, {
    x: 0, y: 0, w: 10, h: 1.2,
    fill: { color: colors.primary }
});
slide2.addText("目录", {
    x: 0.5, y: 0.3, w: 9, h: 0.7,
    fontSize: 32, fontFace: "微软雅黑", bold: true,
    color: colors.white
});
const tocItems = [
    "01  项目背景与意义",
    "02  系统总体架构",
    "03  核心功能展示",
    "04  创新亮点",
    "05  延展设计",
    "06  工作量统计",
    "07  总结与展望"
];
tocItems.forEach((item, i) => {
    let y = 1.5 + i * 0.55;
    slide2.addText(item, {
        x: 1, y: y, w: 8, h: 0.5,
        fontSize: 18, fontFace: "微软雅黑",
        color: colors.text
    });
});

// ===== 第3页：项目背景 =====
let slide3 = pres.addSlide();
slide3.addShape(pres.shapes.RECTANGLE, {
    x: 0, y: 0, w: 10, h: 1.2,
    fill: { color: colors.primary }
});
slide3.addText("项目背景与意义", {
    x: 0.5, y: 0.3, w: 9, h: 0.7,
    fontSize: 32, fontFace: "微软雅黑", bold: true,
    color: colors.white
});
// 左侧：政策背景
slide3.addShape(pres.shapes.ROUNDED_RECTANGLE, {
    x: 0.5, y: 1.5, w: 4.4, h: 3.8,
    fill: { color: colors.light },
    rectRadius: 0.1
});
slide3.addText("政策背景", {
    x: 0.7, y: 1.7, w: 4, h: 0.5,
    fontSize: 20, fontFace: "微软雅黑", bold: true,
    color: colors.primary
});
slide3.addText([
    { text: "国家大力推进垃圾分类制度", options: { breakLine: true, bullet: true } },
    { text: "《固体废物污染环境防治法》实施", options: { breakLine: true, bullet: true } },
    { text: "碳达峰碳中和战略目标", options: { breakLine: true, bullet: true } },
    { text: "智慧社区建设政策导向", options: { breakLine: true, bullet: true } }
], {
    x: 0.7, y: 2.3, w: 4, h: 2.8,
    fontSize: 15, fontFace: "微软雅黑",
    color: colors.text
});
// 右侧：痛点与解决方案
slide3.addShape(pres.shapes.ROUNDED_RECTANGLE, {
    x: 5.1, y: 1.5, w: 4.4, h: 3.8,
    fill: { color: colors.light },
    rectRadius: 0.1
});
slide3.addText("解决方案", {
    x: 5.3, y: 1.7, w: 4, h: 0.5,
    fontSize: 20, fontFace: "微软雅黑", bold: true,
    color: colors.primary
});
slide3.addText([
    { text: "AI图像识别技术", options: { breakLine: true, bullet: true } },
    { text: "多角色协同治理平台", options: { breakLine: true, bullet: true } },
    { text: "游戏化激励机制", options: { breakLine: true, bullet: true } },
    { text: "碳足迹可视化追踪", options: { breakLine: true, bullet: true } }
], {
    x: 5.3, y: 2.3, w: 4, h: 2.8,
    fontSize: 15, fontFace: "微软雅黑",
    color: colors.text
});

// ===== 第4页：系统架构 =====
let slide4 = pres.addSlide();
slide4.addShape(pres.shapes.RECTANGLE, {
    x: 0, y: 0, w: 10, h: 1.2,
    fill: { color: colors.primary }
});
slide4.addText("系统总体架构", {
    x: 0.5, y: 0.3, w: 9, h: 0.7,
    fontSize: 32, fontFace: "微软雅黑", bold: true,
    color: colors.white
});
// 三层架构展示
slide4.addShape(pres.shapes.ROUNDED_RECTANGLE, {
    x: 0.5, y: 1.5, w: 2.8, h: 3.8,
    fill: { color: "E8F5E9" },
    rectRadius: 0.1
});
slide4.addText("前端层", {
    x: 0.7, y: 1.7, w: 2.4, h: 0.5,
    fontSize: 18, fontFace: "微软雅黑", bold: true,
    color: colors.primary, align: "center"
});
slide4.addText("Vue 3 + Vite\nElement Plus\nVant移动端\n响应式布局", {
    x: 0.7, y: 2.3, w: 2.4, h: 2.5,
    fontSize: 14, fontFace: "微软雅黑",
    color: colors.text, align: "center"
});

slide4.addShape(pres.shapes.ROUNDED_RECTANGLE, {
    x: 3.6, y: 1.5, w: 2.8, h: 3.8,
    fill: { color: "E3F2FD" },
    rectRadius: 0.1
});
slide4.addText("后端层", {
    x: 3.8, y: 1.7, w: 2.4, h: 0.5,
    fontSize: 18, fontFace: "微软雅黑", bold: true,
    color: colors.blue, align: "center"
});
slide4.addText("Spring Boot 3.2\nSpring AI 0.8\nJPA + MyBatis\nRESTful API", {
    x: 3.8, y: 2.3, w: 2.4, h: 2.5,
    fontSize: 14, fontFace: "微软雅黑",
    color: colors.text, align: "center"
});

slide4.addShape(pres.shapes.ROUNDED_RECTANGLE, {
    x: 6.7, y: 1.5, w: 2.8, h: 3.8,
    fill: { color: "FFF3E0" },
    rectRadius: 0.1
});
slide4.addText("数据层", {
    x: 6.9, y: 1.7, w: 2.4, h: 0.5,
    fontSize: 18, fontFace: "微软雅黑", bold: true,
    color: colors.orange, align: "center"
});
slide4.addText("MySQL 8.0\nRedis 6.2\n阿里云百炼API\n文件存储", {
    x: 6.9, y: 2.3, w: 2.4, h: 2.5,
    fontSize: 14, fontFace: "微软雅黑",
    color: colors.text, align: "center"
});

// ===== 第5页：多角色体系 =====
let slide5 = pres.addSlide();
slide5.addShape(pres.shapes.RECTANGLE, {
    x: 0, y: 0, w: 10, h: 1.2,
    fill: { color: colors.primary }
});
slide5.addText("多角色权限体系", {
    x: 0.5, y: 0.3, w: 9, h: 0.7,
    fontSize: 32, fontFace: "微软雅黑", bold: true,
    color: colors.white
});
const roles = [
    { name: "居民用户 (RESIDENT)", func: "AI图像识别分类\n语音/文字查询\n参与社区活动\n挑战赛/盲盒游戏\n环保币钱包\n积分兑换商品\n碳足迹追踪\n家庭账户管理\n改造作品分享", color: colors.accent },
    { name: "社区管理员 (COMMUNITY_ADMIN)", func: "社区Dashboard看板\n活动发布管理\n公告通知管理\n投放点管理\n预约审核处理\n居民管理\n改造作品审核\n区域数据统计", color: colors.blue },
    { name: "超级管理员 (SUPER_ADMIN)", func: "社区创建/分配\n管理员账号管理\n垃圾分类标准维护\nAI模型配置\n全局数据统计\n热力图分析\n系统参数配置\n所有社区数据监管", color: colors.orange }
];
roles.forEach((r, i) => {
    let x = 0.3 + i * 3.2;
    slide5.addShape(pres.shapes.ROUNDED_RECTANGLE, {
        x: x, y: 1.5, w: 3.1, h: 4.0,
        fill: { color: r.color, transparency: 10 },
        rectRadius: 0.1
    });
    slide5.addText(r.name, {
        x: x, y: 1.65, w: 3.1, h: 0.5,
        fontSize: 15, fontFace: "微软雅黑", bold: true,
        color: r.color, align: "center"
    });
    slide5.addText(r.func, {
        x: x + 0.1, y: 2.2, w: 2.9, h: 3.1,
        fontSize: 11, fontFace: "微软雅黑",
        color: colors.text, align: "left"
    });
});

// ===== 第6页：AI图像识别 =====
let slide6 = pres.addSlide();
slide6.addShape(pres.shapes.RECTANGLE, {
    x: 0, y: 0, w: 10, h: 1.2,
    fill: { color: colors.primary }
});
slide6.addText("核心功能一：AI图像识别", {
    x: 0.5, y: 0.3, w: 9, h: 0.7,
    fontSize: 32, fontFace: "微软雅黑", bold: true,
    color: colors.white
});
// 左侧：功能特点
slide6.addShape(pres.shapes.ROUNDED_RECTANGLE, {
    x: 0.5, y: 1.5, w: 3.5, h: 3.8,
    fill: { color: colors.light },
    rectRadius: 0.1
});
slide6.addText("功能特点", {
    x: 0.7, y: 1.7, w: 3.1, h: 0.5,
    fontSize: 18, fontFace: "微软雅黑", bold: true,
    color: colors.primary
});
slide6.addText([
    { text: "支持拍照/上传图片识别", options: { breakLine: true, bullet: true } },
    { text: "阿里云百炼AI大模型", options: { breakLine: true, bullet: true } },
    { text: "识别准确率>95%", options: { breakLine: true, bullet: true } },
    { text: "实时返回分类结果", options: { breakLine: true, bullet: true } }
], {
    x: 0.7, y: 2.3, w: 3.1, h: 2.6,
    fontSize: 13, fontFace: "微软雅黑",
    color: colors.text
});
// 中间：截图占位区
slide6.addShape(pres.shapes.ROUNDED_RECTANGLE, {
    x: 4.2, y: 1.5, w: 3.0, h: 3.8,
    fill: { color: "E8F5E9" },
    rectRadius: 0.1,
    line: { color: colors.accent, width: 2, dashType: "dash" }
});
slide6.addText("【运行截图】", {
    x: 4.2, y: 3.0, w: 3.0, h: 0.5,
    fontSize: 16, fontFace: "微软雅黑", bold: true,
    color: colors.accent, align: "center"
});
slide6.addText("AI图像识别\n界面截图", {
    x: 4.2, y: 3.5, w: 3.0, h: 0.8,
    fontSize: 12, fontFace: "微软雅黑",
    color: colors.text, align: "center"
});
// 右侧：技术实现
slide6.addShape(pres.shapes.ROUNDED_RECTANGLE, {
    x: 7.4, y: 1.5, w: 2.3, h: 3.8,
    fill: { color: "FFF8E1" },
    rectRadius: 0.1
});
slide6.addText("技术实现", {
    x: 7.6, y: 1.7, w: 1.9, h: 0.5,
    fontSize: 16, fontFace: "微软雅黑", bold: true,
    color: colors.orange
});
slide6.addText("Base64编码\n阿里云API\nSpring AI\n异步处理", {
    x: 7.6, y: 2.4, w: 1.9, h: 2.5,
    fontSize: 12, fontFace: "微软雅黑",
    color: colors.text, align: "center"
});

// ===== 第7页：语音交互 =====
let slide7 = pres.addSlide();
slide7.addShape(pres.shapes.RECTANGLE, {
    x: 0, y: 0, w: 10, h: 1.2,
    fill: { color: colors.primary }
});
slide7.addText("核心功能二：智能语音交互", {
    x: 0.5, y: 0.3, w: 9, h: 0.7,
    fontSize: 32, fontFace: "微软雅黑", bold: true,
    color: colors.white
});
// 左侧：语音功能
slide7.addShape(pres.shapes.ROUNDED_RECTANGLE, {
    x: 0.5, y: 1.5, w: 3.5, h: 3.8,
    fill: { color: colors.light },
    rectRadius: 0.1
});
slide7.addText("语音功能", {
    x: 0.7, y: 1.7, w: 3.1, h: 0.5,
    fontSize: 18, fontFace: "微软雅黑", bold: true,
    color: colors.primary
});
slide7.addText([
    { text: "语音输入垃圾名称查询", options: { breakLine: true, bullet: true } },
    { text: "AI语音助手对话交互", options: { breakLine: true, bullet: true } },
    { text: "语音识别转文字处理", options: { breakLine: true, bullet: true } },
    { text: "语音播报分类结果", options: { breakLine: true, bullet: true } }
], {
    x: 0.7, y: 2.3, w: 3.1, h: 2.6,
    fontSize: 13, fontFace: "微软雅黑",
    color: colors.text
});
// 中间：截图占位区
slide7.addShape(pres.shapes.ROUNDED_RECTANGLE, {
    x: 4.2, y: 1.5, w: 3.0, h: 3.8,
    fill: { color: "E3F2FD" },
    rectRadius: 0.1,
    line: { color: colors.blue, width: 2, dashType: "dash" }
});
slide7.addText("【运行截图】", {
    x: 4.2, y: 3.0, w: 3.0, h: 0.5,
    fontSize: 16, fontFace: "微软雅黑", bold: true,
    color: colors.blue, align: "center"
});
slide7.addText("AI语音助手\n对话界面", {
    x: 4.2, y: 3.5, w: 3.0, h: 0.8,
    fontSize: 12, fontFace: "微软雅黑",
    color: colors.text, align: "center"
});
// 右侧：AI聊天功能
slide7.addShape(pres.shapes.ROUNDED_RECTANGLE, {
    x: 7.4, y: 1.5, w: 2.3, h: 3.8,
    fill: { color: "FFF8E1" },
    rectRadius: 0.1
});
slide7.addText("AI聊天", {
    x: 7.6, y: 1.7, w: 1.9, h: 0.5,
    fontSize: 16, fontFace: "微软雅黑", bold: true,
    color: colors.orange
});
slide7.addText("知识问答\n环保科普\n智能推荐\n多轮对话", {
    x: 7.6, y: 2.4, w: 1.9, h: 2.5,
    fontSize: 12, fontFace: "微软雅黑",
    color: colors.text, align: "center"
});

// ===== 第8页：社区功能 =====
let slide8 = pres.addSlide();
slide8.addShape(pres.shapes.RECTANGLE, {
    x: 0, y: 0, w: 10, h: 1.2,
    fill: { color: colors.primary }
});
slide8.addText("核心功能三：社区治理", {
    x: 0.5, y: 0.3, w: 9, h: 0.7,
    fontSize: 32, fontFace: "微软雅黑", bold: true,
    color: colors.white
});
// 左侧：功能列表
const communityFeatures = [
    { title: "社区加入", desc: "基于地理位置的社区划分\n在线申请加入社区\n管理员审核机制" },
    { title: "活动管理", desc: "社区活动发布\n在线报名参与\n活动打卡签到" },
    { title: "投放点预约", desc: "智能预约投放时间\n避免排队等待\n投放记录追踪" },
    { title: "公告通知", desc: "社区公告发布\n政策信息推送\n重要通知提醒" }
];
communityFeatures.forEach((f, i) => {
    let x = 0.5 + (i % 2) * 2.4;
    let y = 1.5 + Math.floor(i / 2) * 1.9;
    slide8.addShape(pres.shapes.ROUNDED_RECTANGLE, {
        x: x, y: y, w: 2.2, h: 1.7,
        fill: { color: colors.light },
        rectRadius: 0.1
    });
    slide8.addText(f.title, {
        x: x + 0.1, y: y + 0.15, w: 2.0, h: 0.35,
        fontSize: 14, fontFace: "微软雅黑", bold: true,
        color: colors.primary
    });
    slide8.addText(f.desc, {
        x: x + 0.1, y: y + 0.55, w: 2.0, h: 1,
        fontSize: 10, fontFace: "微软雅黑",
        color: colors.text
    });
});
// 右侧：截图占位区
slide8.addShape(pres.shapes.ROUNDED_RECTANGLE, {
    x: 5.4, y: 1.5, w: 4.1, h: 3.8,
    fill: { color: "E8F5E9" },
    rectRadius: 0.1,
    line: { color: colors.accent, width: 2, dashType: "dash" }
});
slide8.addText("【运行截图】", {
    x: 5.4, y: 3.0, w: 4.1, h: 0.5,
    fontSize: 16, fontFace: "微软雅黑", bold: true,
    color: colors.accent, align: "center"
});
slide8.addText("社区首页/活动列表\n界面截图", {
    x: 5.4, y: 3.5, w: 4.1, h: 0.8,
    fontSize: 12, fontFace: "微软雅黑",
    color: colors.text, align: "center"
});

// ===== 第9页：挑战与盲盒 =====
let slide9 = pres.addSlide();
slide9.addShape(pres.shapes.RECTANGLE, {
    x: 0, y: 0, w: 10, h: 1.2,
    fill: { color: colors.primary }
});
slide9.addText("核心功能四：游戏化激励", {
    x: 0.5, y: 0.3, w: 9, h: 0.7,
    fontSize: 32, fontFace: "微软雅黑", bold: true,
    color: colors.white
});
// 左侧：挑战赛系统
slide9.addShape(pres.shapes.ROUNDED_RECTANGLE, {
    x: 0.5, y: 1.5, w: 3.0, h: 3.8,
    fill: { color: "FFF3E0" },
    rectRadius: 0.1
});
slide9.addText("挑战赛系统", {
    x: 0.7, y: 1.7, w: 2.6, h: 0.5,
    fontSize: 16, fontFace: "微软雅黑", bold: true,
    color: colors.orange
});
slide9.addText([
    { text: "个人挑战赛", options: { bold: true, breakLine: true } },
    { text: "测试垃圾分类知识", options: { breakLine: true } },
    { text: "社区PK赛", options: { bold: true, breakLine: true } },
    { text: "邻里间竞技互动", options: { breakLine: true } },
    { text: "积分排名", options: { bold: true, breakLine: true } },
    { text: "实时排行榜更新", options: { breakLine: true } }
], {
    x: 0.7, y: 2.3, w: 2.6, h: 2.6,
    fontSize: 12, fontFace: "微软雅黑",
    color: colors.text
});
// 中间：截图占位区
slide9.addShape(pres.shapes.ROUNDED_RECTANGLE, {
    x: 3.7, y: 1.5, w: 3.2, h: 3.8,
    fill: { color: "F3E5F5" },
    rectRadius: 0.1,
    line: { color: "9C27B0", width: 2, dashType: "dash" }
});
slide9.addText("【运行截图】", {
    x: 3.7, y: 3.0, w: 3.2, h: 0.5,
    fontSize: 16, fontFace: "微软雅黑", bold: true,
    color: "9C27B0", align: "center"
});
slide9.addText("挑战赛/盲盒\n游戏界面截图", {
    x: 3.7, y: 3.5, w: 3.2, h: 0.8,
    fontSize: 12, fontFace: "微软雅黑",
    color: colors.text, align: "center"
});
// 右侧：垃圾盲盒
slide9.addShape(pres.shapes.ROUNDED_RECTANGLE, {
    x: 7.1, y: 1.5, w: 2.4, h: 3.8,
    fill: { color: "E8F5E9" },
    rectRadius: 0.1
});
slide9.addText("垃圾盲盒", {
    x: 7.3, y: 1.7, w: 2.0, h: 0.5,
    fontSize: 16, fontFace: "微软雅黑", bold: true,
    color: colors.accent
});
slide9.addText([
    { text: "趣味答题游戏", options: { bold: true, breakLine: true } },
    { text: "随机题目盲盒", options: { breakLine: true } },
    { text: "徽章收集", options: { bold: true, breakLine: true } },
    { text: "成就系统激励", options: { breakLine: true } },
    { text: "错题本", options: { bold: true, breakLine: true } },
    { text: "针对性学习提升", options: { breakLine: true } }
], {
    x: 7.3, y: 2.3, w: 2.0, h: 2.6,
    fontSize: 12, fontFace: "微软雅黑",
    color: colors.text
});

// ===== 第10页：虚拟钱包与积分 =====
let slide10 = pres.addSlide();
slide10.addShape(pres.shapes.RECTANGLE, {
    x: 0, y: 0, w: 10, h: 1.2,
    fill: { color: colors.primary }
});
slide10.addText("核心功能五：虚拟经济系统", {
    x: 0.5, y: 0.3, w: 9, h: 0.7,
    fontSize: 32, fontFace: "微软雅黑", bold: true,
    color: colors.white
});
// 左侧：环保币钱包
slide10.addShape(pres.shapes.ROUNDED_RECTANGLE, {
    x: 0.5, y: 1.5, w: 3.0, h: 3.8,
    fill: { color: "E8F5E9" },
    rectRadius: 0.1
});
slide10.addText("环保币钱包", {
    x: 0.7, y: 1.7, w: 2.6, h: 0.5,
    fontSize: 16, fontFace: "微软雅黑", bold: true,
    color: colors.accent
});
slide10.addText([
    { text: "签到奖励", options: { breakLine: true, bullet: true } },
    { text: "分类识别奖励", options: { breakLine: true, bullet: true } },
    { text: "挑战胜利奖励", options: { breakLine: true, bullet: true } },
    { text: "活动参与奖励", options: { breakLine: true, bullet: true } },
    { text: "交易记录查询", options: { breakLine: true, bullet: true } }
], {
    x: 0.7, y: 2.3, w: 2.6, h: 2.6,
    fontSize: 12, fontFace: "微软雅黑",
    color: colors.text
});
// 中间：截图占位区
slide10.addShape(pres.shapes.ROUNDED_RECTANGLE, {
    x: 3.7, y: 1.5, w: 3.2, h: 3.8,
    fill: { color: "E3F2FD" },
    rectRadius: 0.1,
    line: { color: colors.blue, width: 2, dashType: "dash" }
});
slide10.addText("【运行截图】", {
    x: 3.7, y: 3.0, w: 3.2, h: 0.5,
    fontSize: 16, fontFace: "微软雅黑", bold: true,
    color: colors.blue, align: "center"
});
slide10.addText("钱包/商城\n界面截图", {
    x: 3.7, y: 3.5, w: 3.2, h: 0.8,
    fontSize: 12, fontFace: "微软雅黑",
    color: colors.text, align: "center"
});
// 右侧：绿色商城
slide10.addShape(pres.shapes.ROUNDED_RECTANGLE, {
    x: 7.1, y: 1.5, w: 2.4, h: 3.8,
    fill: { color: "FFF3E0" },
    rectRadius: 0.1
});
slide10.addText("绿色商城", {
    x: 7.3, y: 1.7, w: 2.0, h: 0.5,
    fontSize: 16, fontFace: "微软雅黑", bold: true,
    color: colors.orange
});
slide10.addText([
    { text: "环保商品兑换", options: { breakLine: true, bullet: true } },
    { text: "竹制品/可降解", options: { breakLine: true, bullet: true } },
    { text: "太阳能产品", options: { breakLine: true, bullet: true } },
    { text: "有机棉产品", options: { breakLine: true, bullet: true } },
    { text: "虚拟商品兑换", options: { breakLine: true, bullet: true } }
], {
    x: 7.3, y: 2.3, w: 2.0, h: 2.6,
    fontSize: 12, fontFace: "微软雅黑",
    color: colors.text
});

// ===== 第11页：升级改造 =====
let slide11 = pres.addSlide();
slide11.addShape(pres.shapes.RECTANGLE, {
    x: 0, y: 0, w: 10, h: 1.2,
    fill: { color: colors.primary }
});
slide11.addText("核心功能六：升级改造工坊", {
    x: 0.5, y: 0.3, w: 9, h: 0.7,
    fontSize: 32, fontFace: "微软雅黑", bold: true,
    color: colors.white
});
// 左侧：功能特色
slide11.addShape(pres.shapes.ROUNDED_RECTANGLE, {
    x: 0.5, y: 1.5, w: 3.0, h: 3.8,
    fill: { color: colors.light },
    rectRadius: 0.1
});
slide11.addText("功能特色", {
    x: 0.7, y: 1.7, w: 2.6, h: 0.5,
    fontSize: 16, fontFace: "微软雅黑", bold: true,
    color: colors.primary
});
slide11.addText([
    { text: "废旧物品改造教程", options: { breakLine: true, bullet: true } },
    { text: "DIY项目分享平台", options: { breakLine: true, bullet: true } },
    { text: "碳减排量估算", options: { breakLine: true, bullet: true } },
    { text: "点赞收藏互动", options: { breakLine: true, bullet: true } },
    { text: "管理员审核机制", options: { breakLine: true, bullet: true } }
], {
    x: 0.7, y: 2.3, w: 2.6, h: 2.6,
    fontSize: 12, fontFace: "微软雅黑",
    color: colors.text
});
// 中间：截图占位区
slide11.addShape(pres.shapes.ROUNDED_RECTANGLE, {
    x: 3.7, y: 1.5, w: 3.2, h: 3.8,
    fill: { color: "F3E5F5" },
    rectRadius: 0.1,
    line: { color: "9C27B0", width: 2, dashType: "dash" }
});
slide11.addText("【运行截图】", {
    x: 3.7, y: 3.0, w: 3.2, h: 0.5,
    fontSize: 16, fontFace: "微软雅黑", bold: true,
    color: "9C27B0", align: "center"
});
slide11.addText("改造工坊\n项目展示界面", {
    x: 3.7, y: 3.5, w: 3.2, h: 0.8,
    fontSize: 12, fontFace: "微软雅黑",
    color: colors.text, align: "center"
});
// 右侧：项目分类
slide11.addShape(pres.shapes.ROUNDED_RECTANGLE, {
    x: 7.1, y: 1.5, w: 2.4, h: 3.8,
    fill: { color: "E8F5E9" },
    rectRadius: 0.1
});
slide11.addText("项目分类", {
    x: 7.3, y: 1.7, w: 2.0, h: 0.5,
    fontSize: 16, fontFace: "微软雅黑", bold: true,
    color: colors.accent
});
slide11.addText("纸艺创作\n塑料瓶改造\n旧衣物改造\n家居装饰\n儿童手工", {
    x: 7.3, y: 2.4, w: 2.0, h: 2.5,
    fontSize: 12, fontFace: "微软雅黑",
    color: colors.text, align: "center"
});

// ===== 第12页：碳足迹 =====
let slide12 = pres.addSlide();
slide12.addShape(pres.shapes.RECTANGLE, {
    x: 0, y: 0, w: 10, h: 1.2,
    fill: { color: colors.primary }
});
slide12.addText("核心功能七：碳足迹追踪", {
    x: 0.5, y: 0.3, w: 9, h: 0.7,
    fontSize: 32, fontFace: "微软雅黑", bold: true,
    color: colors.white
});
// 左侧：功能特点
slide12.addShape(pres.shapes.ROUNDED_RECTANGLE, {
    x: 0.5, y: 1.5, w: 3.0, h: 3.8,
    fill: { color: colors.light },
    rectRadius: 0.1
});
slide12.addText("功能特点", {
    x: 0.7, y: 1.7, w: 2.6, h: 0.5,
    fontSize: 16, fontFace: "微软雅黑", bold: true,
    color: colors.primary
});
slide12.addText([
    { text: "个人碳减排统计", options: { breakLine: true, bullet: true } },
    { text: "垃圾分类减碳计算", options: { breakLine: true, bullet: true } },
    { text: "可视化数据展示", options: { breakLine: true, bullet: true } },
    { text: "社区碳减排排名", options: { breakLine: true, bullet: true } },
    { text: "减碳成就徽章", options: { breakLine: true, bullet: true } }
], {
    x: 0.7, y: 2.3, w: 2.6, h: 2.6,
    fontSize: 12, fontFace: "微软雅黑",
    color: colors.text
});
// 中间：截图占位区
slide12.addShape(pres.shapes.ROUNDED_RECTANGLE, {
    x: 3.7, y: 1.5, w: 3.2, h: 3.8,
    fill: { color: "E8F5E9" },
    rectRadius: 0.1,
    line: { color: colors.accent, width: 2, dashType: "dash" }
});
slide12.addText("【运行截图】", {
    x: 3.7, y: 3.0, w: 3.2, h: 0.5,
    fontSize: 16, fontFace: "微软雅黑", bold: true,
    color: colors.accent, align: "center"
});
slide12.addText("碳足迹统计\n数据可视化界面", {
    x: 3.7, y: 3.5, w: 3.2, h: 0.8,
    fontSize: 12, fontFace: "微软雅黑",
    color: colors.text, align: "center"
});
// 右侧：减碳场景
slide12.addShape(pres.shapes.ROUNDED_RECTANGLE, {
    x: 7.1, y: 1.5, w: 2.4, h: 3.8,
    fill: { color: "FFF3E0" },
    rectRadius: 0.1
});
slide12.addText("减碳场景", {
    x: 7.3, y: 1.7, w: 2.0, h: 0.5,
    fontSize: 16, fontFace: "微软雅黑", bold: true,
    color: colors.orange
});
slide12.addText("可回收物分类\n厨余垃圾堆肥\n废旧物品改造\n绿色商品购买\n环保活动参与", {
    x: 7.3, y: 2.4, w: 2.0, h: 2.5,
    fontSize: 12, fontFace: "微软雅黑",
    color: colors.text, align: "center"
});

// ===== 第13页：科普知识 =====
let slide13 = pres.addSlide();
slide13.addShape(pres.shapes.RECTANGLE, {
    x: 0, y: 0, w: 10, h: 1.2,
    fill: { color: colors.primary }
});
slide13.addText("核心功能八：科普知识库", {
    x: 0.5, y: 0.3, w: 9, h: 0.7,
    fontSize: 32, fontFace: "微软雅黑", bold: true,
    color: colors.white
});
// 左侧：知识分类
const scienceFeatures = [
    { title: "分类知识", desc: "垃圾分类标准\n投放指南\n处理方式" },
    { title: "政策法规", desc: "国家政策解读\n地方条例\n最新动态" },
    { title: "环保科普", desc: "环境保护知识\n减碳技巧\n绿色生活" },
    { title: "每日推送", desc: "个性化推荐\n热点话题\n知识问答" }
];
scienceFeatures.forEach((f, i) => {
    let x = 0.5 + (i % 2) * 2.4;
    let y = 1.5 + Math.floor(i / 2) * 1.9;
    slide13.addShape(pres.shapes.ROUNDED_RECTANGLE, {
        x: x, y: y, w: 2.2, h: 1.7,
        fill: { color: colors.light },
        rectRadius: 0.1
    });
    slide13.addText(f.title, {
        x: x + 0.1, y: y + 0.15, w: 2.0, h: 0.35,
        fontSize: 14, fontFace: "微软雅黑", bold: true,
        color: colors.primary
    });
    slide13.addText(f.desc, {
        x: x + 0.1, y: y + 0.55, w: 2.0, h: 1,
        fontSize: 10, fontFace: "微软雅黑",
        color: colors.text
    });
});
// 右侧：截图占位区
slide13.addShape(pres.shapes.ROUNDED_RECTANGLE, {
    x: 5.4, y: 1.5, w: 4.1, h: 3.8,
    fill: { color: "E3F2FD" },
    rectRadius: 0.1,
    line: { color: colors.blue, width: 2, dashType: "dash" }
});
slide13.addText("【运行截图】", {
    x: 5.4, y: 3.0, w: 4.1, h: 0.5,
    fontSize: 16, fontFace: "微软雅黑", bold: true,
    color: colors.blue, align: "center"
});
slide13.addText("科普知识库\n文章/问答界面截图", {
    x: 5.4, y: 3.5, w: 4.1, h: 0.8,
    fontSize: 12, fontFace: "微软雅黑",
    color: colors.text, align: "center"
});

// ===== 第14页：创新亮点 =====
let slide14 = pres.addSlide();
slide14.addShape(pres.shapes.RECTANGLE, {
    x: 0, y: 0, w: 10, h: 1.2,
    fill: { color: colors.primary }
});
slide14.addText("创新亮点", {
    x: 0.5, y: 0.3, w: 9, h: 0.7,
    fontSize: 32, fontFace: "微软雅黑", bold: true,
    color: colors.white
});
const innovations = [
    { num: "01", title: "多模态AI融合", desc: "图像识别+语音交互+自然语言处理，提供全方位智能服务" },
    { num: "02", title: "游戏化激励机制", desc: "挑战赛+盲盒+徽章+积分，提升用户粘性和参与度" },
    { num: "03", title: "社区共治模式", desc: "多角色权限体系，构建政府-社区-居民协同治理生态" },
    { num: "04", title: "碳足迹可视化", desc: "将环保行为转化为可量化的碳减排数据，增强成就感" },
    { num: "05", title: "闭环经济设计", desc: "分类-积分-兑换-改造，形成完整的绿色生活闭环" }
];
innovations.forEach((item, i) => {
    let y = 1.4 + i * 0.8;
    slide14.addShape(pres.shapes.OVAL, {
        x: 0.5, y: y + 0.1, w: 0.5, h: 0.5,
        fill: { color: colors.accent }
    });
    slide14.addText(item.num, {
        x: 0.5, y: y + 0.15, w: 0.5, h: 0.4,
        fontSize: 12, fontFace: "微软雅黑", bold: true,
        color: colors.white, align: "center"
    });
    slide14.addText(item.title, {
        x: 1.2, y: y, w: 2.5, h: 0.4,
        fontSize: 16, fontFace: "微软雅黑", bold: true,
        color: colors.primary
    });
    slide14.addText(item.desc, {
        x: 1.2, y: y + 0.4, w: 8, h: 0.4,
        fontSize: 13, fontFace: "微软雅黑",
        color: colors.text
    });
});

// ===== 第15页：延展设计 =====
let slide15 = pres.addSlide();
slide15.addShape(pres.shapes.RECTANGLE, {
    x: 0, y: 0, w: 10, h: 1.2,
    fill: { color: colors.primary }
});
slide15.addText("延展设计与未来规划", {
    x: 0.5, y: 0.3, w: 9, h: 0.7,
    fontSize: 32, fontFace: "微软雅黑", bold: true,
    color: colors.white
});
slide15.addShape(pres.shapes.LINE, {
    x: 1, y: 2.5, w: 8, h: 0,
    line: { color: colors.secondary, width: 3 }
});
const plans = [
    { phase: "近期", content: "小程序版本开发\n扩大用户覆盖面\n优化AI识别精度", x: 1.5 },
    { phase: "中期", content: "智能硬件对接\n智能垃圾桶联动\nIoT设备接入", x: 4 },
    { phase: "远期", content: "城市级部署\n数据可视化平台\n碳交易接口", x: 6.5 }
];
plans.forEach((p) => {
    slide15.addShape(pres.shapes.OVAL, {
        x: p.x - 0.15, y: 2.35, w: 0.3, h: 0.3,
        fill: { color: colors.accent }
    });
    slide15.addText(p.phase, {
        x: p.x - 0.5, y: 1.8, w: 1, h: 0.4,
        fontSize: 16, fontFace: "微软雅黑", bold: true,
        color: colors.primary, align: "center"
    });
    slide15.addText(p.content, {
        x: p.x - 0.8, y: 2.8, w: 1.6, h: 1.5,
        fontSize: 13, fontFace: "微软雅黑",
        color: colors.text, align: "center"
    });
});

// ===== 第16页：工作量统计 =====
let slide16 = pres.addSlide();
slide16.addShape(pres.shapes.RECTANGLE, {
    x: 0, y: 0, w: 10, h: 1.2,
    fill: { color: colors.primary }
});
slide16.addText("工作量统计", {
    x: 0.5, y: 0.3, w: 9, h: 0.7,
    fontSize: 32, fontFace: "微软雅黑", bold: true,
    color: colors.white
});
const stats = [
    { num: "50+", label: "后端接口", desc: "RESTful API" },
    { num: "30+", label: "前端页面", desc: "Vue组件" },
    { num: "40+", label: "数据表", desc: "MySQL表" },
    { num: "8", label: "核心模块", desc: "功能模块" },
    { num: "3", label: "用户角色", desc: "权限体系" },
    { num: "20+", label: "游戏功能", desc: "挑战/盲盒" }
];
stats.forEach((s, i) => {
    let col = i % 3;
    let row = Math.floor(i / 3);
    let x = 0.5 + col * 3.1;
    let y = 1.5 + row * 2;
    slide16.addShape(pres.shapes.ROUNDED_RECTANGLE, {
        x: x, y: y, w: 2.9, h: 1.8,
        fill: { color: colors.light },
        rectRadius: 0.1
    });
    slide16.addText(s.num, {
        x: x, y: y + 0.2, w: 2.9, h: 0.7,
        fontSize: 32, fontFace: "微软雅黑", bold: true,
        color: colors.accent, align: "center"
    });
    slide16.addText(s.label, {
        x: x, y: y + 0.9, w: 2.9, h: 0.4,
        fontSize: 15, fontFace: "微软雅黑", bold: true,
        color: colors.primary, align: "center"
    });
    slide16.addText(s.desc, {
        x: x, y: y + 1.3, w: 2.9, h: 0.4,
        fontSize: 11, fontFace: "微软雅黑",
        color: colors.text, align: "center"
    });
});

// ===== 第17页：技术亮点 =====
let slide17 = pres.addSlide();
slide17.addShape(pres.shapes.RECTANGLE, {
    x: 0, y: 0, w: 10, h: 1.2,
    fill: { color: colors.primary }
});
slide17.addText("技术实现亮点", {
    x: 0.5, y: 0.3, w: 9, h: 0.7,
    fontSize: 32, fontFace: "微软雅黑", bold: true,
    color: colors.white
});
const techHighlights = [
    { title: "Spring AI集成", desc: "无缝对接阿里云百炼大模型，实现智能识别与对话" },
    { title: "JWT认证体系", desc: "基于Token的多角色权限控制，保障系统安全" },
    { title: "Redis缓存", desc: "热点数据缓存，提升系统响应速度" },
    { title: "响应式前端", desc: "Vue3+Element Plus，适配PC和移动端" }
];
techHighlights.forEach((t, i) => {
    let y = 1.5 + i * 0.95;
    slide17.addShape(pres.shapes.ROUNDED_RECTANGLE, {
        x: 0.5, y: y, w: 9, h: 0.85,
        fill: { color: colors.light },
        rectRadius: 0.05
    });
    slide17.addText(t.title, {
        x: 0.7, y: y + 0.15, w: 2.5, h: 0.5,
        fontSize: 16, fontFace: "微软雅黑", bold: true,
        color: colors.primary
    });
    slide17.addText(t.desc, {
        x: 3.3, y: y + 0.2, w: 6, h: 0.5,
        fontSize: 13, fontFace: "微软雅黑",
        color: colors.text
    });
});

// ===== 第18页：总结 =====
let slide18 = pres.addSlide();
slide18.addShape(pres.shapes.RECTANGLE, {
    x: 0, y: 0, w: 10, h: 5.625,
    fill: { color: colors.primary }
});
slide18.addShape(pres.shapes.OVAL, {
    x: 8, y: -1, w: 3, h: 3,
    fill: { color: colors.secondary, transparency: 20 }
});
slide18.addShape(pres.shapes.OVAL, {
    x: -1, y: 3.5, w: 2.5, h: 2.5,
    fill: { color: colors.accent, transparency: 15 }
});
slide18.addText("项目总结", {
    x: 0.5, y: 0.8, w: 9, h: 0.8,
    fontSize: 40, fontFace: "微软雅黑", bold: true,
    color: colors.white, align: "center"
});
slide18.addText("绿源智分社区通过AI技术与社区治理的深度融合，", {
    x: 0.5, y: 1.8, w: 9, h: 0.5,
    fontSize: 18, fontFace: "微软雅黑",
    color: colors.secondary, align: "center"
});
slide18.addText("构建了「智能+游戏+社区」三位一体的垃圾分类新模式", {
    x: 0.5, y: 2.4, w: 9, h: 0.5,
    fontSize: 18, fontFace: "微软雅黑",
    color: colors.secondary, align: "center"
});
slide18.addText("让垃圾分类从「要我分」变成「我要分」", {
    x: 0.5, y: 3.0, w: 9, h: 0.5,
    fontSize: 20, fontFace: "微软雅黑", bold: true,
    color: colors.white, align: "center"
});
slide18.addText("助力碳中和目标，共建绿色美好家园", {
    x: 0.5, y: 4.0, w: 9, h: 0.6,
    fontSize: 22, fontFace: "微软雅黑", bold: true,
    color: colors.white, align: "center"
});

// 保存文件
pres.writeFile({ fileName: "绿源智分社区-作品展示-v4.pptx" })
    .then(() => {
        console.log("PPT生成成功！");
    })
    .catch((err) => {
        console.error("生成失败:", err);
    });
