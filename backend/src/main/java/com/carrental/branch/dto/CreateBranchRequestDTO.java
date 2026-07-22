package com.carrental.branch.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class CreateBranchRequestDTO {

    @NotBlank(message = "Branch code must not be blank")
    @Size(max = 50, message = "Branch code must not exceed 50 characters")
    private String code;

    @NotBlank(message = "Branch name must not be blank")
    @Size(max = 255, message = "Branch name must not exceed 255 characters")
    private String name;

    @Pattern(regexp = "^$|^0\\d{9,10}$", message = "Phone number must start with 0 and contain 10-11 digits")
    private String phone;

    @NotBlank(message = "Address must not be blank")
    private String address;

    @NotBlank(message = "City must not be blank")
    private String city;

    private String district;
    private String ward;
    private String openingHours;

    public CreateBranchRequestDTO() {}

    public CreateBranchRequestDTO(String code, String name, String phone, String address, String city, String district, String ward, String openingHours) {
        this.code = code;
        this.name = name;
        this.phone = phone;
        this.address = address;
        this.city = city;
        this.district = district;
        this.ward = ward;
        this.openingHours = openingHours;
    }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public String getDistrict() { return district; }
    public void setDistrict(String district) { this.district = district; }

    public String getWard() { return ward; }
    public void setWard(String ward) { this.ward = ward; }

    public String getOpeningHours() { return openingHours; }
    public void setOpeningHours(String openingHours) { this.openingHours = openingHours; }
}
