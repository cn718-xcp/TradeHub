package com.buka.user.service;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.buka.common.pojo.dto.AddressDTO;
import com.buka.common.pojo.dto.UpdateAddressDTO;
import com.buka.common.pojo.entity.UserAddress;
import com.buka.user.mapper.UserAddressMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AddressService {

    private final UserAddressMapper userAddressMapper;

    /**
     * 查询用户所有收货地址
     */
    public List<UserAddress> getAddressList() {
        Long userId = StpUtil.getLoginIdAsLong();
        
        return userAddressMapper.selectList(new LambdaQueryWrapper<UserAddress>()
                .eq(UserAddress::getUserId, userId)
                .orderByDesc(UserAddress::getIsDefault)
                .orderByDesc(UserAddress::getCreateTime));
    }

    /**
     * 新增收货地址
     */
    @Transactional(rollbackFor = Exception.class)
    public void addAddress(AddressDTO dto) {
        Long userId = StpUtil.getLoginIdAsLong();
        
        // 如果设置为默认地址，先取消其他默认地址
        if (dto.getIsDefault() != null && dto.getIsDefault() == 1) {
            cancelAllDefaultAddresses(userId);
        }
        
        // 创建新地址
        UserAddress address = new UserAddress();
        address.setUserId(userId);
        address.setReceiverName(dto.getReceiverName());
        address.setReceiverPhone(dto.getReceiverPhone());
        address.setProvince(dto.getProvince());
        address.setCity(dto.getCity());
        address.setDistrict(dto.getDistrict());
        address.setDetailAddress(dto.getDetailAddress());
        address.setIsDefault(dto.getIsDefault() != null ? dto.getIsDefault() : 0);
        
        userAddressMapper.insert(address);
    }

    /**
     * 编辑收货地址
     */
    @Transactional(rollbackFor = Exception.class)
    public void updateAddress(Long id, UpdateAddressDTO dto) {
        Long userId = StpUtil.getLoginIdAsLong();
        
        // 验证地址是否属于当前用户
        UserAddress address = userAddressMapper.selectById(id);
        if (address == null || !address.getUserId().equals(userId)) {
            throw new RuntimeException("地址不存在或无权操作");
        }
        
        // 如果设置为默认地址，先取消其他默认地址
        if (dto.getIsDefault() != null && dto.getIsDefault() == 1) {
            cancelAllDefaultAddresses(userId);
        }
        
        // 更新地址信息
        address.setReceiverName(dto.getReceiverName());
        address.setReceiverPhone(dto.getReceiverPhone());
        address.setProvince(dto.getProvince());
        address.setCity(dto.getCity());
        address.setDistrict(dto.getDistrict());
        address.setDetailAddress(dto.getDetailAddress());
        address.setIsDefault(dto.getIsDefault() != null ? dto.getIsDefault() : 0);
        
        userAddressMapper.updateById(address);
    }

    /**
     * 删除收货地址
     */
    @Transactional(rollbackFor = Exception.class)
    public void deleteAddress(Long id) {
        Long userId = StpUtil.getLoginIdAsLong();
        
        // 验证地址是否属于当前用户
        UserAddress address = userAddressMapper.selectById(id);
        if (address == null || !address.getUserId().equals(userId)) {
            throw new RuntimeException("地址不存在或无权操作");
        }
        
        // 逻辑删除（MyBatis Plus会自动处理）
        userAddressMapper.deleteById(id);
    }

    /**
     * 设置默认收货地址
     */
    @Transactional(rollbackFor = Exception.class)
    public void setDefaultAddress(Long id) {
        Long userId = StpUtil.getLoginIdAsLong();
        
        // 验证地址是否属于当前用户
        UserAddress address = userAddressMapper.selectById(id);
        if (address == null || !address.getUserId().equals(userId)) {
            throw new RuntimeException("地址不存在或无权操作");
        }
        
        // 取消所有默认地址
        cancelAllDefaultAddresses(userId);
        
        // 设置新的默认地址
        address.setIsDefault(1);
        userAddressMapper.updateById(address);
    }

    /**
     * 取消用户的所有默认地址
     */
    private void cancelAllDefaultAddresses(Long userId) {
        List<UserAddress> defaultAddresses = userAddressMapper.selectList(
                new LambdaQueryWrapper<UserAddress>()
                        .eq(UserAddress::getUserId, userId)
                        .eq(UserAddress::getIsDefault, 1)
        );
        
        for (UserAddress address : defaultAddresses) {
            address.setIsDefault(0);
            userAddressMapper.updateById(address);
        }
    }
}
