package com.finwell.entity;

public class CompanyProfiles {

    private Long staffId;
    private String employeeCode;
    private String specialization;

    public CompanyProfiles() {
    }

    public CompanyProfiles(Long staffId, String employeeCode, String specialization) {
        this.staffId = staffId;
        this.employeeCode = employeeCode;
        this.specialization = specialization;
    }

    public Long getStaffId() {
        return staffId;
    }

    public void setStaffId(Long staffId) {
        this.staffId = staffId;
    }

    public String getEmployeeCode() {
        return employeeCode;
    }

    public void setEmployeeCode(String employeeCode) {
        this.employeeCode = employeeCode;
    }

    public String getSpecialization() {
        return specialization;
    }

    public void setSpecialization(String specialization) {
        this.specialization = specialization;
    }

    @Override
    public String toString() {
        return "CompanyProfiles{" +
                "staffId=" + staffId +
                ", employeeCode='" + employeeCode + '\'' +
                ", specialization='" + specialization + '\'' +
                '}';
    }
}
