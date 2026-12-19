package com.sky.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sky.dto.SetmealDTO;
import com.sky.entity.Setmeal;

public interface ISetmealService extends IService<Setmeal> {
    void addSetmealAndDish(SetmealDTO setmealDTO);

    void updateSetmealAndDish(SetmealDTO setmealDTO);
}
