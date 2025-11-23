
````markdown
# Master Guide: Spring Boot Monitoring with Grafana

**Topic:** Monitoring, Observability, and Alerting  
---

## Part 1: Concepts & Architecture

### What is this stack?
The industry-standard way to monitor Java applications involves three distinct tools working together:

1.  **Spring Boot Actuator (The Reporter):**
    * Runs inside your application.
    * Exposes raw metrics (memory usage, CPU, HTTP request counts) via HTTP endpoints.
2.  **Prometheus (The Recorder):**
    * A time-series database.
    * It **"scrapes"** (polls) the Spring Boot application every few seconds to collect metrics and stores them.
3.  **Grafana (The Visualizer):**
    * A dashboard interface.
    * It queries Prometheus to visualize data into graphs and handles **alerting** (sending emails/Slack messages when thresholds are breached).

### Why use it?
* **Visibility:** See real-time health (JVM Heap, GC, CPU) instead of a "black box."
* **Troubleshooting:** Correlate errors with spikes in traffic or resource usage.
* **Proactive Alerting:** Fix issues before users report them.

---

## Part 2: Step-by-Step Implementation

### Step 1: Spring Boot Application Setup

#### A. Add Dependencies (`pom.xml`)
You need the Actuator to expose metrics and Micrometer to format them for Prometheus.

```xml
<dependencies>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-web</artifactId>
    </dependency>

    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-actuator</artifactId>
    </dependency>

    <dependency>
        <groupId>io.micrometer</groupId>
        <artifactId>micrometer-registry-prometheus</artifactId>
    </dependency>
</dependencies>
````

#### B. Configuration (`application.properties`)

Expose the endpoints so Prometheus can read them.

```properties
server.port=8888

# Expose all actuator endpoints (Crucial for /actuator/prometheus)
management.endpoints.web.exposure.include=*

# Show full details for health check
management.endpoint.health.show-details=always
```

#### C. Verification

1.  Run the App.
2.  Go to `http://localhost:8888/actuator/prometheus`.
3.  **Expected Result:** A text page full of data like `jvm_memory_used_bytes 5.234...`

-----

### Step 2: Prometheus Setup

1.  **Download:** [prometheus.io/download](https://prometheus.io/download/)
2.  **Config:** Open `prometheus.yml` (in the extracted folder) and add a scrape job.

<!-- end list -->

```yaml
scrape_configs:
  - job_name: 'spring-actuator'
    metrics_path: '/actuator/prometheus'
    scrape_interval: 5s
    static_configs:
      - targets: ['localhost:8888']  # IP:Port of your Spring Boot App
```

3.  **Run:** Execute `prometheus.exe` (Windows) or `./prometheus` (Linux/Mac).
4.  **Verify:**
    * Open `http://localhost:9090`.
    * Go to **Status -\> Targets** to ensure your Spring App is "UP".

-----

### Step 3: Grafana Setup

1.  **Download:** [grafana.com/grafana/download](https://grafana.com/grafana/download)
2.  **Run:** Execute `bin/grafana-server.exe`.
3.  **Login:** `http://localhost:3000` (Default: `admin` / `admin`).

#### A. Connect Data Source

1.  Go to **Configuration (Gear Icon) -\> Data Sources**.
2.  Click **Add data source** -\> Select **Prometheus**.
3.  **URL:** `http://localhost:9090`.
4.  Click **Save & Test**.

#### B. Create Dashboard

* **Manual:** Create a new panel and use a query like `system_cpu_usage`.
* **Import (Recommended):**
    1.  Go to **+ (Plus Icon) -\> Import**.
    2.  Find a Dashboard ID for "Spring Boot" on [Grafana.com](https://grafana.com/grafana/dashboards/) (e.g., ID `4701` or similar).
    3.  Enter the ID, select your Prometheus data source, and click **Import**.

-----

## Part 3: Alerting Configuration

To get an email when the CPU goes high:

### 1\. Configure SMTP (Email)

Edit `conf/defaults.ini` in your Grafana folder:

```ini
[smtp]
enabled = true
host = smtp.gmail.com:465
user = your-email@gmail.com
# Use an 'App Password' if using Gmail 2FA
password = your-app-password
skip_verify = true
from_address = your-email@gmail.com
```

*Restart Grafana after saving.*

### 2\. Create Notification Channel

1.  Grafana Sidebar -\> **Alerting -\> Notification channels**.
2.  **New Channel**: Name it "My Email Alert".
3.  **Type**: Email.
4.  **Addresses**: Enter target email.
5.  Click **Test** (Check your inbox).

### 3\. Add Alert to Panel

1.  Edit a Panel (e.g., CPU Usage).
2.  **Note:** Ensure the query does *not* use variables (e.g., use `system_cpu_usage` directly).
3.  **Alert Tab -\> Create Alert**.
    * **Condition:** IF `avg()` OF `query(A, 1m, now)` IS ABOVE `0.3` (30%).
4.  **Notifications:** Add "My Email Alert" channel.
5.  Save Dashboard.

-----

## Part 4: Stress Testing (Trigger the Alert)

Create a controller endpoint to artificially spike CPU usage to test the alert.

```java
@RestController
public class TestController {

    @GetMapping("/monitor")
    public String monitor() {
        // Infinite loop to spike CPU
        new Thread(() -> {
            while(true) {
                // Do nothing, just consume cycles
            }
        }).start();
        return "CPU Spike Started!";
    }
}
```

1.  Hit `http://localhost:8888/monitor`.
2.  Watch Grafana graph rise.
3.  Wait for email notification.

<!-- end list -->

```
```