package com.example.demo.scheduler.temporal;

import io.temporal.workflow.WorkflowInterface;
import io.temporal.workflow.WorkflowMethod;

@WorkflowInterface
public interface SimpleWorkflow {
    
    @WorkflowMethod
    String processSimpleTask(String input);
}