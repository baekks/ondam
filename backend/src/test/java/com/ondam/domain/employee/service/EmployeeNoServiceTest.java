package com.ondam.domain.employee.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.transaction.support.TransactionTemplate;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

/** 행 잠금은 트랜잭션 여러 개가 실제로 커밋해야 확인할 수 있어서 @Transactional 없이 따로 둔다. */
@Testcontainers
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
class EmployeeNoServiceTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16");

    @Autowired
    EmployeeNoService employeeNoService;

    @Autowired
    TransactionTemplate transactionTemplate;

    @Test
    void 동시에_매겨도_번호가_겹치거나_빠지지_않는다() throws Exception {
        int count = 20;
        ExecutorService executor = Executors.newFixedThreadPool(8);
        try {
            List<Future<String>> futures = new ArrayList<>();
            for (int i = 0; i < count; i++) {
                futures.add(executor.submit(
                        () -> transactionTemplate.execute(status -> employeeNoService.issue(2031))));
            }
            List<String> issued = new ArrayList<>();
            for (Future<String> future : futures) {
                issued.add(future.get());
            }

            assertThat(issued).containsExactlyInAnyOrderElementsOf(IntStream.rangeClosed(1, count)
                    .mapToObj(seq -> String.format("E2031%04d", seq))
                    .toList());
        } finally {
            executor.shutdownNow();
        }
    }
}
