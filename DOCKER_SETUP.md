# Chakra ERP - Docker Infrastructure Setup

This Docker Compose configuration provides a complete infrastructure stack for the Chakra ERP microservices ecosystem.

## 🚀 Quick Start

```bash
# Start all services
docker-compose up -d

# View logs
docker-compose logs -f

# Stop all services
docker-compose down

# Stop and remove volumes
docker-compose down -v
```

## 📋 Services Overview

### Core Infrastructure

| Service | Container Name | Port | Description |
|---------|---------------|------|-------------|
| **PostgreSQL** | `chakra-postgres` | 5432 | Primary database for all microservices |
| **Redis** | `chakra-redis` | 6379 | Caching and session storage |
| **Kafka** | `chakra-kafka` | 9092 | Message streaming platform |
| **Zookeeper** | `chakra-zookeeper` | 2181 | Kafka coordination service |

### Management & Monitoring

| Service | Container Name | Port | Description |
|---------|---------------|------|-------------|
| **pgAdmin** | `chakra-pgadmin` | 8082 | PostgreSQL database management |
| **Kafka UI** | `chakra-kafka-ui` | 8081 | Kafka cluster management |
| **Prometheus** | `chakra-prometheus` | 9090 | Metrics collection |
| **Grafana** | `chakra-grafana` | 3000 | Metrics visualization |
| **Elasticsearch** | `chakra-elasticsearch` | 9200 | Log storage and search |
| **Kibana** | `chakra-kibana` | 5601 | Log visualization |
| **Jaeger** | `chakra-jaeger` | 16686 | Distributed tracing |
| **MinIO** | `chakra-minio` | 9000/9001 | Object storage |

## 🔧 Configuration

### Database Configuration
- **Database**: `chakra_erp`
- **Username**: `chakra_user`
- **Password**: `chakra_secure_password_123`

### Redis Configuration
- **Password**: `chakra_redis_password_123`

### pgAdmin Access
- **URL**: http://localhost:8082
- **Email**: admin@chakraerp.com
- **Password**: chakra_admin_123

### Grafana Access
- **URL**: http://localhost:3000
- **Username**: admin
- **Password**: chakra_grafana_123

### MinIO Access
- **Console**: http://localhost:9001
- **API**: http://localhost:9000
- **Username**: chakra_minio_user
- **Password**: chakra_minio_password_123

## 🏗️ Microservices Port Allocation

| Service | Port | Description |
|---------|------|-------------|
| Auth Service | 8061 | Authentication & authorization |
| User Service | 8062 | User management |
| Inventory Service | 8063 | Product & inventory management |
| Order Service | 8064 | Order processing |
| Payment Service | 8065 | Payment processing |
| Notification Service | 8066 | Email, SMS, push notifications |
| API Gateway | 8080 | Central API gateway |

## 📊 Monitoring Setup

### Prometheus Targets
The Prometheus configuration automatically scrapes metrics from:
- All Chakra ERP microservices (ports 8061-8066)
- Infrastructure services (PostgreSQL, Redis, Kafka, Elasticsearch)

### Grafana Dashboards
Import the following dashboards:
1. **Spring Boot Metrics** - For microservice monitoring
2. **PostgreSQL** - For database performance
3. **Redis** - For cache performance
4. **Kafka** - For message queue monitoring

### Log Aggregation
- **Elasticsearch**: Stores all application logs
- **Kibana**: Visualizes and searches logs
- **Logstash**: (Optional) Log processing pipeline

## 🔐 Security Considerations

### Production Deployment
Before deploying to production:

1. **Change all default passwords**
2. **Enable SSL/TLS for all services**
3. **Configure proper firewall rules**
4. **Use secrets management**
5. **Enable authentication for monitoring tools**

### Environment Variables
Create a `.env` file for sensitive configuration:

```env
# Database
POSTGRES_PASSWORD=your_secure_password
POSTGRES_USER=your_username

# Redis
REDIS_PASSWORD=your_redis_password

# Monitoring
GRAFANA_ADMIN_PASSWORD=your_grafana_password
PROMETHEUS_RETENTION=30d

# MinIO
MINIO_ROOT_USER=your_minio_user
MINIO_ROOT_PASSWORD=your_minio_password
```

## 🚨 Troubleshooting

### Common Issues

1. **Port Conflicts**
   ```bash
   # Check which ports are in use
   netstat -tulpn | grep :5432
   ```

2. **Memory Issues**
   ```bash
   # Check Docker memory usage
   docker system df
   docker system prune
   ```

3. **Service Health Checks**
   ```bash
   # Check service status
   docker-compose ps
   
   # View specific service logs
   docker-compose logs chakra-postgres
   ```

### Service Dependencies
Services start in this order:
1. Zookeeper
2. PostgreSQL, Redis, Elasticsearch
3. Kafka
4. All other services

## 📈 Scaling

### Horizontal Scaling
```bash
# Scale specific services
docker-compose up -d --scale kafka=3
docker-compose up -d --scale elasticsearch=3
```

### Resource Limits
Add resource limits to services in production:

```yaml
services:
  postgres:
    deploy:
      resources:
        limits:
          memory: 2G
          cpus: '1.0'
        reservations:
          memory: 1G
          cpus: '0.5'
```

## 🔄 Backup & Recovery

### Database Backup
```bash
# Backup PostgreSQL
docker exec chakra-postgres pg_dump -U chakra_user chakra_erp > backup.sql

# Restore PostgreSQL
docker exec -i chakra-postgres psql -U chakra_user chakra_erp < backup.sql
```

### Volume Backup
```bash
# Backup volumes
docker run --rm -v chakra-postgres_data:/data -v $(pwd):/backup alpine tar czf /backup/postgres_backup.tar.gz -C /data .
```

## 📚 Additional Resources

- [Docker Compose Documentation](https://docs.docker.com/compose/)
- [PostgreSQL Documentation](https://www.postgresql.org/docs/)
- [Redis Documentation](https://redis.io/documentation)
- [Kafka Documentation](https://kafka.apache.org/documentation/)
- [Prometheus Documentation](https://prometheus.io/docs/)
- [Grafana Documentation](https://grafana.com/docs/)
