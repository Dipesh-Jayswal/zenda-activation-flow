package com.zenda.activation.service;

import com.zenda.activation.dto.DashboardResponse;

public interface DashboardService {

    DashboardResponse getDashboardByStudentId(Long studentId);
}
