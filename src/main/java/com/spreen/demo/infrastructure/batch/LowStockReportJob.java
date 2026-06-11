package com.spreen.demo.infrastructure.batch;

import com.spreen.demo.application.ports.ProductRepository;
import com.spreen.demo.domain.product.Product;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Demo batch process: periodically reports products with low stock.
 * Interval and threshold configurable via app.batch.* properties.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class LowStockReportJob {

    private final ProductRepository productRepository;

    @Value("${app.batch.low-stock-threshold:5}")
    private int threshold;

    @Scheduled(fixedDelayString = "${app.batch.low-stock-interval-ms:60000}", initialDelayString = "${app.batch.low-stock-initial-delay-ms:15000}")
    public void reportLowStock() {
        List<Product> lowStock = productRepository.findByStockLessThan(threshold);
        if (lowStock.isEmpty()) {
            log.info("[BATCH] low-stock report: all products above threshold ({})", threshold);
            return;
        }
        log.warn("[BATCH] low-stock report: {} product(s) below threshold ({})", lowStock.size(), threshold);
        lowStock.forEach(p -> log.warn("[BATCH]   - {} ({}): stock={}",
                p.getName().value(), p.getSku().value(), p.getStock().value()));
    }
}
