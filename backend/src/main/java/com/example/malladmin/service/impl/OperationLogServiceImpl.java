package com.example.malladmin.service.impl;

import com.example.malladmin.entity.OperationLog;
import com.example.malladmin.enums.OperationType;
import com.example.malladmin.repository.OperationLogRepository;
import com.example.malladmin.service.OperationLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class OperationLogServiceImpl implements OperationLogService {

    private final OperationLogRepository operationLogRepository;

    @Override
    public void log(String username, OperationType operationType, String action, String ipAddress) {
        OperationLog log = new OperationLog();
        log.setUsername(username);
        log.setOperationType(operationType);
        log.setAction(action);
        log.setIpAddress(ipAddress);
        operationLogRepository.save(log);
    }
}
