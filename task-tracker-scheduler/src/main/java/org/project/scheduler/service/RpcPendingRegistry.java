package org.project.scheduler.service;

import org.springframework.stereotype.Component;

import java.util.concurrent.*;

@Component
public class RpcPendingRegistry {
    private final ConcurrentHashMap<String, CompletableFuture<String>> pending = new ConcurrentHashMap<>();

    public CompletableFuture<String> register(String requestId) {
        CompletableFuture<String> future = new CompletableFuture<>();
        pending.put(requestId, future);
        return future;
    }

    public void fail(String requestId, Throwable e) {
        CompletableFuture<String> future = pending.remove(requestId);
        if (future != null) {
            future.completeExceptionally(e);
        }
    }

    public String await(String requestId, long timeoutMs) throws Exception {
        CompletableFuture<String> future = pending.get(requestId);
        if (future == null) {
            throw new IllegalArgumentException("Not found future by requestId " + requestId);
        }
        try {
            return future.get(timeoutMs, TimeUnit.MILLISECONDS);
        } catch (TimeoutException e) {
            pending.remove(requestId);
            throw e;
        }
    }
    public void complete(String requestId, String response) {
        CompletableFuture<String> future = pending.remove(requestId);
        if(future !=null) {
            future.complete(response);
        }
    }
}
