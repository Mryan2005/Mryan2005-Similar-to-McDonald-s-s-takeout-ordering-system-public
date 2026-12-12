## 类似于麦当劳的外卖点餐系统

### 项目结构

```plaintext
├── README.md
├── Android App           # 安卓 App
│—— BackEnd               # 后端
│—— FrontEnd              # 前端
|—— TakeoutOrderingSystem # uni前端（用户端）
|—— TakeoutOrderingSystemAdmin # uni前端（商家端）
│── Database              # 数据库表
│── .github
│──|── workflows          # CI/CD
│──|──|── android-ci.yml  # 构建文件，打包app，后端的jar，前端的dist
```

### 运行环境

- Android API 35 + Java 17
- Spring Boot 3.5.16 + Java 21
- MySQL
- Angular 21
- Node.js 24 LTS
- Maven

### 安全更新与部署

- 两个后端分别配置独立的 `JWT_SECRET`，每个使用至少 32 字节的密码学随机值。新版令牌区分顾客和员工，升级后所有客户端都需重新登录。订单接口和管理接口使用 `Authorization: Bearer <token>`。
- 两端配置 `JDBC_URL`、`DB_USERNAME` 和 `DB_PASSWORD`。用户端另需 `R2DBC_URL`、`MAIL_HOST`、`MAIL_USERNAME` 和 `MAIL_PASSWORD`，可用 `MAIL_PORT` 修改默认端口 587。
- 只有管理端会在员工表为空时创建管理员。首次启动时设置 `INITIAL_ADMIN_PHONE` 和 `INITIAL_ADMIN_PASSWORD`，创建成功后移除这两个环境变量。
- 旧账号成功登录后，服务端自动将旧密码摘要升级为 PBKDF2-HMAC-SHA256。部署前请备份数据库，确认顾客和员工表的密码字段至少可保存 65 个字符，盐字段至少可保存 24 个字符。保留了现有客户端的预哈希协议，生产环境仍需使用 HTTPS。
- `CORS_ALLOWED_ORIGINS` 接受逗号分隔的完整来源（协议、域名和端口），默认只允许 localhost 的 4200、5173 和 8080 端口。部署时填写实际前端来源，同时更新客户端中用于本地调试的 API 地址。
- 服务端按数据库单价计算订单商品总额，不接受客户端指定的成交价。现有示例支付流程仅更新订单状态，接入真实支付前必须由支付服务端确认收款。

### 运行检查

在 `BackEnd` 和 `BackEndForAdmin` 目录分别执行 `sh ./mvnw clean test`。测试使用内存 H2 数据库，不需要生产凭据。

在 `FrontEnd` 目录执行以下命令。

```sh
npm ci
npm audit
npx ng test --watch=false
npx ng build
```
