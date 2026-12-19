package com.sky.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sky.dto.DishDTO;
import com.sky.entity.Dish;

public interface IDishService extends IService<Dish> {
    void addDishAndFlavor(DishDTO dishDTO);

    void updateDishAndFlavor(DishDTO dishDTO);
}
