package com.finwell.entity;

public class TransactionCategories {

    private Integer categoryId;
    private String name;
    private String type;
    private Boolean isEssential;

    public TransactionCategories() {
    }

    public TransactionCategories(Integer categoryId, String name, String type, Boolean isEssential) {
        this.categoryId = categoryId;
        this.name = name;
        this.type = type;
        this.isEssential = isEssential;
    }

    public Integer getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Integer categoryId) {
        this.categoryId = categoryId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public Boolean isEssential() {
        return isEssential;
    }

    public Boolean getIsEssential() {
        return isEssential;
    }

    public void setEssential(Boolean essential) {
        isEssential = essential;
    }

    public void setIsEssential(Boolean isEssential) {
        this.isEssential = isEssential;
    }

    @Override
    public String toString() {
        return "TransactionCategories{" +
                "categoryId=" + categoryId +
                ", name='" + name + '\'' +
                ", type='" + type + '\'' +
                ", isEssential=" + isEssential +
                '}';
    }
}
