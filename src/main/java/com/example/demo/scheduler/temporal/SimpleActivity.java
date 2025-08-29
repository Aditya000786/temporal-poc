package com.example.demo.scheduler.temporal;

import io.temporal.activity.ActivityInterface;
import io.temporal.activity.ActivityMethod;

@ActivityInterface
public interface SimpleActivity {
    
    @ActivityMethod
    String validateInput(String input);
    
    @ActivityMethod
    String processData(String data);
    
    @ActivityMethod
    String generateResult(String processedData);
}