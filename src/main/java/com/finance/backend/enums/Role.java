package com.finance.backend.enums;

public enum Role {
    VIEWER,    // Can only view dashboard data
    ANALYST,   // Can view records and access insights/summaries
    ADMIN      // Full access: manage records and users
}
