# JinkraPVPban 插件

## 描述
JinkraPVPban 是一个Minecraft Paper服务器插件，用于管理玩家之间的PVP（玩家对战）。默认情况下，所有玩家都被禁止PVP，只有当玩家主动开启PVP后，才能被其他开启PVP的玩家攻击。

## 功能
- 默认禁止所有玩家的PVP
- 玩家可以使用 `/pvp on` 临时开启PVP（退出游戏前保持状态）
- 玩家可以使用 `/pvp off` 关闭PVP
- 使用 `/pvp list` 查看当前全服开启PVP的玩家
- 管理员可以使用 `/pvp admin` 命令进行高级管理
- 插件会自动保存玩家的PVP状态
- 管理员拥有豁免权，可以攻击任何玩家（可通过配置关闭）
- 支持按世界设置PVP限制（可将某些世界加入白名单或黑名单）

## 命令
- `/pvp on` - 开启个人PVP
- `/pvp off` - 关闭个人PVP
- `/pvp list` - 查看开启PVP的玩家列表
- `/pvp help` - 显示帮助信息
- `/pvp info` - 显示插件信息
- `/pvp on <player>` - (管理员) 为指定玩家开启PVP (需要管理员权限)
- `/pvp off <player>` - (管理员) 为指定玩家关闭PVP (需要管理员权限)
- `/pvp admin` - 管理员功能页面
  - `/pvp admin reload` - 重载配置文件
  - `/pvp admin toggle <player>` - 切换指定玩家的PVP状态
  - `/pvp admin enable <player>` - 为指定玩家启用PVP
  - `/pvp admin disable <player>` - 为指定玩家禁用PVP
  - `/pvp admin list` - 查看所有玩家的PVP状态
  - `/pvp admin world add <world>` - 将世界添加到PVP限制白名单
  - `/pvp admin world remove <world>` - 从PVP限制白名单移除世界
  - `/pvp admin world blacklist add <world>` - 将世界添加到PVP限制黑名单
  - `/pvp admin world blacklist remove <world>` - 从PVP限制黑名单移除世界

## 权限
- `jinkrapvpban.use` - 允许玩家使用基本PVP命令 (默认: true)
  - 包括: `/pvp on`, `/pvp off`, `/pvp list`, `/pvp help`, `/pvp info`
- `jinkrapvpban.admin` - 允许玩家使用管理员命令 (默认: op)
  - 包括: `/pvp on <player>`, `/pvp off <player>`, `/pvp admin` 子命令
- `jinkrapvpban.bypass` - 允许玩家绕过PVP限制 (默认: op)

## 命令权限说明
- 所有玩家都可以使用: `/pvp help`, `/pvp info`
- 普通玩家可以管理自己的PVP状态: `/pvp on`, `/pvp off`, `/pvp list`
- 管理员可以管理所有玩家的PVP状态: `/pvp on <player>`, `/pvp off <player>`
- 管理员可以使用高级管理功能: `/pvp admin` 及其子命令

## 配置
插件包含详细的配置文件，可自定义消息、默认设置等：
- `default_pvp_state` - 新玩家的默认PVP状态
- `admin_bypass_restriction` - 管理员是否可以绕过PVP限制
- `world_whitelist` - 应用PVP限制的世界白名单
- `world_blacklist` - 不应用PVP限制的世界黑名单
- 以及其他消息和功能设置

## 作者
插件名称：Jinkra-PVP管理插件
插件ID：JinkraPVPban
插件版本：1.0.3
作者：Jinkra
联系方式: QQ 2838812459