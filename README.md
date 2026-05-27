
## 快速开始

### 前置条件
1. Java 17+
2. MySQL 8.0+
3. Redis
4. RocketMQ

### 安装步骤

1. **克隆项目**
```bash
git clone <your-repo-url>
cd demo
```

2. **初始化数据库**
```bash
mysql -u root -p < src/main/resources/schema.sql
```

3. **修改配置**
编辑 `src/main/resources/application.properties`：
- 数据库密码
- Redis密码（如果有）
- RocketMQ地址

4. **启动RocketMQ**
```bash
# 进入RocketMQ目录
cd C:\wuyan\rocketmq-dashboard

# 启动NameServer
start mqnamesrv.cmd

# 启动Broker
start mqbroker.cmd -n localhost:9876
```

5. **启动Redis**
```bash
redis-server
```

6. **运行项目**
```bash
mvn spring-boot:run
```
