package com.dotastats.dto;

import java.util.List;

public class DashboardDto {

    private KpiDto kpis;
    private List<TrendDataDto> wlTrend;
    private List<TrendDataDto> gpmXpmTrend;
    private List<HeroStatsDto> topHeroes;
    private List<BenchmarkDto> benchmarks;
    private List<RoleDistributionDto> roleDistribution;
    private List<PeerDto> peers;
    private List<HeroSynergyDto> bestAllies;
    private List<HeroSynergyDto> worstAllies;

    public DashboardDto() {
    }

    public KpiDto getKpis() {
        return kpis;
    }

    public void setKpis(KpiDto kpis) {
        this.kpis = kpis;
    }

    public List<TrendDataDto> getWlTrend() {
        return wlTrend;
    }

    public void setWlTrend(List<TrendDataDto> wlTrend) {
        this.wlTrend = wlTrend;
    }

    public List<TrendDataDto> getGpmXpmTrend() {
        return gpmXpmTrend;
    }

    public void setGpmXpmTrend(List<TrendDataDto> gpmXpmTrend) {
        this.gpmXpmTrend = gpmXpmTrend;
    }

    public List<HeroStatsDto> getTopHeroes() {
        return topHeroes;
    }

    public void setTopHeroes(List<HeroStatsDto> topHeroes) {
        this.topHeroes = topHeroes;
    }

    public List<BenchmarkDto> getBenchmarks() {
        return benchmarks;
    }

    public void setBenchmarks(List<BenchmarkDto> benchmarks) {
        this.benchmarks = benchmarks;
    }

    public List<RoleDistributionDto> getRoleDistribution() {
        return roleDistribution;
    }

    public void setRoleDistribution(List<RoleDistributionDto> roleDistribution) {
        this.roleDistribution = roleDistribution;
    }

    public List<PeerDto> getPeers() {
        return peers;
    }

    public void setPeers(List<PeerDto> peers) {
        this.peers = peers;
    }

    public List<HeroSynergyDto> getBestAllies() {
        return bestAllies;
    }

    public void setBestAllies(List<HeroSynergyDto> bestAllies) {
        this.bestAllies = bestAllies;
    }

    public List<HeroSynergyDto> getWorstAllies() {
        return worstAllies;
    }

    public void setWorstAllies(List<HeroSynergyDto> worstAllies) {
        this.worstAllies = worstAllies;
    }
}
