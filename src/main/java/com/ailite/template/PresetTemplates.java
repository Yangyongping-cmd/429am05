package com.ailite.template;

import java.util.ArrayList;
import java.util.List;

/**
 * 预设模板集合
 * 包含常用的文本模板
 */
public class PresetTemplates {
    
    /**
     * 获取所有预设模板
     */
    public static List<Template> getAllPresets() {
        List<Template> templates = new ArrayList<>();
        
        templates.add(createBusinessEmailTemplate());
        templates.add(createMeetingMinutesTemplate());
        templates.add(createWorkReportTemplate());
        templates.add(createLeaveApplicationTemplate());
        templates.add(createMeetingInvitationTemplate());
        templates.add(createNewsArticleTemplate());
        templates.add(createSocialMediaTemplate());
        templates.add(createProductDescriptionTemplate());
        templates.add(createProjectProposalTemplate());
        templates.add(createThankYouNoteTemplate());
        templates.add(createApologyLetterTemplate());
        templates.add(createInterviewThankYouTemplate());
        
        return templates;
    }
    
    // ===== 商务邮件模板 =====
    private static Template createBusinessEmailTemplate() {
        Template template = new Template(
            "business_email",
            "商务邮件",
            "尊敬的{{收件人:收件人姓名/职位，\n\n" +
            "您好！\n\n" +
            "{{正文:邮件正文内容\n\n" +
            "如有任何问题，请随时联系我。\n\n" +
            "此致\n" +
            "敬礼\n\n" +
            "{{发件人:您的姓名}}\n" +
            "{{日期:发送日期}}"
        );
        template.setCategory(Category.BUSINESS);
        template.setDescription("标准商务邮件格式，适用于日常工作沟通");
        template.setIcon("📧");
        template.extractVariables();
        return template;
    }
    
    // ===== 会议纪要模板 =====
    private static Template createMeetingMinutesTemplate() {
        Template template = new Template(
            "meeting_minutes",
            "会议纪要",
            "=== {{会议名称:会议名称}}\n\n" +
            "**会议时间：** {{会议时间:例如：2024年1月1日 10:00-11:00}}\n" +
            "**会议地点：** {{会议地点:线上/线下地点}}\n" +
            "**参会人员：** {{参会人员:参会人员名单}}\n" +
            "**记录人：** {{记录人:记录人姓名}}\n\n" +
            "---\n\n" +
            "**一、会议议题**\n" +
            "{{会议议题:本次会议的主要议题}}\n\n" +
            "**二、会议内容**\n" +
            "{{会议内容:会议讨论的详细内容}}\n\n" +
            "**三、决议事项**\n" +
            "{{决议事项:会议达成的决议}}\n\n" +
            "**四、待办事项**\n" +
            "{{待办事项:需要跟进的事项}}"
        );
        template.setCategory(Category.BUSINESS);
        template.setDescription("会议纪要标准格式，记录会议重要内容");
        template.setIcon("📋");
        template.extractVariables();
        return template;
    }
    
    // ===== 工作报告模板 =====
    private static Template createWorkReportTemplate() {
        Template template = new Template(
            "work_report",
            "工作报告",
            "# {{报告标题:例如：周工作报告/月度报告}}\n\n" +
            "**报告人：** {{报告人:您的姓名}}\n" +
            "**报告日期：** {{报告日期:报告日期}}\n" +
            "**报告周期：** {{报告周期:例如：2024年第X周/X月}}\n\n" +
            "---\n\n" +
            "## 一、工作完成情况\n\n" +
            "{{已完成工作:本周/本月已完成的工作}}\n\n" +
            "## 二、进行中工作\n\n" +
            "{{进行中工作:正在进行的工作}}\n\n" +
            "## 三、问题与困难\n\n" +
            "{{问题与困难:遇到的问题和困难}}\n\n" +
            "## 四、下一步计划\n\n" +
            "{{下一步计划:接下来的工作计划}}"
        );
        template.setCategory(Category.BUSINESS);
        template.setDescription("工作报告模板，用于汇报工作进展");
        template.setIcon("📊");
        template.extractVariables();
        return template;
    }
    
    // ===== 请假申请模板 =====
    private static Template createLeaveApplicationTemplate() {
        Template template = new Template(
            "leave_application",
            "请假申请",
            "{{领导称呼:例如：张经理}}\n\n" +
            "您好！\n\n" +
            "由于{{请假原因:请假的具体原因}}\n\n" +
            "特此申请于{{请假开始日期:开始日期}}至{{请假结束日期:结束日期}}请假{{请假天数:天数}}天，请予以批准。\n\n" +
            "请假期间工作交接安排：{{工作交接:工作交接安排}}\n\n" +
            "感谢您的理解与支持！\n\n" +
            "申请人：{{申请人:您的姓名}}\n" +
            "日期：{{申请日期:申请日期}}"
        );
        template.setCategory(Category.BUSINESS);
        template.setDescription("请假申请模板，用于申请各类假期");
        template.setIcon("🏖️");
        template.extractVariables();
        return template;
    }
    
    // ===== 会议邀请模板 =====
    private static Template createMeetingInvitationTemplate() {
        Template template = new Template(
            "meeting_invitation",
            "会议邀请",
            "**{{会议主题:会议主题}}**\n\n" +
            "尊敬的{{收件人:收件人}}：\n\n" +
            "诚邀您参加{{会议名称:会议名称}}\n\n" +
            "📅 **时间：** {{会议时间:例如：2024年1月1日 10:00}}\n" +
            "📍 **地点：** {{会议地点:线上/线下地点}}\n" +
            "👥 **参会人员：** {{参会人员:参会人员名单}}\n\n" +
            "**会议议程：**\n" +
            "{{会议议程:会议议程}}\n\n" +
            "**请于{{回复截止日期:回复截止日期}}前确认是否参加。\n\n" +
            "如有任何问题，请随时联系{{联系人:联系人姓名}}。\n\n" +
            "此致\n" +
            "{{发件人:发件人姓名}}"
        );
        template.setCategory(Category.BUSINESS);
        template.setDescription("会议邀请模板，用于发送会议通知");
        template.setIcon("📅");
        template.extractVariables();
        return template;
    }
    
    // ===== 新闻稿件模板 =====
    private static Template createNewsArticleTemplate() {
        Template template = new Template(
            "news_article",
            "新闻稿件",
            "# {{新闻标题:新闻标题}}\n\n" +
            "{{导语:简要概括新闻内容的一句话\n\n" +
            "{{正文第一段:详细描述事件背景}}\n\n" +
            "{{正文第二段:事件详细信息}}\n\n" +
            "{{正文第三段:补充信息}}\n\n" +
            "---\n\n" +
            "**相关信息：**\n" +
            "- 发布时间：{{发布时间:发布时间}}\n" +
            "- 来源：{{来源:信息来源}}\n" +
            "- 编辑：{{编辑:编辑姓名}}"
        );
        template.setCategory(Category.CONTENT);
        template.setDescription("新闻稿件标准格式");
        template.setIcon("📰");
        template.extractVariables();
        return template;
    }
    
    // ===== 社交媒体文案模板 =====
    private static Template createSocialMediaTemplate() {
        Template template = new Template(
            "social_media",
            "社交媒体文案",
            "🎉 {{标题:吸引眼球的标题}}\n\n" +
            "{{正文内容:文案主要内容}}\n\n" +
            "{{互动内容:引导用户互动的内容}}\n\n" +
            "#{{标签1:相关标签}} #{{标签2:相关标签}} #{{标签3?可选标签}}\n\n" +
            "{{行动号召:例如：点击链接了解更多}}"
        );
        template.setCategory(Category.CONTENT);
        template.setDescription("社交媒体文案模板，适用于微博、朋友圈等");
        template.setIcon("💬");
        template.extractVariables();
        return template;
    }
    
    // ===== 产品描述模板 =====
    private static Template createProductDescriptionTemplate() {
        Template template = new Template(
            "product_description",
            "产品描述",
            "# {{产品名称:产品名称}}\n\n" +
            "## 产品亮点\n\n" +
            "{{产品亮点:产品的核心卖点}}\n\n" +
            "## 产品介绍\n\n" +
            "{{产品介绍:详细产品介绍}}\n\n" +
            "## 产品规格\n\n" +
            "{{产品规格:产品规格参数}}\n\n" +
            "## 适用人群\n\n" +
            "{{适用人群:目标用户群体}}\n\n" +
            "## 产品优势\n\n" +
            "{{产品优势:产品的独特优势}}"
        );
        template.setCategory(Category.CONTENT);
        template.setDescription("产品描述模板，用于商品介绍");
        template.setIcon("🛍️");
        template.extractVariables();
        return template;
    }
    
    // ===== 项目提案模板 =====
    private static Template createProjectProposalTemplate() {
        Template template = new Template(
            "project_proposal",
            "项目提案",
            "# {{项目名称:项目名称}}\n\n" +
            "## 一、项目背景\n\n" +
            "{{项目背景:项目背景和需求}}\n\n" +
            "## 二、项目目标\n\n" +
            "{{项目目标:项目要达成的目标}}\n\n" +
            "## 三、项目范围\n\n" +
            "{{项目范围:项目包含的内容}}\n\n" +
            "## 四、实施方案\n\n" +
            "{{实施方案:具体实施计划}}\n\n" +
            "## 五、时间计划\n\n" +
            "{{时间计划:项目时间安排}}\n\n" +
            "## 六、资源需求\n\n" +
            "{{资源需求:需要的资源支持}}"
        );
        template.setCategory(Category.BUSINESS);
        template.setDescription("项目提案模板，用于申请项目立项");
        template.setIcon("📁");
        template.extractVariables();
        return template;
    }
    
    // ===== 感谢信模板 =====
    private static Template createThankYouNoteTemplate() {
        Template template = new Template(
            "thank_you_note",
            "感谢信",
            "亲爱的{{收信人:收信人姓名}}：\n\n" +
            "您好！\n\n" +
            "非常感谢您{{感谢原因:感谢的具体原因}}\n\n" +
            "{{具体感谢内容:详细的感谢内容}}\n\n" +
            "再次感谢您的{{再次感谢:例如：帮助与支持}}！\n\n" +
            "此致\n" +
            "敬礼\n\n" +
            "{{发信人:您的姓名}}\n" +
            "{{日期:日期}}"
        );
        template.setCategory(Category.PERSONAL);
        template.setDescription("感谢信模板，表达感谢之情");
        template.setIcon("💝");
        template.extractVariables();
        return template;
    }
    
    // ===== 道歉信模板 =====
    private static Template createApologyLetterTemplate() {
        Template template = new Template(
            "apology_letter",
            "道歉信",
            "尊敬的{{收信人:收信人姓名}}：\n\n" +
            "您好！\n\n" +
            "对于{{道歉原因:道歉的原因}}\n\n" +
            "我深感抱歉，这是我的责任，我{{具体道歉:具体的道歉内容}}\n\n" +
            "为了弥补这个问题，我将{{补救措施:采取的补救措施}}\n\n" +
            "再次向您表示诚挚的歉意，希望能够得到您的谅解。\n\n" +
            "{{发信人:您的姓名}}\n" +
            "{{日期:日期}}"
        );
        template.setCategory(Category.PERSONAL);
        template.setDescription("道歉信模板，用于表达歉意");
        template.setIcon("🙏");
        template.extractVariables();
        return template;
    }
    
    // ===== 面试感谢信模板 =====
    private static Template createInterviewThankYouTemplate() {
        Template template = new Template(
            "interview_thankyou",
            "面试感谢信",
            "尊敬的{{面试官姓名:面试官姓名/职位}}：\n\n" +
            "您好！\n\n" +
            "非常感谢您今天抽出宝贵的时间与我进行{{公司名称:公司名称}}{{职位名称:职位名称}}的面试。\n\n" +
            "{{面试感受:对面试的感受和收获}}\n\n" +
            "{{补充说明:如果有需要补充说明的内容}}\n\n" +
            "再次感谢您的时间和耐心，期待能有机会加入贵团队。\n\n" +
            "此致\n" +
            "敬礼\n\n" +
            "{{您的姓名:您的姓名}}\n" +
            "{{联系电话:您的联系电话}}\n" +
            "{{日期:日期}}"
        );
        template.setCategory(Category.CAREER);
        template.setDescription("面试后感谢信模板");
        template.setIcon("🤝");
        template.extractVariables();
        return template;
    }
    
    /**
     * 模板分类
     */
    public static class Category {
        public static final String BUSINESS = "商务";
        public static final String CONTENT = "内容创作";
        public static final String PERSONAL = "个人";
        public static final String CAREER = "职场";
        
        public static String[] getAllCategories() {
            return new String[]{BUSINESS, CONTENT, PERSONAL, CAREER};
        }
    }
}
