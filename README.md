# GZHUOJ-backend-java

广州大学 ACM 算法竞赛集训队开发的在线评测系统，面向算法竞赛与日常训练。本仓库基于原团队项目进行功能维护与个人迭代，引入 AI 智能训练能力。

**项目选型：** Java 17 + Spring Cloud + Spring Boot + Consul + MySQL + MyBatis-Plus + Redis + Nginx + Vue 3 + TypeScript + Gemini

### 项目概况

- 采用微服务架构，基于 Spring Cloud + Consul 实现评测节点注册与发现，支持评测节点扩展。
- 基于 Redis List 实现任务缓冲，结合节点负载与处理容量进行任务调度，支持多任务并发评测及多种评测模式。
- 原项目基于 Go-Judge 沙箱编译运行代码，引入 SIM 代码相似性检测；个人迭代补充 Windows 环境下的 WASM 本地评测。
- 原排行榜采用 Redis ZSet、Hash 维护排名与成绩明细；个人迭代通过 MySQL 窗口函数统计成绩，结合 SSE 实时更新榜单，支持封榜与赛后补题。
- 个人迭代接入 Gemini AI Agent，通过 Tool Calling 获取用户授权的近期提交、评测结果及题目限制，实现代码诊断与个性化训练建议。
- 基于 Vue 3 + TypeScript 实现题库、竞赛及用户管理等业务页面，结合 Pinia、Vue Router、Axios 完成前后端交互。
- 原项目支持多语言、多赛制、气球派发、代码打印、座位生成、工作分配、滚榜及获奖派发等功能，并提供 Docker、Docker Compose 部署方案。

### 部署

项目仍在持续迭代中，暂未发布稳定版本。

**推荐部署环境（原 Linux 方案）：** Ubuntu 22.04.4 LTS  
**机器推荐配置：** 4 核 8 GB

```bash
git clone https://github.com/RenChengHuang/GZHUOJ-backend-web-main.git
cd GZHUOJ-backend-web-main
chmod u+x build.sh
./build.sh
```

以上为原项目部署流程，执行前请确认当前分支脚本及配置兼容性。启用 AI 功能需在服务端配置 Gemini API Key，请勿提交密钥。

**项目仓库：** [前端项目](https://github.com/RenChengHuang/GZHUOJ_vue-frontend-main) · [原始后端项目](https://github.com/ChenXuRiYue/GZHUOJ-backend-java)

### 主要开发成员与贡献者

<table>
  <tr>
    <td align="center" width="33%">
      <a href="https://github.com/ChenXuRiYue"><img src="https://github.com/ChenXuRiYue.png?s=100" width="100" alt="ChenXuRiYue"/><br/><b>ChenXuRiYue</b></a><br/>
      Initiator · Backend · Frontend
    </td>
    <td align="center" width="33%">
      <a href="https://github.com/LJCzzzzZ"><img src="https://github.com/LJCzzzzZ.png?s=100" width="100" alt="LJCzzzzZ"/><br/><b>LJCzzzzZ</b></a><br/>
      Initiator · Backend
    </td>
    <td align="center" width="33%">
      <a href="https://github.com/sldpzshdwz"><img src="https://github.com/sldpzshdwz.png?s=100" width="100" alt="sldpzshdwz"/><br/><b>sldpzshdwz</b></a><br/>
      Backend
    </td>
  </tr>
  <tr>
    <td align="center">
      <a href="https://github.com/KawaiiNahida"><img src="https://github.com/KawaiiNahida.png?s=100" width="100" alt="KawaiiNahida"/><br/><b>KawaiiNahida</b></a><br/>
      Go-Judge Owner
    </td>
    <td align="center">
      <a href="https://github.com/Mikeklklkl"><img src="https://github.com/Mikeklklkl.png?s=100" width="100" alt="Mikeklklkl"/><br/><b>Mikeklklkl</b></a><br/>
      Frontend
    </td>
    <td align="center">
      <a href="https://github.com/RenChengHuang"><img src="https://github.com/RenChengHuang.png?s=100" width="100" alt="RenChengHuang"/><br/><b>RenChengHuang</b></a><br/>
      Backend · Frontend · AI Agent<br/>
      当前仓库维护与迭代
    </td>
  </tr>
</table>
