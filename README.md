# ZilinVchat

**我的微信我做主 · Make WeChat Yours.**

[![Telegram Group](https://img.shields.io/badge/Telegram-Join%20Community-26A5E4?style=for-the-badge&logo=telegram&logoColor=white)](https://t.me/zilinvchat)
[![QQ Group](https://img.shields.io/badge/QQ-186569587-12B7F5?style=for-the-badge&logo=qq&logoColor=white)](https://qun.qq.com/universal-share/share?ac=1&authKey=NUG3h2OBiG0g%2FCDy5FelL1X2njVsBcDu4bQ3qpryiurLFc4D7nwn3cKCFQccorQa&busi_data=eyJncm91cENvZGUiOiIxODY1Njk1ODciLCJ0b2tlbiI6IkVSSTNhOXV6endHV2lsamY4K3dGQUlOYzRxOEhJS3lqVHpxZkxFTW9EWmFaMjQ4djU4aXZZZy83WEtwMWFxV0kiLCJ1aW4iOiI5MDUyMzg4MzkifQ%3D%3D&data=UygWKvkWJdcBXIncyQiLrJhY8VMP5F5wbVpC2H9vng-YL-3xeeVmS9xnVVwd2qaN3Od917w1okO8HABtwT4Jgg&svctype=4&tempid=h5_group_info)
[![GitHub Downloads](https://img.shields.io/github/downloads/zilinhero/ZilinVchat/total?style=for-the-badge&logo=github&logoColor=white&color=2EA44F&label=GitHub%20Downloads)](https://github.com/zilinhero/ZilinVchat/releases)
[![Xposed Downloads](https://img.shields.io/github/downloads/Xposed-Modules-Repo/io.github.zilinhero.zilinvchat/total?style=for-the-badge&logo=android&logoColor=white&color=8B5CF6&label=Xposed%20Downloads)](https://github.com/Xposed-Modules-Repo/io.github.zilinhero.zilinvchat/releases)

**ZilinVchat** 是由 [zilinhero](https://github.com/zilinhero) 开发的 Android **微信增强模块**，兼容 **Vector / LSPosed**，基于 **libxposed API 102**。本项目为独立第三方作品，与微信及腾讯无官方关联。

> **兼容性说明：** 开发环境为 Pixel 9 Pro / Android 17 / Vector-LSPosed。通过构建指纹识别指定 Google Play、国内 / 官网及 OEM 微信构建；未知构建停止安装增强 Hook，保留设置。

| 微信版本 | versionCode |
|---|---:|
| Google Play 8.0.79 | 3183 |
| Google Play 8.0.80 | 3202 |
| 国内 / 官网 8.0.80 | 3220 |
| OEM 8.0.80（指定渠道样本） | 3220 |

以上为已登记的适配构建，不同构建的功能可用性以实际适配为准。详情：[多版本架构](docs/COMPATIBILITY.md) · [新版本适配指南](docs/ADAPTATION_GUIDE.md)。

### 微信版本选择建议

ZilinVchat 优先推荐使用 Google Play 版微信。

国内版及 OEM 版微信可能通过热更新改变实际运行环境，即使版本号未发生变化，也可能导致模块部分功能失效。Google Play 版受到更严格的代码更新机制约束，理论上具有更好的兼容稳定性，也是 ZilinVchat 的主要开发和测试平台。

**当前推荐版本：WeChat 8.0.80（3202）Google Play 版。**

国内版及 OEM 版仍提供兼容支持。如果目前所有功能均正常，无需特意更换版本。

从较高 versionCode 的微信切换至较低 versionCode 的 Google Play 版时，可以借助 LSPosed 模块 **Let Me Downgrade** 尝试直接降级覆盖安装，避免卸载原有微信。降级安装能否成功及聊天数据能否正常保留，取决于实际设备与版本的兼容性。

**更换微信版本前，请务必备份聊天记录，以防止数据丢失。**

## v4.3.2（151）正式版源码

- CN / OEM 3220：在 Application Context 就绪时选择实际运行时 ClassLoader，避免热更新环境中 Hook 绑定到不同的类对象；保留原有精确构建门控与方法映射。Play 安装路径不变。
- OEM Pixel 5 故障复现后修复，防撤回、聊天及收藏语音转发恢复；Phase 7 正常模式与重启验证由开发者确认。CN Pixel 8 的原加载器未切换场景验证通过；外部故障 CN 用户仍需复测。
- Phase 9 OEM / Play 针对性回归由开发者确认通过。关于页替换新版赞赏图，保留原资源名、点击放大及其他 UI 行为。
- 公众号全部已读已知问题本轮暂缓；不修改其业务逻辑。Final 基于 150，仅变更版本标识、赞赏图片和文档。

## v4.3.1（147）正式版源码

- 兼容性诊断新增语音转发及防撤回运行时观测：区分预检、Hook 安装、实际命中、处理结果及异常原因；关于页可刷新、复制或导出 TXT，不自动上传。诊断为最近进程快照，不代表实时运行或对端收件成功；热更新目录仅为线索。
- 精确时间与头像间距近（0dp）、中（2dp，默认）、远（6dp）；历史消息可只显示时间，保留到分/秒与原生聚合时间独立控制。
- 新公共导出统一至 `Download/ZilinVchat/`，语音 WAV 在 `Voice/`，聊天记录 TXT 在 `Chat/`，诊断报告 TXT 在 `Logs/`；不迁移旧文件，不改变微信原生下载。
- Play 3202 / Pixel 9 Pro / Android 17、CN 3220 / Pixel 8 / Android 16、OEM 3220 / Pixel 5 / Android 12 的诊断正常流程已验证；本轮新增功能专项回归由开发者确认通过。未收到 Phase 4 独立日志，未验证故障用户环境或重新回归 Play 3183。
- 基于已验收的 146，仅更新版本标识与文档。

## v4.3.0（144）正式版

- 消息时间自定义：独立控制精确时间与原生聚合时间；精确到分/秒、头像上/下方、低/中/高三档显眼程度。修改并同步后重启微信生效。
- 修复带引用消息的左滑引用，引用当前外层消息而非内嵌原消息。
- 新增独立右滑转发开关（默认关闭），松手后进入原生转发选择流程，不自动选人或发送；语音依赖既有语音转发功能。
- 左右滑支持文字、图片、语音、视频、带引用消息及表情消息（原生菜单需提供对应动作）；保留原有身份核验、振动和防误触规则。
- 新增功能仅适用于三个已登记的 8.0.80 精确构建；Play 3183 不新增支持。Play 3202 28/28、CN/OEM 各 20/20、表情专项 12/12 已由开发者确认。

## v4.2.0（137）正式版

本版新增及优化：

- 精简设备登录横幅：标题栏图标保留原生点击入口。
- 每条消息显示准确时间：头像下显示时间，精确到秒；兼容已验证的消息类型。
- 禁用双击拍一拍；圆角头像（聊天列表及详情）。
- 左滑消息引用：文字、图片、语音、视频，保留微信原生引用。
- 自动查看原图：可能增加流量消耗。
- 保存语音：长按保存 WAV 至 Download/ZilinVchat/Voice/，文件为明文；原始音频不变。
- 兼容性诊断：关于页查看和复制本地技术报告，不自动上传。
- 收藏语音转发：详情页先播放一次，再长按转发；校验当前收藏文件和原生发送目标。

- 设备登录图标跟随微信标题栏颜色，适配深浅色模式。
- 清理开发定位及采样代码，保留必要的运行诊断。

RC1 和 RC2 真机验收由开发者确认通过。Play RAW OPUS 已专项验证，其他样本仍待补测；已知限制及发布核验事项见 [发布清单](PUBLIC_RELEASE_CHECKLIST.md) 与 [第三方声明](THIRD_PARTY_NOTICES.md)。

## v4.1.0（78）正式版

- 新增 OEM 微信 8.0.80（3220）指定构建适配（OPPO / vivo 用户提供的样本），独立 `OEM_8080` 指纹路由，15 项核心功能全部开放并完成分阶段真机验收。
- 修复该 OEM 构建冷启动后全部已读偶发预检失败，保留九个会话存储捕获 Hook、微信原生已读调用及安全校验。
- Phase 4 专项真机验收 20/20 通过；日志确认语音原生发送流程、时长设置、防撤回及提示、单聊导出、全部已读结果。其他场景以开发者验收为依据。
- 原有三个构建、使用统计及设置保持不变；未知构建继续保护。仅支持表内精确指纹，不代表所有 OPPO / vivo 渠道包均已适配。
- 正式源码保留已验收业务逻辑，更新发布标识、文档和离线检查入口；正式签名 APK 仍需本地构建及覆盖安装确认。详见 [发布清单](PUBLIC_RELEASE_CHECKLIST.md)。

## v4.0.0（72）正式版

- 官网微信 8.0.80（3220）与现有国内版适配指纹一致，复用 CN_8080；Pixel 5 / Android 12 的全功能测试由开发者确认通过。
- 语音转发菜单增加原生风格图标，取消固定显示延迟，并优化菜单宽度及间距。
- 好友资料页 WXID 入口改为低对比度原生风格，保留查看及复制流程。
- 隐藏桌面图标补充 Android 可能保留应用详情入口的说明，底层实现不变。
- 本正式源码基于通过开发者 28/28 项验收的 v4.0.0-rc1（71），仅更新版本标识及发布文档；正式 APK 仍需本地签名构建及覆盖安装确认。详见 [发布清单](PUBLIC_RELEASE_CHECKLIST.md)。历史开发记录见 [CHANGELOG](CHANGELOG.md)。

## v3.1.1 热修复（65）

- 修复微信前后台切换后真实背景模糊控件边框及材质异常；窗口恢复时重建模糊节点，独立绘制玻璃材质。
- 全部已读按钮随会话列表显隐在绘制前更新，取消 700/1200ms 定时轮询；Activity 暂停时立即隐藏，返回后随界面绘制恢复。
- RC1 八项、RC2 九项真机验收由开发者确认通过。Play 3202 / Android 17 日志确认原生模糊恢复、按钮显隐及已读入口；RC2 点击时无待处理未读。其他两个已支持构建保留原适配，未进行本热修复独立回归；旧系统兼容模糊仍待验证。
- 正式源码仅更新版本标识及发布文档，保留 RC2 功能代码。详见 [v3.1.1 发布清单](docs/V3_1_1_RELEASE_CHECKLIST.md)。

## v3.1.0 更新

- 兼容性诊断：设置首页和关于页可查看、刷新、复制当前安装构建与最近启动报告，区分实际版本、构建指纹、适配器和功能预检状态。历史快照不等同于实时运行证明。
- 防撤回：保留原默认灰色系统提示，新增自定义提示内容，留空恢复默认；不改变原撤回拦截逻辑。
- 悬浮底部导航：六种预设（原有、胶囊、描边、独立四按钮、仿玻璃、真实背景模糊），可隐藏文字并居中图标，保留原生按钮和未读红点。可调整圆角、边框、阴影、背景不透明度和颜色，支持预览与重置。
- 全部已读：五种预设，文字/图标/图文三种内容，独立调整材质、颜色、大小、位置及不透明度；保留原生已读调用与结果验证。
- 两类玻璃控件共享渲染组件。真实背景模糊在支持原生 backdrop API 的 Android 17 测试设备上已验证；Android 12 及以上的局部 GPU 兼容路径尚未真机验收，不支持或失败时回退仿玻璃。Android 10–11 使用回退样式。没有实现光学折射；建议真实模糊时整体不透明度为 100%，单独调节背景不透明度。
- 新外观默认保持原有样式；修改设置并同步后重启微信生效。设置页预览已做更新节流。
- RC1 三种微信构建共 18 项回归均由开发者确认通过，未单独提交 RC1 日志。正式源码仅更新版本标识与发布文档；旧系统模糊路径仍未真机验证。详见 [v3.1.0 发布清单](docs/V3_1_0_RELEASE_CHECKLIST.md)。

## v3.0.0 更新

- 新增国内微信 8.0.80（3220）独立精确构建适配。
- 修复国内3220及 Play 3202 公众号和服务号已读后重启恢复的问题，调用微信原生业务方法并验证上游计数；3183保留旧行为。
- 移除临时已读追踪、启动诊断快照及长按诊断入口，保留必要结果日志和异常保护。
- 国内版已有一次40,415条好友消息及185条群聊记录的导出测试，预期条数均写入；部分群消息发送者及未知类型解析仍有限制。
- 国内版 RC1 最终验收 21/21；正式源码仅更新版本号和发布文档，正式签名 APK 仍需本地编译并覆盖安装确认。详见 [v3.0.0 发布清单](docs/V3_0_0_RELEASE_CHECKLIST.md)。

## v2.1.0 更新

- 新增隐藏桌面图标开关，默认关闭，无需重启微信或手机；由 Android 管理当前用户空间的桌面入口状态。
- 隐藏后从 Vector/LSPosed 模块列表打开 ZilinVchat，进入「关于 ZilinVchat」关闭开关即可恢复。若管理器无法打开，可用 ADB 显式启动 `.MainActivity`（见下文）。部分 Android 10+ 系统可能补显示应用信息图标，需在框架中关闭强制显示隐藏图标的设置（若提供）；不同桌面刷新行为可能不同。本功能不隐藏系统应用信息，也不更改框架作用域。
- 桌面启动入口改用独立别名，覆盖升级后如原有桌面快捷方式消失，可从应用抽屉重新添加。恢复图标不保证还原原桌面位置。其他功能与兼容映射不变。

## v2.0.0 更新

- 精确构建识别、独立版本映射、未知构建保护；保留全部 20 项功能。
- 设置首页按七个分类组织，支持系统深色主题及参数折叠；原有配置键保持不变。
- 「关于 ZilinVchat」提供 GitHub、Telegram、QQ群（186569587，点击复制）和赞赏图片（点击放大）。
- 3202 已通过开发者 Phase 12 真机验收。正式版源码仅更新版本、QQ 群入口及文档，正式 APK 仍需编译、签名与安装确认。重要会话提醒剩余专项及大型导出压力测试按开发者决定略过。

## 功能

1. **「我」页面入口隐藏**：可分别隐藏「朋友圈」「作品」「表情」「小店与卡包」，不留空白行、不接受点击；首次进入页面时在绘制前隐藏，不影响「发现」页面。
2. **查看并复制 WXID**：在好友资料页显示、复制 WXID。
3. **默认发送原图**：选择图片时默认勾选原图。
4. **放宽九图限制**：提高单次选图数量上限（目标 99 张，实际表现视微信版本而定）。
5. **悬浮底部导航**：支持调整大小（10–200%）和整体不透明度（0–100%），六种外观预设、文字显示开关及独立材质参数。
6. **一键全部已读**：通过微信内部已读机制即时处理未读会话；按钮大小、整体不透明度及位置可调，并支持五种外观及三种内容模式。
7. **语音转发**：可以转发收到的语音，也可以将自己已发出的语音再次转发给其他联系人；使用微信原生好友选择和发送流程，正常模式下保留原语音的显示时长。
8. **语音时长伪装**：可设置显示为 1–60 秒；开启时优先于原语音时长。
9. **屏蔽「正在输入」**：阻止发送自己的输入状态。
10. **防撤回及本地提示**：保留对方尝试撤回的消息，灰色提示紧跟对应的原消息；支持自定义提示文字；自己撤回时由微信正常处理。

11. **视频默认2倍速**：打开或切换聊天视频后，等待当前原生播放器就绪并设置2倍速，保留手动调速。
12. **语音默认2倍速**：收到的语音默认2倍速播放，使用微信原生播放器，支持连续播放。

13. **隐藏会话分割线**：仅隐藏首页会话之间的横线，保留布局。
14. **隐藏置顶会话灰色背景**：浅色模式下统一会话背景，保留置顶及按压反馈；深色模式暂不修改背景。
15. **聊天条目高度**：50–150%，实际高度受头像、文字及特殊会话布局保护约束。
16. **聊天头像大小**：50–150%，等比例调整，保留未读角标。
17. **隐藏最后一条消息预览**：昵称垂直居中，保留时间及状态图标。
18. **隐藏企业微信标识**：隐藏已识别的橙色 `@企业名称` 后缀，释放昵称显示空间。
19. **聊天记录导出（TXT）**：在好友或群聊的「聊天信息」页底部，按时间范围和消息范围导出当前会话的本地历史消息至 Download/ZilinVchat/Chat/。使用微信原生样式，支持深浅色主题；非文字消息转为文字占位符并尽可能保留本地元数据。默认关闭，启用后重启微信。

20. **重要会话提醒**：在好友或群聊的「聊天信息」页标记重要会话，只要任意重要会话仍有未读消息，即按设定间隔周期性振动，全部已读后停止。支持 1–120 分钟间隔、三种振动方式、免打扰策略及名单管理，默认关闭，设置实时生效。

21. **隐藏桌面图标**：在「关于 ZilinVchat」中开关当前空间的桌面启动入口，默认关闭；无需同步框架或重启微信。部分 Android 系统可能仍保留指向应用详情的图标。
22. **参与使用统计（可关闭）**：当前沿用默认开启配置，设置入口仍隐藏，公开分发前须恢复可见控制并核验授权；每天使用微信后目标为3次成功活跃上报，仅发送规定的安装及版本统计信息，详见隐私说明。

聊天列表美化的四个开关默认关闭，两个尺寸默认100%，支持一键恢复默认。每项功能可独立开启或关闭；修改聊天列表设置并同步到框架后，需彻底结束微信进程并重新打开。

### 聊天记录导出

开启设置中的「聊天记录导出」并同步，彻底结束微信进程后重新打开。进入好友或群聊的聊天信息页，点击底部「导出聊天记录 (TXT)」，选择全部历史、最近 7/30/90 天、最近一年或自定义日期，以及全部消息（文字化）或仅文字消息。

文件以 UTF-8 TXT 写入当前 Android 用户空间的公共 Download/ZilinVchat/Chat/，同名文件不覆盖。完成后仅提示结果，不打开或分享文件。仅导出本地已有记录，不恢复已删除或未同步的消息，不导出媒体原文件。

导出功能复用微信已打开的数据库连接，仅执行读取操作，不提取或保存密钥，不上传数据。TXT 是明文，请自行保护。部分群聊媒体消息可能无法识别发送者，群专属昵称尚未适配；切换微信账号后请彻底重启微信再导出。国内版已验证一次40,415条记录导出；更大历史、账号切换等极端场景未做专项验证。详情见 [导出说明](docs/CHAT_EXPORT.md)。

### 重要会话提醒

在 ZilinVchat 设置中开启「重要会话提醒」，在好友或群聊的聊天信息页底部打开「重要会话」原生开关（启用聊天记录导出时，位于导出按钮下方）。默认每 5 分钟三连振动；可调间隔为 1–120 分钟。所有重要会话共用一个提醒周期，全部已读即停止；默认不受会话免打扰影响，但遵循系统勿扰和静音模式。设置和名单在框架连接正常、微信主进程已初始化时实时生效，无需重启微信。

后台及熄屏提醒采用按需系统唤醒调度，不持有常驻唤醒锁。Android 深度休眠和后台限制可能延迟提醒；微信进程被终止时无法继续提醒，重新打开后恢复。详见 [重要会话提醒](docs/PRIORITY_CHAT.md)。

## 运行要求

- Android 10（API 29）及以上设备及可用的 Root / Vector / LSPosed 环境。系统最低版本不等于所有系统均已真机验证。
- 兼容 **libxposed API 102** 的框架。
- 目标微信：**Google Play 8.0.79（3183）、8.0.80（3202）及国内 / 官网、OEM 8.0.80（3220）指定构建**。

模块应用 ID：`io.github.zilinhero.zilinvchat`  
Xposed 模块入口：`io.github.zilinhero.zilinvchat.ZilinModule`  
微信作用域：`com.tencent.mm`

## 安装

1. 从本项目的可信 Release 下载正式签名 APK，或通过 Android Studio 自行构建 APK。
2. 安装 **ZilinVchat**，在 Vector/LSPosed 中启用它，并将作用域设置为 **微信 `com.tencent.mm`**。
3. 打开 ZilinVchat，选择功能并确认设置已经 **成功同步到框架**。
4. 强制停止微信后重新打开，验证相应功能。

### 设置打开了，但微信中没有生效？

先检查 ZilinVchat 是否已启用、作用域是否正确，以及设置页面是否显示同步成功。若模块在微信进程中已加载，但配置同步仍异常，可尝试用 ADB 启动一次设置页面，再重新同步：

```powershell
adb shell am force-stop io.github.zilinhero.zilinvchat
adb shell am start -n io.github.zilinhero.zilinvchat/.MainActivity
```

随后在 ZilinVchat 的「关于 ZilinVchat」中点击重新同步设置，再强制停止并打开微信。此步骤只用于排查部分 Vector 环境中首次打开设置应用时的框架服务连接问题；并不意味着所有安装环境都需要 ADB。

## 从源码构建

- 使用 Android Studio 打开仓库根目录，完成 Gradle 同步。
- JDK：**17**；`compileSdk=37`，`minSdk=29`，`targetSdk=35`。
- Android Gradle Plugin：**9.4.0**；libxposed `api/service 102.0.0`。
- 在 Android Studio 中执行 **Build → Generate APKs**，或使用本地可用的 Gradle 构建工具。
- 仓库包含 Gradle Wrapper；Windows 可使用 `gradlew.bat :app:assembleRelease` 构建（正式 APK 仍需使用原签名密钥签名）。
- 正式发布前须使用单独的、长期保留的签名密钥。**不要提交**签名文件、密钥口令、私人日志或聊天数据。

## 隐私与风险

- 本模块运行于本机，部分功能需要访问微信的 UI、消息元信息、聊天数据库及本地语音文件。
- v4 起声明 `INTERNET` 权限，仅在「参与使用统计」开启时向 `https://track.hamjl.top/api/v1/events` 发送规定统计字段。本版沿用默认开启方案，但设置中的统计入口仍处于隐藏状态，用户无法通过当前设置界面关闭；公开分发前应恢复可见控制并核验授权。微信自身联网行为不受此开关约束。
- 统计使用随机安装 UUID，而非硬件或微信账号标识；关闭停止新的上报，已在途请求可能完成，历史服务器记录不会自动删除。统计只覆盖开启统计的安装实例，不等于全部用户。完整字段、保留期限与删除联系途径见[隐私说明](docs/PRIVACY.md)。
- 防撤回提示会写入微信本地消息存储；使用前建议备份重要聊天数据。
- 反馈问题时请对日志脱敏，不要公开私聊内容、联系人、WXID、语音文件、数据库或私人路径。
- 依赖微信非公开实现；微信升级后可能失效或产生兼容性风险。

详细说明见 [隐私说明](docs/PRIVACY.md) 和 [测试清单](docs/TESTING.md)。

## 反馈与社区 / Feedback & Community

欢迎加入 ZilinVchat 社区，交流使用体验、讨论功能、反馈兼容性问题及获取项目更新信息。

- **Telegram 交流群：** [加入 ZilinVchat Community](https://t.me/zilinvchat)
- **QQ 群：** 186569587（[点击加入群聊](https://qun.qq.com/universal-share/share?ac=1&authKey=NUG3h2OBiG0g%2FCDy5FelL1X2njVsBcDu4bQ3qpryiurLFc4D7nwn3cKCFQccorQa&busi_data=eyJncm91cENvZGUiOiIxODY1Njk1ODciLCJ0b2tlbiI6IkVSSTNhOXV6endHV2lsamY4K3dGQUlOYzRxOEhJS3lqVHpxZkxFTW9EWmFaMjQ4djU4aXZZZy83WEtwMWFxV0kiLCJ1aW4iOiI5MDUyMzg4MzkifQ%3D%3D&data=UygWKvkWJdcBXIncyQiLrJhY8VMP5F5wbVpC2H9vng-YL-3xeeVmS9xnVVwd2qaN3Od917w1okO8HABtwT4Jgg&svctype=4&tempid=h5_group_info)）
- **问题反馈：** [GitHub Issues](https://github.com/zilinhero/ZilinVchat/issues)
- **版本下载：** [GitHub Releases](https://github.com/zilinhero/ZilinVchat/releases)
- **开发者：** [@zilinhero](https://github.com/zilinhero)

反馈可复现的问题时，请开启相关功能并重启微信，复现后等待约 5 秒（不要再次重启），从「关于 → 兼容性诊断」刷新并导出 TXT 或复制报告，并补充 Vector/LSPosed 版本、复现步骤与实际表现。发送前核对并删除个人信息；不要公开聊天内容。

## 版本与发布 / Release

- **当前源码版本：v4.3.2（versionCode 151）**。
- **许可证：** 项目原创代码 MIT，SILK 第三方核心及修改采用 Apache-2.0 等相应上游条款，参见 [LICENSE](LICENSE) 和 [第三方声明](THIRD_PARTY_NOTICES.md)。

---

## 支持开发 / Support

开发不易，欢迎打赏。完全自愿，不影响任何功能。



**ZilinVchat — Make WeChat Yours.**

