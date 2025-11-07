package com.sapphire.heartoza_app.data.dto.profile;

public class AddressDto {
    public Integer addressId;
    public String fullName;
    public String line1;
    public String district; // map: Phường/Xã
    public String city;     // map: Tỉnh/Thành
    public String country;
    public String postalCode;
    public String phone;
    public Boolean isDefault;

    // helpers
    public static AddressDto createEmpty(String defaultName, String defaultPhone){
        AddressDto a = new AddressDto();
        a.fullName = defaultName;
        a.phone = defaultPhone;
        a.country = "Vietnam";
        a.isDefault = false;
        return a;
    }
}
