package com.sky.controller.admin;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sky.dto.DishDTO;
import com.sky.result.Result;
import com.sky.service.IDishService;
import com.sky.vo.DishVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/admin/dishTwo")
public class DishTwoController {

    @Autowired
    private IDishService iDishService;

    @GetMapping("/page")
    public Result<Page<DishDTO>> page(int page, int pageSize, String name) {
        DishDTO dishDTO = new DishDTO();
        dishDTO.setPage(page);
        dishDTO.setPageSize(pageSize);
        dishDTO.setName(name);
        return Result.success(iDishService.pageQuery(dishDTO));
    }

    @PostMapping("/page2")
    public Result<Page<DishDTO>> getPageList(@RequestBody DishDTO dishDTO) {
        return Result.success(iDishService.pageQuery(dishDTO));
    }

    @PostMapping("/dishAndFlavor")
    public Result<Page<DishVO>> getDishList(@RequestBody DishDTO dishDTO) {
        return Result.success(iDishService.getDishList(dishDTO));
    }

    @PostMapping("/getDishAndFlavors")
    public Result<Page<DishVO>> getDishAndFlavors(@RequestBody DishDTO dishDTO) {
        return Result.success(iDishService.getDishAndFlavors(dishDTO));
    }
}
