package com.shobakaBarabaka.infSys3.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.jta.JtaTransactionManager;

@Configuration
public class TransactionConfig {

    @Autowired
    public TransactionConfig(PlatformTransactionManager transactionManager) {
        if (transactionManager instanceof JtaTransactionManager jta) {
            jta.setAllowCustomIsolationLevels(true);
        }
    }
}