const { Document, Packer, Paragraph, TextRun, HeadingLevel, AlignmentType, BorderStyle, PageBreak } = require('docx');
const fs = require('fs');

// 创建答辩文档
const doc = new Document({
    styles: {
        default: {
            document: {
                run: {
                    font: "Microsoft YaHei",
                    size: 24  // 12pt
                }
            }
        },
        paragraphStyles: [
            {
                id: "Heading1",
                name: "Heading 1",
                basedOn: "Normal",
                next: "Normal",
                quickFormat: true,
                run: { size: 36, bold: true, font: "Microsoft YaHei", color: "2E7D32" },
                paragraph: { spacing: { before: 400, after: 200 }, outlineLevel: 0 }
            },
            {
                id: "Heading2",
                name: "Heading 2",
                basedOn: "Normal",
                next: "Normal",
                quickFormat: true,
                run: { size: 28, bold: true, font: "Microsoft YaHei", color: "4CAF50" },
                paragraph: { spacing: { before: 300, after: 150 }, outlineLevel: 1 }
            }
        ]
    },
    sections: [{
        properties: {
            page: {
                margin: { top: 1440, right: 1440, bottom: 1440, left: 1440 }
            }
        },
        children: [
            // 标题
            new Paragraph({
                heading: HeadingLevel.HEADING_1,
                alignment: AlignmentType.CENTER,
                children: [new TextRun("智能垃圾分类助手系统")]
            }),
            new Paragraph({
                heading: HeadingLevel.HEADING_2,
                alignment: AlignmentType.CENTER,
                children: [new TextRun("答辩文档")]
            }),
            new Paragraph({
                alignment: AlignmentType.CENTER,
                spacing: { after: 400 },
                children: [new TextRun({ text: "时长：约5分钟", italics: true, color: "666666" })]
            }),

            // 第1页：封面
            new Paragraph({
                heading: HeadingLevel.HEADING_1,
                children: [new TextRun("第1页：封面（30秒）")]
            }),
            new Paragraph({
                spacing: { after: 200 },
                children: [new TextRun('各位老师好！我今天答辩的项目是"绿源智分 - 智能垃圾分类助手系统"。这是一个结合AI技术和游戏化设计的垃圾分类解决方案，旨在通过科技手段提升居民的垃圾分类意识和参与度。')]
            }),

            // 第2页：项目概述
            new Paragraph({
                heading: HeadingLevel.HEADING_1,
                children: [new TextRun("第2页：项目概述（45秒）")]
            }),
            new Paragraph({
                spacing: { after: 200 },
                children: [new TextRun("在国家大力推行垃圾分类政策的背景下，我们发现了几个主要痛点：")]
            }),
            new Paragraph({
                spacing: { after: 100 },
                children: [new TextRun({ text: "首先，", bold: true }), new TextRun("垃圾分类政策全面推行，但不同地区的政策标准存在差异；")]
            }),
            new Paragraph({
                spacing: { after: 100 },
                children: [new TextRun({ text: "其次，", bold: true }), new TextRun("居民分类知识缺乏，传统的宣传方式效果有限；")]
            }),
            new Paragraph({
                spacing: { after: 100 },
                children: [new TextRun({ text: "第三，", bold: true }), new TextRun("传统分类方式效率低下，依赖人工识别容易出错；")]
            }),
            new Paragraph({
                spacing: { after: 100 },
                children: [new TextRun({ text: "最后，", bold: true }), new TextRun("社区互动性不足，居民参与积极性不高。")]
            }),
            new Paragraph({
                spacing: { after: 200 },
                children: [new TextRun("针对这些问题，我们提出了智能垃圾分类助手系统，通过AI图像识别实现智能分类、游戏化互动增强学习趣味性、社区积分体系激励持续参与，以及区域政策查询确保合规性。")]
            }),

            // 第3页：技术架构
            new Paragraph({
                heading: HeadingLevel.HEADING_1,
                children: [new TextRun("第3页：技术架构（30秒）")]
            }),
            new Paragraph({
                spacing: { after: 100 },
                children: [new TextRun("系统采用前后端分离架构：")]
            }),
            new Paragraph({
                spacing: { after: 100 },
                children: [new TextRun({ text: "前端", bold: true }), new TextRun("使用Vue 3 + Vite 5 + Element Plus，确保界面美观流畅；")]
            }),
            new Paragraph({
                spacing: { after: 100 },
                children: [new TextRun({ text: "后端", bold: true }), new TextRun("基于Spring Boot 3.2.5，使用Java 17，结合Spring Data JPA和MyBatis-Plus实现数据操作；")]
            }),
            new Paragraph({
                spacing: { after: 200 },
                children: [new TextRun({ text: "数据层", bold: true }), new TextRun("使用MySQL 8.0存储结构化数据，Redis 6.2提升系统性能。这种架构确保了系统的可扩展性和稳定性，能够支持未来的功能迭代和用户增长。")]
            }),

            // 第4页：核心功能概览
            new Paragraph({
                heading: HeadingLevel.HEADING_1,
                children: [new TextRun("第4页：核心功能概览（40秒）")]
            }),
            new Paragraph({
                spacing: { after: 100 },
                children: [new TextRun("我们的系统包含四个核心功能，分别对应解决四个主要痛点：")]
            }),
            new Paragraph({
                spacing: { after: 100 },
                children: [new TextRun({ text: "第一个功能", bold: true }), new TextRun("是AI智能识别，通过拍照识别垃圾种类，解决传统方式效率低下的问题；")]
            }),
            new Paragraph({
                spacing: { after: 100 },
                children: [new TextRun({ text: "第二个功能", bold: true }), new TextRun("是科普知识与游戏化，通过有趣的互动方式提升居民的分类知识；")]
            }),
            new Paragraph({
                spacing: { after: 100 },
                children: [new TextRun({ text: "第三个功能", bold: true }), new TextRun("是社区与积分系统，增强社区互动性，激发居民参与积极性；")]
            }),
            new Paragraph({
                spacing: { after: 200 },
                children: [new TextRun({ text: "第四个功能", bold: true }), new TextRun("是区域政策查询，帮助用户了解各地的垃圾分类政策和标准。")]
            }),

            // 第5页：AI智能识别
            new Paragraph({
                heading: HeadingLevel.HEADING_1,
                children: [new TextRun("第5页：核心功能 - AI智能识别（40秒）")]
            }),
            new Paragraph({
                spacing: { after: 100 },
                children: [new TextRun({ text: "对应痛点：传统方式效率低下", bold: true, color: "666666" })]
            }),
            new Paragraph({
                spacing: { after: 100 },
                children: [new TextRun("这个功能允许用户通过拍照上传垃圾图片，系统利用深度学习算法自动识别垃圾种类，准确率达到95%以上。同时，系统会自动分析并给出分类建议，帮助用户正确分类。")]
            }),
            new Paragraph({
                spacing: { after: 100 },
                children: [new TextRun("此外，系统还会保存用户的识别历史，形成个人分类档案，方便用户回顾和学习。支持批量识别和历史查询功能，进一步提高分类效率。")]
            }),
            new Paragraph({
                spacing: { after: 200 },
                children: [new TextRun({ text: "（指向截图）", italics: true, color: "666666" }), new TextRun("这里是AI识别功能的界面，用户只需点击拍照按钮，系统就能快速给出分类结果，大大提高了分类的准确性和便捷性。")]
            }),

            // 第6页：科普知识与游戏化
            new Paragraph({
                heading: HeadingLevel.HEADING_1,
                children: [new TextRun("第6页：核心功能 - 科普知识与游戏化（40秒）")]
            }),
            new Paragraph({
                spacing: { after: 100 },
                children: [new TextRun({ text: "对应痛点：居民分类知识缺乏", bold: true, color: "666666" })]
            }),
            new Paragraph({
                spacing: { after: 100 },
                children: [new TextRun("我们提供了丰富的垃圾分类科普文章和标准查询功能，帮助用户系统学习分类知识。同时，通过垃圾投掷小游戏、知识盲盒、挑战赛等游戏化方式，让学习变得更加有趣。")]
            }),
            new Paragraph({
                spacing: { after: 100 },
                children: [new TextRun("系统还设计了成就系统，用户完成任务可以获得徽章和奖励，激发持续学习的动力。")]
            }),
            new Paragraph({
                spacing: { after: 200 },
                children: [new TextRun({ text: "（指向截图）", italics: true, color: "666666" }), new TextRun("这是游戏功能的界面，通过寓教于乐的方式，让用户在轻松愉快的氛围中学习垃圾分类知识。")]
            }),

            // 第7页：社区与积分
            new Paragraph({
                heading: HeadingLevel.HEADING_1,
                children: [new TextRun("第7页：核心功能 - 社区与积分（40秒）")]
            }),
            new Paragraph({
                spacing: { after: 100 },
                children: [new TextRun({ text: "对应痛点：社区互动性不足", bold: true, color: "666666" })]
            }),
            new Paragraph({
                spacing: { after: 100 },
                children: [new TextRun("用户可以加入社区，查看社区公告和活动，及时获取社区动态。通过垃圾分类获得绿色积分，积分可以兑换奖励，形成正向激励。")]
            }),
            new Paragraph({
                spacing: { after: 100 },
                children: [new TextRun("社区排行榜功能激发了居民的竞争意识，大家可以看到自己在社区中的排名，进一步提高参与积极性。系统还提供了AI智能助手，随时解答用户的垃圾分类疑问。")]
            }),
            new Paragraph({
                spacing: { after: 200 },
                children: [new TextRun({ text: "（指向截图）", italics: true, color: "666666" }), new TextRun("这是社区功能的界面，用户可以查看社区公告、参与活动、查看积分排名，形成良好的社区互动氛围。")]
            }),

            // 第8页：区域政策
            new Paragraph({
                heading: HeadingLevel.HEADING_1,
                children: [new TextRun("第8页：核心功能 - 区域政策（40秒）")]
            }),
            new Paragraph({
                spacing: { after: 100 },
                children: [new TextRun({ text: "对应痛点：垃圾分类政策全面推行", bold: true, color: "666666" })]
            }),
            new Paragraph({
                spacing: { after: 100 },
                children: [new TextRun("由于不同地区的垃圾分类政策和标准存在差异，我们提供了地区垃圾分类政策查询功能，用户可以轻松了解当地的政策要求。")]
            }),
            new Paragraph({
                spacing: { after: 100 },
                children: [new TextRun("系统还支持区域分类标准差异与对比，帮助用户理解不同地区的分类差异。同时，政策更新通知与解读功能确保用户及时了解政策变化，政策合规性检查工具帮助用户确保分类行为符合当地要求。")]
            }),
            new Paragraph({
                spacing: { after: 200 },
                children: [new TextRun({ text: "（指向截图）", italics: true, color: "666666" }), new TextRun("这是区域政策功能的界面，用户可以查询各地政策、了解标准差异、接收政策更新通知。")]
            }),

            // 第9页：工作量与分工
            new Paragraph({
                heading: HeadingLevel.HEADING_1,
                children: [new TextRun("第9页：工作量与分工（45秒）")]
            }),
            new Paragraph({
                spacing: { after: 100 },
                children: [new TextRun("整个项目开发周期为X周，代码量约XXXX行，实现了8+个功能模块。")]
            }),
            new Paragraph({
                spacing: { after: 100 },
                children: [new TextRun("在项目中，我负责了：")]
            }),
            new Paragraph({
                spacing: { after: 100 },
                children: [new TextRun("• 前端界面开发：使用Vue 3 + Element Plus构建了美观流畅的用户界面；")]
            }),
            new Paragraph({
                spacing: { after: 100 },
                children: [new TextRun("• 后端API设计：基于Spring Boot实现了RESTful接口；")]
            }),
            new Paragraph({
                spacing: { after: 100 },
                children: [new TextRun("• 数据库设计：设计了MySQL表结构与关系；")]
            }),
            new Paragraph({
                spacing: { after: 100 },
                children: [new TextRun("• 核心功能开发：包括AI识别、游戏化、社区系统等；")]
            }),
            new Paragraph({
                spacing: { after: 200 },
                children: [new TextRun("• 系统测试与优化：确保功能稳定运行和性能良好。")]
            }),
            new Paragraph({
                spacing: { after: 200 },
                children: [new TextRun("通过这个项目，我不仅掌握了全栈开发技能，更深刻理解了如何将技术与实际需求相结合，为环保事业贡献力量。")]
            }),

            // 第10页：结束页
            new Paragraph({
                heading: HeadingLevel.HEADING_1,
                children: [new TextRun("第10页：结束页（30秒）")]
            }),
            new Paragraph({
                spacing: { after: 100 },
                children: [new TextRun("智能垃圾分类助手系统通过科技手段解决了传统垃圾分类的四大痛点，为居民提供了便捷、有趣、互动性强的分类工具。")]
            }),
            new Paragraph({
                spacing: { after: 100 },
                children: [new TextRun("未来我们计划进一步优化AI识别算法、增加更多游戏化玩法、拓展社区功能，让垃圾分类真正成为一种生活方式。")]
            }),
            new Paragraph({
                spacing: { after: 400 },
                children: [new TextRun("感谢各位老师的聆听，敬请批评指正！")]
            }),

            // 答辩技巧建议
            new Paragraph({
                heading: HeadingLevel.HEADING_1,
                children: [new TextRun("答辩技巧建议")]
            }),
            new Paragraph({
                spacing: { after: 100 },
                children: [new TextRun("1. 语速控制：保持适中语速，重点内容适当放慢")]
            }),
            new Paragraph({
                spacing: { after: 100 },
                children: [new TextRun("2. 肢体语言：合理使用手势，指向屏幕重点内容")]
            }),
            new Paragraph({
                spacing: { after: 100 },
                children: [new TextRun("3. 眼神交流：与评委保持眼神接触，展现自信")]
            }),
            new Paragraph({
                spacing: { after: 100 },
                children: [new TextRun("4. 时间管理：严格控制每个部分的时间，确保5分钟内完成")]
            }),
            new Paragraph({
                spacing: { after: 200 },
                children: [new TextRun("5. 应对问题：准备几个常见问题的回答，如技术难点、创新点等")]
            }),

            // 注意事项
            new Paragraph({
                heading: HeadingLevel.HEADING_1,
                children: [new TextRun("注意事项")]
            }),
            new Paragraph({
                spacing: { after: 100 },
                children: [new TextRun("• 提前熟悉PPT内容，确保讲解流畅")]
            }),
            new Paragraph({
                spacing: { after: 100 },
                children: [new TextRun("• 在讲解过程中，重点突出每个功能如何解决对应痛点")]
            }),
            new Paragraph({
                spacing: { after: 100 },
                children: [new TextRun("• 展示实际运行截图时，简要说明功能的使用流程")]
            }),
            new Paragraph({
                spacing: { after: 100 },
                children: [new TextRun("• 强调项目的创新点和实际应用价值")]
            }),
            new Paragraph({
                spacing: { after: 100 },
                children: [new TextRun("• 保持自信、从容的态度，展现专业素养")]
            })
        ]
    }]
});

// 生成文档
Packer.toBuffer(doc).then(buffer => {
    fs.writeFileSync("智能垃圾分类助手_答辩文档.docx", buffer);
    console.log("答辩文档生成成功！文件：智能垃圾分类助手_答辩文档.docx");
});
