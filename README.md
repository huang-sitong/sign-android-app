# SignSystem - Android 课堂签到系统

一个基于 Android 的课堂签到管理系统，支持教师发布签到任务和学生在线签到，实现课堂考勤的数字化管理。

## 功能特性

### 教师端
- **发布签到任务**：输入课程 ID、选择起止日期和时间，一键生成签到码
- **查询学生签到率**：根据学生 ID 和课程 ID 查询单个学生的出勤率
- **查询课堂签到情况**：查看某门课程所有签到任务的详细签到数据

### 学生端
- **签到**：输入教师提供的签到码完成签到

### 通用功能
- 用户注册与登录
- 基于角色（教师/学生）的界面自动跳转
- 登录状态持久化（自动登录）

## 技术栈

| 类别 | 技术 |
|------|------|
| 语言 | Java |
| 最低 SDK | Android 11 (API 30) |
| 网络请求 | Retrofit 2.6.4 + OkHttp 3.12.13 |
| JSON 解析 | Gson 2.8.6 |
| UI 组件 | AndroidX AppCompat、ConstraintLayout、RecyclerView、Material Design |
| 数据存储 | SharedPreferences |
| 构建工具 | Gradle 3.5.2 |

## 项目结构

```
app/src/main/java/com/example/signsystem/
├── MainActivity.java              # 启动页，登录状态检查与跳转
├── model/                         # 数据模型
│   ├── BaseResponse.java          # 通用 API 响应封装
│   ├── User.java                  # 用户模型
│   ├── Course.java                # 课程模型
│   ├── SignTask.java              # 签到任务模型
│   ├── LoginRequest.java          # 登录请求体
│   ├── RegisterRequest.java       # 注册请求体
│   ├── PublishSignRequest.java    # 发布签到请求体
│   ├── StudentSignRequest.java    # 学生签到请求体
│   ├── StudentAttendanceResponse.java  # 学生签到率响应
│   └── ClassAttendanceItem.java   # 课堂签到条目
├── service/                       # 网络服务
│   ├── ApiService.java            # Retrofit API 接口定义
│   └── RetrofitClient.java        # Retrofit 单例客户端
├── ui/                            # 界面
│   ├── login/
│   │   ├── LoginActivity.java     # 登录页
│   │   └── RegisterActivity.java  # 注册页
│   ├── teacher/
│   │   ├── TeacherActivity.java           # 教师主页（发布签到）
│   │   ├── StudentAttendanceActivity.java # 学生签到率查询
│   │   └── ClassAttendanceActivity.java   # 课堂签到情况查询
│   └── student/
│       └── StudentActivity.java   # 学生签到页
└── utils/                         # 工具类
    ├── SPUtil.java                # SharedPreferences 工具
    └── ToastUtil.java             # Toast 提示工具
```

## API 接口

后端服务地址：`https://frp-gas.com:34814/api/`

| 接口 | 方法 | 说明 | 认证 |
|------|------|------|------|
| `/auth/register` | POST | 用户注册 | 无 |
| `/auth/login` | POST | 用户登录 | 无 |
| `/sign/publish` | POST | 发布签到任务 | Bearer Token |
| `/sign/student` | POST | 学生签到 | Bearer Token |
| `/search/attendance/student` | GET | 查询学生签到率 | Bearer Token |
| `/search/attendance/tasks` | GET | 查询课堂签到情况 | Bearer Token |

## 构建与运行

### 环境要求
- Android Studio
- JDK 7+
- Android SDK API 30

### 步骤

1. 克隆项目
   ```bash
   git clone <repository-url>
   ```

2. 使用 Android Studio 打开项目

3. 同步 Gradle 依赖

4. 连接 Android 设备或启动模拟器，点击 Run 运行

## 注意事项

- 应用使用自定义 CA 证书进行 HTTPS 通信，证书文件位于 `app/src/main/res/raw/sakura_ca.crt`
- 网络安全配置位于 `app/src/main/res/xml/network_security_config.xml`
- 时间参数格式为 `yyyy-MM-dd'T'HH:mm:ss`（LocalDateTime 格式）
