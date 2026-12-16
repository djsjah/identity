package com.identity.infrastructure.reporting.jasper;

import java.io.IOException;
import java.io.InputStream;

import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperCompileManager;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;

import com.identity.core.admin.report.verification.port.VerificationHistoryReportRenderer;

@Configuration(proxyBeanMethods = false)
@ConditionalOnProperty(
        prefix = "app.reporting",
        name = "provider",
        havingValue = "jasperreports"
)
public class JasperReportsConfiguration {
    @Bean
    public VerificationHistoryReportRenderer
    verificationHistoryReportRenderer(
            @Value("${app.reporting.jasper.verification-history-template}")
            Resource templateResource
    ) throws IOException, JRException {
        try (InputStream inputStream = templateResource.getInputStream()) {
            return new JasperVerificationHistoryReportRenderer(JasperCompileManager.compileReport(inputStream));
        }
    }
}
