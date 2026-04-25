package com.poverty.controller;

import com.poverty.common.Result;
import com.poverty.dto.AddressDTO;
import com.poverty.entity.Address;
import com.poverty.security.UserPrincipal;
import com.poverty.service.AddressService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@Api(tags = "收货地址管理接口")
@RestController
@RequestMapping("/api/address")
public class AddressController {

    @Autowired
    private AddressService addressService;

    @ApiOperation("获取收货地址列表")
    @GetMapping("/list")
    @PreAuthorize("hasAnyRole('USER', 'ENTERPRISE')")
    public Result<List<Address>> getAddressList(@AuthenticationPrincipal UserPrincipal userPrincipal) {
        List<Address> addressList = addressService.getAddressList(userPrincipal.getUserId());
        return Result.success(addressList);
    }

    @ApiOperation("获取默认收货地址")
    @GetMapping("/default")
    @PreAuthorize("hasAnyRole('USER', 'ENTERPRISE')")
    public Result<Address> getDefaultAddress(@AuthenticationPrincipal UserPrincipal userPrincipal) {
        Address address = addressService.getDefaultAddress(userPrincipal.getUserId());
        return Result.success(address);
    }

    @ApiOperation("根据ID获取收货地址详情")
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('USER', 'ENTERPRISE')")
    public Result<Address> getAddressById(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @PathVariable Long id) {
        Address address = addressService.getAddressById(id, userPrincipal.getUserId());
        return Result.success(address);
    }

    @ApiOperation("新增收货地址")
    @PostMapping
    @PreAuthorize("hasAnyRole('USER', 'ENTERPRISE')")
    public Result<Long> createAddress(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @Valid @RequestBody AddressDTO dto) {
        Long id = addressService.createAddress(userPrincipal.getUserId(), dto);
        return Result.success("添加成功", id);
    }

    @ApiOperation("更新收货地址")
    @PutMapping
    @PreAuthorize("hasAnyRole('USER', 'ENTERPRISE')")
    public Result<Void> updateAddress(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @Valid @RequestBody AddressDTO dto) {
        addressService.updateAddress(userPrincipal.getUserId(), dto);
        return Result.success("更新成功", null);
    }

    @ApiOperation("删除收货地址")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('USER', 'ENTERPRISE')")
    public Result<Void> deleteAddress(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @PathVariable Long id) {
        addressService.deleteAddress(userPrincipal.getUserId(), id);
        return Result.success("删除成功", null);
    }

    @ApiOperation("设置默认地址")
    @PostMapping("/default/{id}")
    @PreAuthorize("hasAnyRole('USER', 'ENTERPRISE')")
    public Result<Void> setDefault(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @PathVariable Long id) {
        addressService.setDefault(userPrincipal.getUserId(), id);
        return Result.success("设置成功", null);
    }
}
