package com.example.malladmin.service;

import com.example.malladmin.enums.OperationType;

public interface OperationLogService {
    void log(String username, OperationType operationType, String action, String ipAddress);
}
