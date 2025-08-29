# Job Orchestration POC: Quartz vs Temporal

This project demonstrates two different approaches to job orchestration and scheduling:

1. **Quartz Scheduler** - Traditional job scheduling with cron expressions
2. **Temporal** - Modern workflow orchestration with fault tolerance and observability

## 🚀 Quick Start

1. **Start Services:**
   ```bash
   docker-compose up -d
   ```
   This starts MySQL, Liquibase, Temporal Server, and Temporal Web UI.

2. **Start Spring Boot Application:**
   ```bash
   mvn spring-boot:run
   ```

3. **Access Web Interfaces:**
   - **Application**: http://localhost:8080
   - **Temporal Web UI**: http://localhost:8088

## 📋 Service Overview

| Service | Port | Purpose |
|---------|------|---------|
| Spring Boot App | 8080 | Main application with APIs |
| MySQL | 3306 | Database for Quartz persistence and Temporal |
| Temporal Server | 7233 | Temporal workflow engine |
| Temporal Web UI | 8088 | Temporal monitoring dashboard |

---

## 🔄 Quartz Scheduler

### Features Demonstrated

1. **Simple Recurring Jobs** - Runs every 30 seconds
2. **Parameterized Jobs** - Email jobs with custom data
3. **Cron-based Jobs** - Complex scheduling patterns
4. **Job Management API** - Start, pause, resume jobs
5. **Persistent Job Store** - Jobs survive application restarts

### Job Types

#### 1. Simple Job
- **Schedule**: Every 30 seconds
- **Purpose**: Basic recurring task demonstration
- **Class**: `SimpleJob.java`

#### 2. Email Job
- **Schedule**: Every 2 minutes
- **Purpose**: Demonstrates job data passing
- **Features**: Custom email parameters
- **Class**: `EmailJob.java`

#### 3. Data Processing Job
- **Schedule**: Daily at 2:30 AM (+ demo version every minute)
- **Purpose**: Simulates batch data processing
- **Class**: `DataProcessingJob.java`

### API Endpoints

```bash
# Get all scheduled jobs
GET /api/quartz/jobs

# Trigger a job manually
POST /api/quartz/trigger/simpleJob

# Pause a job
POST /api/quartz/pause/emailJob

# Resume a job
POST /api/quartz/resume/emailJob
```

### Configuration Highlights

```yaml
spring:
  quartz:
    job-store-type: jdbc          # Persistent storage
    jdbc:
      initialize-schema: always   # Auto-create tables
    properties:
      org.quartz:
        scheduler:
          instanceName: MyScheduler
        jobStore:
          class: org.quartz.impl.jdbcjobstore.JobStoreTX
          isClustered: false      # Single instance
        threadPool:
          threadCount: 10         # Concurrent job execution
```

### Pros and Cons

**✅ Pros:**
- Simple to understand and implement
- Excellent for time-based scheduling
- Mature, battle-tested technology
- Great IDE and tooling support
- Low learning curve

**❌ Cons:**
- Limited workflow orchestration
- No built-in retry/error handling
- Difficult to handle complex dependencies
- Limited observability
- No automatic compensation patterns

---

## 🌊 Temporal Workflows

### Features Demonstrated

1. **Simple Workflow** - Basic activity orchestration
2. **Complex Order Processing** - Multi-step business process
3. **Automatic Retries** - Configurable retry policies
4. **Compensation Patterns** - Automatic rollback on failures
5. **Workflow Visibility** - Full execution history and debugging

### Workflow Types

#### 1. Simple Workflow
- **Purpose**: Basic workflow with validation → processing → result
- **Activities**: `validateInput`, `processData`, `generateResult`
- **Timeout**: 2 minutes per activity
- **Files**: `SimpleWorkflow.java`, `SimpleWorkflowImpl.java`

#### 2. Order Processing Workflow
- **Purpose**: Complete e-commerce order processing
- **Steps**:
  1. Validate order
  2. Check inventory
  3. Process payment
  4. Reserve inventory
  5. Create shipment
  6. Send confirmation
  7. Update order status
- **Features**: Automatic compensation on failures
- **Timeout**: 5 minutes per activity, 30 minutes total
- **Files**: `OrderProcessingWorkflow.java`, `OrderProcessingWorkflowImpl.java`

### API Endpoints

```bash
# Start simple workflow
POST /api/temporal/simple-workflow
{
  "input": "test data"
}

# Start order processing workflow
POST /api/temporal/order-workflow
{
  "orderId": "ORD-001",
  "customerId": "CUST-123",
  "productId": "PROD-456",
  "quantity": 2,
  "amount": 199.99
}

# Check workflow status
GET /api/temporal/workflow/{workflowId}/status
```

### Compensation Example

If payment succeeds but shipment fails, the workflow automatically:
1. Releases reserved inventory
2. Refunds the payment
3. Returns failure status with details

### Configuration Highlights

```yaml
temporal:
  client:
    target: localhost:7233        # Temporal server
  worker:
    namespace: default           # Workflow namespace
    task-queue: my-task-queue   # Worker task queue

# Activity retry configuration
RetryOptions:
  initialInterval: 1s           # First retry after 1s
  maximumInterval: 10s         # Max retry interval
  backoffCoefficient: 2.0      # Exponential backoff
  maximumAttempts: 3           # Max retry attempts
```

### Pros and Cons

**✅ Pros:**
- Excellent for complex workflows
- Built-in fault tolerance and retries
- Automatic compensation patterns
- Rich observability and debugging
- Handles long-running processes well
- Versioning support for workflow evolution

**❌ Cons:**
- Steeper learning curve
- Additional infrastructure complexity
- Overkill for simple scheduled tasks
- Less mature ecosystem compared to Quartz
- Resource intensive for simple use cases

---

## 📊 Comparison Matrix

| Feature | Quartz | Temporal |
|---------|--------|----------|
| **Learning Curve** | Easy | Moderate-Hard |
| **Setup Complexity** | Simple | Complex |
| **Time-based Scheduling** | Excellent | Good |
| **Workflow Orchestration** | Limited | Excellent |
| **Error Handling** | Manual | Automatic |
| **Observability** | Basic | Rich |
| **Retry Logic** | Manual | Built-in |
| **Long-running Processes** | Poor | Excellent |
| **Resource Usage** | Low | Higher |
| **Community/Ecosystem** | Large | Growing |

---

## 🛠️ Development Guide

### Adding a New Quartz Job

1. **Create Job Class:**
   ```java
   @Component
   public class MyNewJob implements Job {
       @Override
       public void execute(JobExecutionContext context) {
           // Job logic here
       }
   }
   ```

2. **Configure in QuartzConfiguration:**
   ```java
   @Bean
   public JobDetail myNewJobDetail() {
       return JobBuilder.newJob(MyNewJob.class)
               .withIdentity("myNewJob", "myGroup")
               .storeDurably()
               .build();
   }
   
   @Bean
   public Trigger myNewJobTrigger() {
       return TriggerBuilder.newTrigger()
               .forJob(myNewJobDetail())
               .withSchedule(CronScheduleBuilder.cronSchedule("0 0 12 * * ?"))
               .build();
   }
   ```

### Adding a New Temporal Workflow

1. **Define Workflow Interface:**
   ```java
   @WorkflowInterface
   public interface MyWorkflow {
       @WorkflowMethod
       String processData(String input);
   }
   ```

2. **Implement Workflow:**
   ```java
   public class MyWorkflowImpl implements MyWorkflow {
       private final MyActivity activity = Workflow.newActivityStub(
           MyActivity.class,
           ActivityOptions.newBuilder()
               .setStartToCloseTimeout(Duration.ofMinutes(5))
               .build()
       );
       
       @Override
       public String processData(String input) {
           return activity.process(input);
       }
   }
   ```

3. **Register in TemporalConfiguration:**
   ```java
   worker.registerWorkflowImplementationTypes(MyWorkflowImpl.class);
   ```

---

## 🧪 Testing the POCs

### Test Quartz Jobs

```bash
# List all jobs
curl http://localhost:8080/api/quartz/jobs

# Trigger a job manually
curl -X POST http://localhost:8080/api/quartz/trigger/simpleJob

# Pause a job
curl -X POST http://localhost:8080/api/quartz/pause/emailJob
```

### Test Temporal Workflows

```bash
# Start simple workflow
curl -X POST http://localhost:8080/api/temporal/simple-workflow \
  -H "Content-Type: application/json" \
  -d '{"input": "Hello Temporal"}'

# Start order workflow
curl -X POST http://localhost:8080/api/temporal/order-workflow \
  -H "Content-Type: application/json" \
  -d '{
    "orderId": "ORD-001",
    "customerId": "CUST-123", 
    "productId": "PROD-456",
    "quantity": 2,
    "amount": 199.99
  }'
```

### Monitor in Temporal Web UI

1. Open http://localhost:8088
2. View workflow executions
3. Inspect activity details
4. Check retry attempts
5. View workflow history

---

## 🎯 Use Case Recommendations

### Choose Quartz When:
- Simple time-based job scheduling
- Cron-like requirements
- Existing Spring Boot applications
- Low complexity workflows
- Limited infrastructure budget
- Traditional batch processing

### Choose Temporal When:
- Complex multi-step workflows
- Long-running business processes
- Need for automatic compensation
- Rich observability requirements
- Microservices orchestration
- Event-driven architectures
- Fault-tolerant distributed systems

---

## 🚀 Production Considerations

### Quartz in Production
- Enable clustering for high availability
- Monitor job execution metrics
- Configure appropriate thread pool sizes
- Set up alerting for failed jobs
- Regular database maintenance

### Temporal in Production
- Deploy Temporal cluster with multiple replicas
- Configure proper resource limits
- Set up monitoring and alerting
- Plan for workflow versioning
- Configure appropriate timeouts and retries

---

## 📝 Conclusion

Both Quartz and Temporal have their place in modern applications:

- **Quartz** excels at traditional job scheduling and is perfect for time-based tasks
- **Temporal** shines in complex workflow orchestration with superior fault tolerance

Choose based on your specific requirements, team expertise, and infrastructure constraints.