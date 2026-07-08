package com.carrental.tenant;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import static org.junit.jupiter.api.Assertions.*;

class TenantContextTest {

    @BeforeEach
    void setUp() {
        TenantContext.clear();
    }

    @Test
    void should_storeAndRetrieveTenantAndBranches_when_setInCurrentThread() {
        UUID tenantId = UUID.randomUUID();
        List<UUID> branchIds = List.of(UUID.randomUUID(), UUID.randomUUID());

        TenantContext.setTenantId(tenantId);
        TenantContext.setBranchIds(branchIds);

        assertEquals(tenantId, TenantContext.getTenantId());
        assertEquals(branchIds, TenantContext.getBranchIds());
    }

    @Test
    void should_isolateTenantContextPerThread_when_multipleThreadsExecute() throws InterruptedException {
        UUID mainTenantId = UUID.randomUUID();
        TenantContext.setTenantId(mainTenantId);

        AtomicReference<UUID> childTenantId = new AtomicReference<>();
        CountDownLatch latch = new CountDownLatch(1);

        Thread thread = new Thread(() -> {
            TenantContext.setTenantId(UUID.randomUUID());
            childTenantId.set(TenantContext.getTenantId());
            latch.countDown();
        });
        thread.start();

        assertTrue(latch.await(2, TimeUnit.SECONDS), "Thread should complete execution");

        assertEquals(mainTenantId, TenantContext.getTenantId(), "Main thread tenant ID must remain unchanged");
        assertNotEquals(mainTenantId, childTenantId.get(), "Child thread must have a different tenant ID");
    }

    @Test
    void should_clearContext_when_clearCalled() {
        TenantContext.setTenantId(UUID.randomUUID());
        TenantContext.setBranchIds(List.of(UUID.randomUUID()));

        TenantContext.clear();

        assertNull(TenantContext.getTenantId(), "Tenant ID should be null after clear");
        assertNull(TenantContext.getBranchIds(), "Branch IDs should be null after clear");
    }
}
