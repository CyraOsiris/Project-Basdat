
package com.sistem.inventaris.dto;

public class CatatPengembalianRequest {

    private Integer idDetail;
    private Integer nomorUnit;
    private String kondisiKembali;

    public CatatPengembalianRequest() {
    }

    public Integer getIdDetail() {
        return idDetail;
    }

    public void setIdDetail(Integer idDetail) {
        this.idDetail = idDetail;
    }

    public Integer getNomorUnit() {
        return nomorUnit;
    }

    public void setNomorUnit(Integer nomorUnit) {
        this.nomorUnit = nomorUnit;
    }

    public String getKondisiKembali() {
        return kondisiKembali;
    }

    public void setKondisiKembali(String kondisiKembali) {
        this.kondisiKembali = kondisiKembali;
    }
}
