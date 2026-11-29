package com.example.demokoperasikita.model;

public class CooperativePool {
    private double totalUangJaminan;
    private double totalSimpananWajib;
    private double totalPinjamanAktif;
    private double pendapatanAdmin;

    public CooperativePool() {}

    public CooperativePool(double totalUangJaminan, double totalSimpananWajib, double totalPinjamanAktif, double pendapatanAdmin) {
        this.totalUangJaminan = totalUangJaminan;
        this.totalSimpananWajib = totalSimpananWajib;
        this.totalPinjamanAktif = totalPinjamanAktif;
        this.pendapatanAdmin = pendapatanAdmin;
    }

    public double getTotalUangJaminan() { return totalUangJaminan; }
    public void setTotalUangJaminan(double totalUangJaminan) { this.totalUangJaminan = totalUangJaminan; }

    public double getTotalSimpananWajib() { return totalSimpananWajib; }
    public void setTotalSimpananWajib(double totalSimpananWajib) { this.totalSimpananWajib = totalSimpananWajib; }

    public double getTotalPinjamanAktif() { return totalPinjamanAktif; }
    public void setTotalPinjamanAktif(double totalPinjamanAktif) { this.totalPinjamanAktif = totalPinjamanAktif; }

    public double getPendapatanAdmin() { return pendapatanAdmin; }
    public void setPendapatanAdmin(double pendapatanAdmin) { this.pendapatanAdmin = pendapatanAdmin; }

    public double getTotalKas() {
        return totalUangJaminan + totalSimpananWajib;
    }

    public double getPoolLimit75() {
        return getTotalKas() * 0.75;
    }

    public double getUsagePercentage() {
        double kas = getTotalKas();
        if (kas <= 0) return 0;
        return (totalPinjamanAktif / kas) * 100.0;
    }
}
