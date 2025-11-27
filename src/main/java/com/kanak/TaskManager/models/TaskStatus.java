package com.kanak.TaskManager.models;

public enum TaskStatus {
    PENDING,      // Means due date has passed (computed dynamically, not stored)
    IN_PROGRESS,  // Task is being worked on (default on creation)
    DONE          // Task is completed
}

