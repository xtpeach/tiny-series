package com.xtpeach.tiny.file.module.mail.service;

import com.xtpeach.tiny.file.core.annotation.ApiLimit;
import com.xtpeach.tiny.file.module.mail.model.entity.MailConfig;
import com.xtpeach.tiny.file.module.mail.model.request.TestMailRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.function.Supplier;

@Service
@RequiredArgsConstructor
public class MailTestSendService {

    private final MailDeliveryService delivery;

    @ApiLimit(timeout = 60, maxCount = 10)
    public void testSend(TestMailRequest request, Supplier<MailConfig> config) {
        delivery.sendTestMail(config.get(), request.getRecipient(), request.getTemplateSubject(),
                request.getTemplateHtmlContent(), request.getTemplateTextContent());
    }

}