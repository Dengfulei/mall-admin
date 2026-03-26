package com.example.malladmin.service.impl;

import com.example.malladmin.entity.OperationLog;
import com.example.malladmin.entity.SystemConfig;
import com.example.malladmin.enums.OperationType;
import com.example.malladmin.repository.OperationLogRepository;
import com.example.malladmin.repository.SystemConfigRepository;
import com.example.malladmin.security.AuthContext;
import com.example.malladmin.service.OperationLogService;
import com.example.malladmin.service.SystemConfigService;
import com.example.malladmin.util.SortUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class SystemConfigServiceImpl implements SystemConfigService {

    private final SystemConfigRepository systemConfigRepository;
    private final OperationLogRepository operationLogRepository;
    private final OperationLogService operationLogService;

    @Override
    public List<SystemConfig> listConfigs() {
        return systemConfigRepository.findAll(Sort.by(Sort.Direction.ASC, "id"));
    }

    @Override
    public List<OperationLog> listLogs(String username, String sortBy, String sortDirection) {
        List<OperationLog> logs = operationLogRepository.findAll(
                SortUtils.buildSort(sortBy, sortDirection, "createdAt", Set.of("createdAt", "username", "operationType"))
        );
        if (username == null || username.isBlank()) {
            return logs;
        }
        return logs.stream().filter(log -> username.equals(log.getUsername())).toList();
    }

    @Override
    public SystemConfig save(String key, String value, String description) {
        SystemConfig config = systemConfigRepository.findByConfigKey(key).orElseGet(SystemConfig::new);
        config.setConfigKey(key);
        config.setConfigValue(value);
        config.setDescription(description);
        SystemConfig saved = systemConfigRepository.save(config);
        operationLogService.log(AuthContext.getUser().getUsername(), OperationType.SYSTEM_CONFIG, "更新系统配置:" + key, null);
        return saved;
    }
}
