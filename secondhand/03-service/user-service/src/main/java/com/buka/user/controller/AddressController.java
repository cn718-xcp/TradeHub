package com.buka.user.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import com.buka.common.pojo.Result;
import com.buka.common.pojo.dto.AddressDTO;
import com.buka.common.pojo.dto.UpdateAddressDTO;
import com.buka.common.pojo.entity.UserAddress;
import com.buka.user.service.AddressService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "收货地址管理接口")
@RestController
@RequestMapping("/user/address")
@RequiredArgsConstructor
public class AddressController {

    private final AddressService addressService;

    @Operation(summary = "查询用户所有收货地址")
    @SaCheckLogin
    @GetMapping("/list")
    public Result<List<UserAddress>> getAddressList() {
        List<UserAddress> addressList = addressService.getAddressList();
        return Result.success(addressList);
    }

    @Operation(summary = "新增收货地址")
    @SaCheckLogin
    @PostMapping
    public Result<Void> addAddress(@Valid @RequestBody AddressDTO dto) {
        addressService.addAddress(dto);
        return Result.success();
    }

    @Operation(summary = "编辑收货地址")
    @SaCheckLogin
    @PutMapping("/{id}")
    public Result<Void> updateAddress(
            @Parameter(description = "地址ID", required = true, example = "1")
            @PathVariable Long id,
            @Valid @RequestBody UpdateAddressDTO dto) {
        addressService.updateAddress(id, dto);
        return Result.success();
    }

    @Operation(summary = "删除收货地址")
    @SaCheckLogin
    @DeleteMapping("/{id}")
    public Result<Void> deleteAddress(
            @Parameter(description = "地址ID", required = true, example = "1")
            @PathVariable Long id) {
        addressService.deleteAddress(id);
        return Result.success();
    }

    @Operation(summary = "设置默认收货地址")
    @SaCheckLogin
    @PutMapping("/default/{id}")
    public Result<Void> setDefaultAddress(
            @Parameter(description = "地址ID", required = true, example = "1")
            @PathVariable Long id) {
        addressService.setDefaultAddress(id);
        return Result.success();
    }
}
