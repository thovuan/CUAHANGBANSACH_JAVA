package com.cuahangbansach.cuahangbansach_java.Service;

import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.task.TaskExecutor;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.util.Map;

/**
 * Gửi mail thông báo ở luồng nền để trang web không phải chờ máy chủ mail.
 * Nội dung được dựng ngay trong request (vì còn cần dữ liệu từ database), chỉ bước gửi chạy nền.
 * Lỗi gửi mail chỉ ghi log, không làm hỏng thao tác của người dùng.
 */
@Service
public class BackgroundMailService {
    private static final Logger logger = LoggerFactory.getLogger(BackgroundMailService.class);

    @Autowired
    private JavaMailSender mailSender;

    @Autowired
    private TemplateEngine templateEngine;

    @Autowired
    @Qualifier("applicationTaskExecutor")
    private TaskExecutor taskExecutor;

    public void send(String to, String subject, String view, Map<String, Object> variables) {
        if (to == null || to.isBlank()) {
            logger.warn("Bỏ qua mail \"{}\": người nhận không có email", subject);
            return;
        }
        try {
            Context context = new Context();
            context.setVariables(variables);

            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(templateEngine.process(view, context), true);

            taskExecutor.execute(() -> deliver(message, subject));
        } catch (Exception ex) {
            logger.error("Không tạo được mail \"{}\"", subject, ex);
        }
    }

    private void deliver(MimeMessage message, String subject) {
        try {
            mailSender.send(message);
        } catch (Exception ex) {
            logger.error("Không gửi được mail \"{}\"", subject, ex);
        }
    }
}
