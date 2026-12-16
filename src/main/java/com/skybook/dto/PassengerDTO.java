package com.skybook.dto;

import java.util.Objects;

public class PassengerDTO {
    private String fullName;
    private String birthDate;
    private String passportNumber;

    // Конструкторы
    public PassengerDTO() {
    }

    public PassengerDTO(String fullName, String birthDate, String passportNumber) {
        this.fullName = fullName;
        this.birthDate = birthDate;
        this.passportNumber = passportNumber;
    }

    // Геттеры
    public String getFullName() {
        return fullName;
    }

    public String getBirthDate() {
        return birthDate;
    }

    public String getPassportNumber() {
        return passportNumber;
    }

    // Сеттеры
    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public void setBirthDate(String birthDate) {
        this.birthDate = birthDate;
    }

    public void setPassportNumber(String passportNumber) {
        this.passportNumber = passportNumber;
    }

    // equals и hashCode
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        PassengerDTO that = (PassengerDTO) o;
        return Objects.equals(fullName, that.fullName) &&
                Objects.equals(birthDate, that.birthDate) &&
                Objects.equals(passportNumber, that.passportNumber);
    }

    @Override
    public int hashCode() {
        return Objects.hash(fullName, birthDate, passportNumber);
    }

    // toString
    @Override
    public String toString() {
        return "PassengerDTO{" +
                "fullName='" + fullName + '\'' +
                ", birthDate='" + birthDate + '\'' +
                ", passportNumber='" + passportNumber + '\'' +
                '}';
    }

    // Builder pattern (опционально)
    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private String fullName;
        private String birthDate;
        private String passportNumber;

        public Builder fullName(String fullName) {
            this.fullName = fullName;
            return this;
        }

        public Builder birthDate(String birthDate) {
            this.birthDate = birthDate;
            return this;
        }

        public Builder passportNumber(String passportNumber) {
            this.passportNumber = passportNumber;
            return this;
        }

        public PassengerDTO build() {
            return new PassengerDTO(fullName, birthDate, passportNumber);
        }
    }

    // Вспомогательные методы
    public boolean isValid() {
        return fullName != null && !fullName.trim().isEmpty() &&
                passportNumber != null && !passportNumber.trim().isEmpty();
    }

    public String getValidationErrors() {
        if (fullName == null || fullName.trim().isEmpty()) {
            return "Full name is required";
        }
        if (passportNumber == null || passportNumber.trim().isEmpty()) {
            return "Passport number is required";
        }
        return null;
    }

    public String getFirstName() {
        if (fullName == null) return "";
        String[] parts = fullName.split("\\s+");
        return parts.length > 0 ? parts[0] : "";
    }

    public String getLastName() {
        if (fullName == null) return "";
        String[] parts = fullName.split("\\s+");
        return parts.length > 1 ? parts[parts.length - 1] : "";
    }
}