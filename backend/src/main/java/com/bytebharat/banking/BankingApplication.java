package com.bytebharat.banking;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import com.bytebharat.banking.auth.DigitalUser;
import com.bytebharat.banking.auth.DigitalUserRepository;
import com.bytebharat.banking.persistence.BankAccountRecord;
import com.bytebharat.banking.persistence.BankAccountRepository;

@SpringBootApplication
@EntityScan(basePackageClasses = {DigitalUser.class, BankAccountRecord.class})
@EnableJpaRepositories(basePackageClasses = {DigitalUserRepository.class, BankAccountRepository.class})
public class BankingApplication {
    public static void main(String[] args) {
        SpringApplication.run(BankingApplication.class, args);
    }
}
