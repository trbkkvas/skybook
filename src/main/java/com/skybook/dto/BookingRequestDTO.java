package com.skybook.dto;

import java.util.List;
import java.util.ArrayList;
import java.util.Objects;

public class BookingRequestDTO {
    private Long flightId;
    private List<PassengerDTO> passengers;

    // Конструкторы
    public BookingRequestDTO() {
        this.passengers = new ArrayList<>();
    }

    public BookingRequestDTO(Long flightId) {
        this();
        this.flightId = flightId;
    }

    public BookingRequestDTO(Long flightId, List<PassengerDTO> passengers) {
        this.flightId = flightId;
        this.passengers = passengers != null ? passengers : new ArrayList<>();
    }

    // Геттеры
    public Long getFlightId() {
        return flightId;
    }

    public List<PassengerDTO> getPassengers() {
        return passengers;
    }

    // Сеттеры
    public void setFlightId(Long flightId) {
        this.flightId = flightId;
    }

    public void setPassengers(List<PassengerDTO> passengers) {
        this.passengers = passengers != null ? passengers : new ArrayList<>();
    }

    // Вспомогательные методы
    public void addPassenger(PassengerDTO passenger) {
        if (this.passengers == null) {
            this.passengers = new ArrayList<>();
        }
        this.passengers.add(passenger);
    }

    public void addPassenger(String fullName, String birthDate, String passportNumber) {
        addPassenger(new PassengerDTO(fullName, birthDate, passportNumber));
    }

    public int getNumberOfPassengers() {
        return passengers != null ? passengers.size() : 0;
    }

    public boolean isValid() {
        return flightId != null &&
                flightId > 0 &&
                passengers != null &&
                !passengers.isEmpty() &&
                passengers.stream().allMatch(PassengerDTO::isValid);
    }

    public String getValidationErrors() {
        if (flightId == null) {
            return "Flight ID is required";
        }
        if (flightId <= 0) {
            return "Invalid Flight ID";
        }
        if (passengers == null || passengers.isEmpty()) {
            return "At least one passenger is required";
        }
        for (int i = 0; i < passengers.size(); i++) {
            PassengerDTO passenger = passengers.get(i);
            if (!passenger.isValid()) {
                return "Passenger " + (i + 1) + ": " + passenger.getValidationErrors();
            }
        }
        return null;
    }

    // equals и hashCode
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        BookingRequestDTO that = (BookingRequestDTO) o;
        return Objects.equals(flightId, that.flightId) &&
                Objects.equals(passengers, that.passengers);
    }

    @Override
    public int hashCode() {
        return Objects.hash(flightId, passengers);
    }

    // toString
    @Override
    public String toString() {
        return "BookingRequestDTO{" +
                "flightId=" + flightId +
                ", passengers=" + passengers +
                ", numberOfPassengers=" + getNumberOfPassengers() +
                '}';
    }

    // Builder pattern
    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private Long flightId;
        private List<PassengerDTO> passengers = new ArrayList<>();

        public Builder flightId(Long flightId) {
            this.flightId = flightId;
            return this;
        }

        public Builder passengers(List<PassengerDTO> passengers) {
            this.passengers = passengers;
            return this;
        }

        public Builder addPassenger(PassengerDTO passenger) {
            this.passengers.add(passenger);
            return this;
        }

        public Builder addPassenger(String fullName, String birthDate, String passportNumber) {
            this.passengers.add(new PassengerDTO(fullName, birthDate, passportNumber));
            return this;
        }

        public BookingRequestDTO build() {
            return new BookingRequestDTO(flightId, passengers);
        }
    }
}