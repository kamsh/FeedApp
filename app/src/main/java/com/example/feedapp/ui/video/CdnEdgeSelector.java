package com.example.feedapp.ui.video;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

public class CdnEdgeSelector {
    private static final long LATENCY_WINDOW_MS = 30000; // 30 seconds
    private static final int MAX_EDGES = 5;
    
    private final Map<String, EdgeMetrics> edgeMetrics = new ConcurrentHashMap<>();
    private final List<String> availableEdges;
    
    public CdnEdgeSelector(List<String> cdnEdges) {
        this.availableEdges = new ArrayList<>(cdnEdges);
        initializeMetrics();
    }
    
    private void initializeMetrics() {
        for (String edge : availableEdges) {
            edgeMetrics.put(edge, new EdgeMetrics());
        }
    }
    
    public String selectOptimalEdge(String originalUrl) {
        if (availableEdges.isEmpty()) return originalUrl;
        
        String bestEdge = availableEdges.get(0);
        double bestScore = Double.MAX_VALUE;
        
        for (String edge : availableEdges) {
            EdgeMetrics metrics = edgeMetrics.get(edge);
            double score = calculateEdgeScore(metrics);
            
            if (score < bestScore) {
                bestScore = score;
                bestEdge = edge;
            }
        }
        
        return replaceEdgeInUrl(originalUrl, bestEdge);
    }
    
    private double calculateEdgeScore(EdgeMetrics metrics) {
        double avgLatency = metrics.getAverageLatency();
        double errorRate = metrics.getErrorRate();
        double bandwidth = metrics.getAverageBandwidth();
        
        // Lower is better: combine latency and error rate, inversely weight bandwidth
        return avgLatency + (errorRate * 1000) + (bandwidth > 0 ? 1000000.0 / bandwidth : 1000);
    }
    
    public void recordLatency(String edge, long latencyMs) {
        EdgeMetrics metrics = edgeMetrics.get(edge);
        if (metrics != null) {
            metrics.recordLatency(latencyMs);
        }
    }
    
    public void recordError(String edge) {
        EdgeMetrics metrics = edgeMetrics.get(edge);
        if (metrics != null) {
            metrics.recordError();
        }
    }
    
    public void recordBandwidth(String edge, long bytesPerSecond) {
        EdgeMetrics metrics = edgeMetrics.get(edge);
        if (metrics != null) {
            metrics.recordBandwidth(bytesPerSecond);
        }
    }
    
    private String replaceEdgeInUrl(String originalUrl, String newEdge) {
        // Simple edge replacement - in production, implement proper URL parsing
        for (String edge : availableEdges) {
            if (originalUrl.contains(edge)) {
                return originalUrl.replace(edge, newEdge);
            }
        }
        return originalUrl;
    }
    
    private static class EdgeMetrics {
        private final Queue<Long> latencies = new LinkedList<>();
        private final AtomicLong totalRequests = new AtomicLong(0);
        private final AtomicLong errorCount = new AtomicLong(0);
        private final Queue<Long> bandwidthSamples = new LinkedList<>();
        private final Object lock = new Object();
        
        void recordLatency(long latencyMs) {
            synchronized (lock) {
                latencies.offer(latencyMs);
                if (latencies.size() > 10) latencies.poll();
                totalRequests.incrementAndGet();
            }
        }
        
        void recordError() {
            errorCount.incrementAndGet();
            totalRequests.incrementAndGet();
        }
        
        void recordBandwidth(long bytesPerSecond) {
            synchronized (lock) {
                bandwidthSamples.offer(bytesPerSecond);
                if (bandwidthSamples.size() > 10) bandwidthSamples.poll();
            }
        }
        
        double getAverageLatency() {
            synchronized (lock) {
                return latencies.isEmpty() ? 1000.0 : 
                    latencies.stream().mapToLong(Long::longValue).average().orElse(1000.0);
            }
        }
        
        double getErrorRate() {
            long total = totalRequests.get();
            return total == 0 ? 0.0 : (double) errorCount.get() / total;
        }
        
        double getAverageBandwidth() {
            synchronized (lock) {
                return bandwidthSamples.isEmpty() ? 1000000.0 :
                    bandwidthSamples.stream().mapToLong(Long::longValue).average().orElse(1000000.0);
            }
        }
    }
}