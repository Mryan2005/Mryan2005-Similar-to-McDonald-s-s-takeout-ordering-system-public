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
- Spring Boot 3.4.5 + Java 21
- MySQL
- Angular
- Node.js
- Maven
