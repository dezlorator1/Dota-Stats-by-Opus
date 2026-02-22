package com.dotastats.dto;

public class BenchmarkDto {

    private String metric;
    private Double value;
    private Double percentile;

    public BenchmarkDto() {
    }

    public BenchmarkDto(String metric, Double value, Double percentile) {
        this.metric = metric;
        this.value = value;
        this.percentile = percentile;
    }

    public String getMetric() {
        return metric;
    }

    public void setMetric(String metric) {
        this.metric = metric;
    }

    public Double getValue() {
        return value;
    }

    public void setValue(Double value) {
        this.value = value;
    }

    public Double getPercentile() {
        return percentile;
    }

    public void setPercentile(Double percentile) {
        this.percentile = percentile;
    }
}
