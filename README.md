# OPPO Drawer Groups / OPPO 应用抽屉导航优化

一个面向 OPPO / OnePlus（ColorOS / OxygenOS）系统桌面的 Xposed 模块，用于改造应用抽屉（App Drawer）的字母导航，并提供图形化设置界面：

1. **相邻字母分组显示（可调个数）**：点击右侧字母索引时，抽屉可同时显示 **1 个、3 个（默认）或 5 个**非空字母分组，并以分组形式排版。
2. **分组字母标签**：在每个分组第一行的左侧绘制分组字母，隐藏系统自带的分组标题。
3. **可调字母栏间距**：右侧 A–Z 快速滑动字母栏（`COUITouchSearchView`）的字母间距可在 GUI 中自由调整（`0–24px`，原厂为 `4px`，模块默认 `8px`）。

An Xposed module for OPPO / OnePlus (ColorOS / OxygenOS) stock launchers that reshapes the app drawer's alphabet navigation with a built-in settings UI:

1. **Configurable neighbor-letter grouping**: tapping a letter in the right-side index shows **1, 3 (default), or 5** non-empty letter groups laid out as labeled groups.
2. **Group labels**: draws the group's letter to the left of the first row of each group and hides the system's own section header.
3. **Adjustable index spacing**: adjust the A–Z fast-scroll letter bar (`COUITouchSearchView`) spacing in the GUI (`0–24px`; stock is `4px`, module default is `8px`).

---

## 目标环境 / Target environment

| 项目 / Item | 值 / Value |
| --- | --- |
| 包名 / Package | `org.oppo.drawergroups` |
| 宿主包名 / Target package | `com.android.launcher` |
| 桌面版本 / Launcher version | `16.6.11` (Android 16)、`17.3.12` (Android 17) |
| 已验证机型 / Verified device | OPPO Find X8 Pro (`PKC110`) |
| 框架 / Framework | Xposed 兼容框架（LSPosed / Vector 等）/ any Xposed-compatible framework |
| minSdk / targetSdk | 26 / 35 |

> ⚠️ 该模块通过反射调用桌面内部 API（`com.android.launcher3.allapps.cluster.*`、`com.coui.appcompat.touchsearchview.COUITouchSearchView`）。系统版本或桌面版本不同，内部字段和方法名可能变化，模块会尽量回退到原始逻辑并记录 `OPPO Drawer Groups` 日志。不同机型的兼容性需自行验证。

---

## 功能说明 / How it works

- `MainActivity.java`：模块设置界面，支持调整右侧字母栏间距（默认 `8px`）和同时显示字母分组个数（`1 / 3 / 5`，默认 `3`）。
- `Prefs.java` / `SettingsProvider.java`：通过 `XSharedPreferences`（`xposedsharedprefs`）与 `ContentProvider` 回退机制向系统桌面提供实时配置。
- `GroupSelector.select()`：根据选中的字母和配置的分组数量，选出对应数量的非空字母分组。
- `RowPlan.build()`：把选中的应用按字母分组规划成行（每组可跨多行）。
- `Entry.java`：Hook 桌面内部方法：
  - `ClusterLayoutData.refreshAdapterItem`：替换应用列表为分组结果；
  - `refreshOffsetY` / `layoutSingleRaw` / `getIconLayoutHeight`：压缩行高、加入组间距；
  - `OplusClusterIconLayout.dispatchDraw`：在每组首行左侧绘制字母标签；
  - `COUITouchSearchView.setItemSpacing` / `onAttachedToWindow`：应用配置的右侧字母栏间距。

---

## 构建 / Build

`build.sh` 会自动检测 `/home/opencode/openchamber/tools/android-sdk` 或 `/mise/extra-tools/android-reverse` 工具链，运行单元测试并打包签名：

```bash
bash build.sh
```

产物输出 / Output:
- `build/out/OPPO-Drawer-Groups.apk`

`assets/xposed_init` 声明入口类 `org.oppo.drawergroups.Entry`。

> `build/signing-key.p12` 是本地测试签名密钥，**仅用于本机调试**，请勿作为正式密钥，也不要对外分发。

---

## 安装与使用 / Install & use

1. 安装 `build/out/OPPO-Drawer-Groups.apk`。
2. 在 Xposed 框架管理器中启用本模块，**仅勾选系统桌面** `com.android.launcher`。
3. 按框架提示重启桌面进程或手机。
4. 打开桌面图标（或在框架管理器中点击模块设置）即可调整字母间距与同时显示字母个数。

**回退 / Rollback**：先在框架管理器中禁用模块并重启桌面/手机，再卸载本 APK。不要替换系统桌面 APK，也不要直接修改系统分区或引导分区。

---

## 许可 / License

见 [LICENSE](LICENSE)（MIT）。/ See [LICENSE](LICENSE) (MIT).
