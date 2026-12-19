package com.sky.service;

import com.sky.vo.BusinessDataVO;

import java.time.LocalDateTime;

public interface IWorkspaceService {

    BusinessDataVO getBusinessData(LocalDateTime beginDate, LocalDateTime endDate);
}
