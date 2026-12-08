# SCNUOJ-backend-java

华南师范大学 ACM 算法竞赛集训队开发的在线评测系统，面向算法竞赛与日常训练。本仓库基于原团队项目进行功能维护与个人迭代，引入 AI 智能训练能力。

**项目选型：** Java 17 + Spring Cloud + Spring Boot + Consul + MySQL + MyBatis-Plus + Redis + Nginx + Vue 3 + TypeScript + Gemini

### 项目概况

- 采用微服务架构，基于 Spring Cloud + Consul 实现服务注册与发现，支持评测节点动态扩展。
- 基于 Redis List 实现任务缓冲与负载均衡调度，结合多线程并发处理，提高评测效率与系统吞吐能力。
- 集成 Go-Judge 与 WASM 评测机制，支持多语言、多评测模式及跨平台评测，采用 SIM 算法实现代码相似性检测。
- 基于 Redis ZSet、Hash 与 MySQL 窗口函数实现排行榜维护及成绩统计，通过 SSE 实时推送榜单更新，支持封榜与赛后补题。
- 集成 Gemini AI Agent，基于 Tool Calling 实现智能代码诊断、赛后复盘及个性化训练分析。
- 基于 Vue 3 + TypeScript 实现前后端分离，结合 Pinia、Vue Router、Axios 完成状态管理、路由管理及接口交互。
- 集成用户管理、题库管理、竞赛管理、气球派发、代码打印、座位生成、工作分配、滚榜及获奖派发等功能。
- 提供 Docker 与 Docker Compose 容器化部署方案，支持服务编排与快速部署。

### 部署

项目仍在持续迭代中，暂未发布稳定版本。

```bash
git clone https://github.com/RenChengHuang/SCNUOJ-backend-web-main
```

以上为原项目部署流程，执行前请确认当前分支脚本及配置兼容性。启用 AI 功能需在服务端配置 Gemini API Key，自行提交key。

**前端项目仓库：** [SCNUOJ_vue-frontend-main](https://github.com/RenChengHuang/SCNUOJ_vue-frontend-main)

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
    </td>
  </tr>
</table>
