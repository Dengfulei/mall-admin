package com.example.malladmin.service;

import com.example.malladmin.entity.OperationLog;
import com.example.malladmin.entity.SystemConfig;

import java.util.List;

public interface SystemConfigService {
    List<SystemConfig> listConfigs();
    List<OperationLog> listLogs(String username, String sortBy, String sortDirection);
    SystemConfig save(String key, String value, String description);
}
