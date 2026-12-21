package com.sky.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sky.dto.DishDTO;
import com.sky.entity.Category;
import com.sky.entity.Dish;
import com.sky.entity.DishFlavor;
import com.sky.mapper.DishMapper;
import com.sky.service.ICategoryService;
import com.sky.service.IDishFlavorService;
import com.sky.service.IDishService;
import com.sky.vo.DishVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class DishServiceImpl extends ServiceImpl<DishMapper, Dish> implements IDishService {

    @Autowired
    private IDishFlavorService iDishFlavorService;

    @Autowired
    private ICategoryService iCategoryService;

    @Override
    @Transactional
    public void addDishAndFlavor(DishDTO dishDTO) {
        //存储  dish
        Dish dish = new Dish();
        BeanUtils.copyProperties(dishDTO,dish);
        dish.setId(null);
        this.save(dish);
        //存储 Flavor
        DishFlavor dishFlavor = new DishFlavor();
        List<DishFlavor> flavors = dishDTO.getFlavors();

        flavors.forEach(s->{
            s.setId(null);
            s.setDishId(dish.getId());
        });
        iDishFlavorService.saveBatch(flavors);
    }

    @Override
    @Transactional
    public void updateDishAndFlavor(DishDTO dishDTO) {
        //
        Dish dish = new Dish();
        BeanUtils.copyProperties(dishDTO,dish);
        this.updateById(dish);
        //  修改 Flavor
        List<DishFlavor> flavors = dishDTO.getFlavors();
            //删除
        LambdaQueryWrapper<DishFlavor> lqw =new LambdaQueryWrapper<>();
        lqw.in(DishFlavor::getDishId,dish.getId());
        iDishFlavorService.remove(lqw);
            //添加
        flavors.forEach(s->{ s.setId(null);s.setDishId(dish.getId());});
        iDishFlavorService.saveBatch(flavors);
    }

    @Override
    public Page<DishDTO> pageQuery(DishDTO dishDTO) {
        long current = dishDTO.getPage() == null ? 1 : dishDTO.getPage();
        long size = dishDTO.getPageSize() == null ? 10 : dishDTO.getPageSize();
        Page<Dish> dishPage = new Page<>(current, size);
        LambdaQueryWrapper<Dish> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.like(dishDTO.getName() != null, Dish::getName, dishDTO.getName());
        this.page(dishPage, queryWrapper);

        Page<DishDTO> dishDTOPage = new Page<>();
        BeanUtils.copyProperties(dishPage, dishDTOPage, "records");
        dishDTOPage.setRecords(getDishDtoList(dishPage));
        return dishDTOPage;
    }

    private List<DishDTO> getDishDtoList(Page<Dish> dishPage) {
        List<DishDTO> dishDtoList = new ArrayList<>();
        dishPage.getRecords().forEach(item -> {
            DishDTO dishDTOObj = new DishDTO();
            BeanUtils.copyProperties(item, dishDTOObj);
            Category category = iCategoryService.getById(item.getCategoryId());
            if (category != null) {
                dishDTOObj.setCategoryName(category.getName());
            }
            dishDtoList.add(dishDTOObj);
        });
        return dishDtoList;
    }

    public Page<DishVO> getDishList(DishDTO dishDTO) {
        Page<Dish> dishPage = new Page<>(dishDTO.getPage(), dishDTO.getPageSize());
        Page<DishVO> dishVOPage = new Page<>();
        LambdaQueryWrapper<Dish> dishLambdaQueryWrapper = new LambdaQueryWrapper<>();
        dishLambdaQueryWrapper.like(dishDTO.getName() != null, Dish::getName, dishDTO.getName());
        this.page(dishPage, dishLambdaQueryWrapper);
        BeanUtils.copyProperties(dishPage, dishVOPage, "records");
        List<DishVO> dishVOList = toDishVOList(dishPage.getRecords());
        dishVOPage.setRecords(dishVOList);
        return dishVOPage;
    }

    private List<DishVO> toDishVOList (List<Dish> records) {
        List<DishVO>  dishVOList = new ArrayList<>();
        records.forEach(item -> {
            DishVO dishVO = new DishVO();
            BeanUtils.copyProperties(item, dishVO);
            Long categoryId = item.getCategoryId();
            Category category = iCategoryService.getById(categoryId);
            if (category != null) {
                dishVO.setCategoryName(category.getName());
            }
//            LambdaQueryWrapper<DishFlavor> wrapper = new LambdaQueryWrapper<>();
//            wrapper.eq(DishFlavor::getDishId, item.getId());
//            iDishFlavorService.list(wrapper);
            List<DishFlavor> dishFlavorList = iDishFlavorService.lambdaQuery()
                    .eq(DishFlavor::getDishId, dishVO.getId())
                    .list();
            dishVO.setFlavors(dishFlavorList);
            dishVOList.add(dishVO);
        });
        return  dishVOList;
    }








































    @Override
    public Page<DishVO> getDishAndFlavors(DishDTO dishDTO) {
        long current = dishDTO.getPage() == null ? 1 : dishDTO.getPage();
        long pageSize = dishDTO.getPageSize() == null ? 10 : dishDTO.getPageSize();
        Page<Dish> dishPage = new Page<>(current, pageSize);
        LambdaQueryWrapper<Dish> dishLambdaQueryWrapper = new LambdaQueryWrapper<>();
        dishLambdaQueryWrapper
                .like(dishDTO.getName() != null ,Dish::getName, dishDTO.getName());
        this.page(dishPage, dishLambdaQueryWrapper);
        //分页查询执行后拷贝，才能拿到正确的 total、current、size
        Page<DishVO> dishVOPage = new Page<>();
        BeanUtils.copyProperties(dishPage, dishVOPage, "records");
        List<Dish> records = dishPage.getRecords();
        List<DishVO> dishVOList = getDishVOList(records);
        dishVOPage.setRecords(dishVOList);
        return dishVOPage;
    }

    private List<DishVO> getDishVOList(List<Dish> records) {
        if (records == null || records.isEmpty()) {
            return Collections.emptyList();
        }
//        if(CollectionUtils.isEmpty(records)){
//            return Collections.emptyList();
//        }
        List<Long> categoryIds = records.stream()
                .map(Dish::getCategoryId)
                .distinct()
                .collect(Collectors.toList());
        List<Long> flavorIds = records.stream()
                .map(Dish::getId)
                .collect(Collectors.toList());

        Map<Long, String> categoryMap = iCategoryService.listByIds(categoryIds)
                .stream()
                .collect(Collectors.toMap(Category::getId, Category::getName));

        Map<Long, List<DishFlavor>> flavorsGroup = iDishFlavorService.lambdaQuery()
                .in(DishFlavor::getDishId, flavorIds)
                .list()
                .stream()
                .collect(Collectors.groupingBy(DishFlavor::getDishId));

        List<DishVO> dishVOList = new ArrayList<>();
        records.forEach(item -> {
            DishVO dishVO = new DishVO();
            BeanUtils.copyProperties(item, dishVO);
            if (item.getCategoryId() != null) {
                dishVO.setCategoryName(categoryMap.get(item.getCategoryId()));
            }
            dishVO.setFlavors(flavorsGroup.getOrDefault(item.getId(), Collections.emptyList()));
            dishVOList.add(dishVO);
        });
        return dishVOList;
    }
}
