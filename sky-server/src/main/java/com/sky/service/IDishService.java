package com.sky.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.sky.dto.DishDTO;
import com.sky.entity.Dish;
import com.sky.vo.DishVO;

public interface IDishService extends IService<Dish> {
    void addDishAndFlavor(DishDTO dishDTO);

    void updateDishAndFlavor(DishDTO dishDTO);

    Page<DishDTO> pageQuery(DishDTO dishDTO);

    Page<DishVO> getDishList(DishDTO dishDTO);

    Page<DishVO> getDishAndFlavors(DishDTO dishDTO);
}
