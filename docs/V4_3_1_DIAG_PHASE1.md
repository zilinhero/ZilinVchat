# v4.3.1-diag-phase1 (145)

基线：用户提供的 v4.3.0 (144)，归档注释 eff85b3b687f44588c325b677d8146ae1787c1d9。

## Scope

- 延续原有「关于 → 兼容性诊断」及首页入口，沿用同空间 DiagnosticsBridge，仅微信主进程写入；记录固定状态码、累计计数与最后观测的流程事件。既有的构建适配器、Hook 目标、拦截策略、统计开关与上传逻辑保持不变。
- 将一次性启动快照扩展为事件触发的快照刷新；单线程合并，约 2 秒写入间隔，不轮询，不上传，进程结束前尚未落盘的尾部事件可能丢失。新进程从零开始，旧版本或构建不匹配不显示运行计数。报告不是实时进程探测。
- 语音转发：设置请求、时长依赖、预检、核心/子 Hook 安装、长按语音识别、菜单注入、点击、源获取、联系人选择、录音启动、上传 Hook 命中、载荷替换或失败。收藏语音走相同后续流程，独立记录请求。VOICE_PAYLOAD_SUBMITTED 不证明消息送达。
- 防撤回：动态发现、安装、回调命中、自己撤回放行、未知方向放行及固定原因、已选择拦截、提示插入。REVOKE_BLOCKED 不证明界面最终状态。
- 热更新：仅检查当前微信 dataDir 下 tinker 目录是否存在；不能证明补丁正在运行，也不能证明没有其他更新机制。
- 导出：复制报告或通过 MediaStore 保存 UTF-8 TXT 到 Downloads，不增加权限。报告仅包含设备型号、系统、空间、构建、PID、技术状态与计数；不保存聊天、文件路径、联系人、账号、消息 ID 或语音数据，不自动上传。

## 验收（先 Play 3202，再 CN/OEM 3220）

1. 安装候选版，在 LSPosed 确认作用域及启用状态，强制结束微信后重新打开，等待 10 秒。
2. 在关于页打开诊断；核对版本、适配器、当前构建和运行快照匹配；语音、防撤回未测试时相关命中计数应为 0。
3. 长按接收的普通语音，转发给测试账号并在对端播放；等待 3 秒，返回诊断刷新。检查 VOICE_LONG_PRESS_VOICE_FOUND、VOICE_MENU_READY、VOICE_MENU_CLICK、VOICE_SOURCE_READY、VOICE_PICKER_SELECTED、VOICE_UPLOAD_HIT、VOICE_PAYLOAD_SUBMITTED。
4. 再测试一次取消联系人选择；应观察 VOICE_PICKER_CANCELLED，不能增加 PAYLOAD_SUBMITTED。
5. 测试收藏语音转发，检查 VOICE_FAVORITE_REQUEST 和后续链路；测试一条不同编码的语音。
6. 使用另一测试账号向本人发消息并撤回，检查 REVOKE_HOOK_INSTALLED、REVOKE_CALLBACK、REVOKE_BLOCKED；本人撤回自己的消息，检查 REVOKE_SELF，确认仍可正常撤回。
7. 测试禁用两个功能、重启微信、刷新；检查状态和本进程计数重置。测试模块 App 与微信主空间/私密空间分别对应，不混用。
8. 复制并导出 TXT，检查完整中文及计数，不包含聊天内容、标识、文件路径。可检查设备 Downloads 文件。
9. 故障用户优先只启用 ZilinVchat，复现后不重启微信，等待至少 3 秒，导出 TXT。若报告仍不更新，抓取 logcat 作为后备。

## 本地校验

- Java 17 语法解析（全部 Java 源文件）；RuntimeProbeSelfTest、DiagnosticSnapshotMatchSelfTest 通过。
- 当前环境没有 Android SDK / Gradle 依赖缓存，未完成 assembleDebug、签名或真实设备回归。该包为开发候选，不是 Final。
