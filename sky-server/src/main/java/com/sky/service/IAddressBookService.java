package com.sky.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sky.entity.AddressBook;

public interface IAddressBookService extends IService<AddressBook> {
    void updateDefault(AddressBook addressBook);
}
