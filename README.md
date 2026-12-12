## 类似于麦当劳的外卖点餐系统

### 开源许可证

除另有声明外，本仓库的原创代码采用 [GNU 通用公共许可证第 3 版](LICENSE)（`GPL-3.0-only`），允许商用、修改和再分发。

- 对外分发受本许可证约束的修改版时，须保留版权和许可声明，标明修改及日期，并继续按 GPLv3 授权。
- 分发 APK、JAR 等二进制版本时，须按照许可证第 6 条提供对应的源代码。
- 仅通过网络提供服务且没有向用户分发程序副本时，通常无需向用户提供服务端源码。

第三方依赖和素材适用各自的许可条款。完整条款见 [LICENSE](LICENSE)。

### 项目结构

```plaintext
├── README.md
├── LICENSE               # GNU GPLv3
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

### 账号和订单升级说明

- 建议先备份数据库，再同步更新两个后端。两个服务应指向同一套业务表。当前配置使用 Hibernate 自动更新表结构。若数据库由迁移脚本维护，请先为订单明细增加可空的商品名和图片地址，为菜单增加可空的原价，并核对两个服务使用的套餐明细表 `ComboItems` 及旧 `items` 列。实际表名和列名以项目的 Hibernate 命名策略为准。
- 新订单按购买时的单价、数量、名称和图片地址显示。旧订单缺少商品快照时，详情接口按商品类型和编号查找。商品已经删除且没有快照时，只能保留原有的成交金额和数量。
- 待付款的订单可模拟支付一次。已付款后由商家依次接单、制作、配送、完成。完成和取消都是终态。演示环境不执行扣款、退款或开票。
- 升级后需重新登录。密码变更会使该账号的旧令牌失效。Android 和 uni-app 顾客端可使用同一手机号和密码。旧 Android 账号如无法在 uni-app 登录，请先在新版 Android 端登录一次以完成凭据迁移。
- 顾客可在注册时选填邮箱。找回密码仅向已登记邮箱发信。验证码有效期为 5 分钟，60 秒内不重复发送，最多允许 5 次输入错误。验证码保存在单个服务进程内，重启后失效，多实例部署前应迁移到共享存储。
- 两套管理端均使用工号登录。员工账号由管理员开通和重置密码。帮助页提供本地操作说明。当前没有接入微信授权登录、在线客服及地址簿服务。

### 运行检查

在 `BackEnd` 和 `BackEndForAdmin` 目录分别执行 `sh ./mvnw clean test`。测试使用内存 H2 数据库，不需要生产凭据。

在 `FrontEnd` 目录执行以下命令。

```sh
npm ci
npm audit
npx ng test --watch=false
npx ng build
```

在项目根目录执行 `node --test TakeoutOrderingSystem/tests/*.mjs` 检查顾客端的订单展示、会话失效和支付防重复逻辑。两套 uni-app 的完整运行验证需使用 HBuilderX。

在 `Android App` 目录配置好 Android SDK 后执行 `sh ./gradlew :app:testDebugUnitTest :app:assembleDebug`。模拟器默认通过 `10.0.2.2` 访问本机服务。真机使用时需设置可访问的 HTTPS 服务地址。
