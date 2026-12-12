# verticaltextview

竖排文本。一段文字可以整段旋转，从下往上或从上往下阅读；中文也可以按列竖排，列从右往左。

界面跑在 Android 17 模拟器上。第一行是每种排法在做什么，第二行是对应的运行界面。

<table>
  <tr>
    <td align="center"><b>从下往上</b><br>整段逆时针转 90°，行首在下方，颜色从绿过渡到红。这是 2014 年控件在 <code>gravity="bottom"</code> 时的效果，示例文字仍是 <code>2011  2012  2013  2014</code>。</td>
    <td align="center"><b>从上往下</b><br>整段顺时针转 90°，行首在上方。渐变仍沿着文字本身，从第一个字到最后一个字。</td>
    <td align="center"><b>诗词分列</b><br>一个字一行，各列从右向左。右起第一列是「床前明月光」。</td>
    <td align="center"><b>自定义</b><br>改文字、方向和绿到红渐变，下面即时预览。键盘弹出时预览会滚到键盘上方。</td>
  </tr>
  <tr>
    <td><img src="images/bottom-to-top.png" width="220" alt="从下往上"></td>
    <td><img src="images/top-to-bottom.png" width="220" alt="从上往下"></td>
    <td><img src="images/poem-columns.png" width="220" alt="诗词分列"></td>
    <td><img src="images/playground.png" width="220" alt="自定义"></td>
  </tr>
</table>

## 兼容哪些设备

目标是 2026 年仍在使用的主流原生 Android，而不是 2014 年工程里的 API 10。份额来自 Android Studio 统计的 Google Play 活跃设备（2026 年 10 月，各家报道的数字一致到小数点后一位）：

| 系统 | API | 活跃设备份额 |
| --- | --- | --- |
| Android 17 | 37 | 1.0% |
| Android 16 | 36 | 25.4% |
| Android 15 | 35 | 14.7% |
| Android 14 | 34 | 15.3% |
| Android 13 | 33 | 11.8% |
| Android 12 | 31–32 | 9.6% |
| Android 11 | 30 | 10.5% |
| Android 10 | 29 | 5.7% |
| Android 9 | 28 | 3.1% |
| Android 8.1 | 27 | 1.5% |
| Android 8.0 | 26 | 0.5% |
| Android 7 及更早 | ≤ 25 | 约 0.9% |

因此：

- `minSdk` 是 **26**（Android 8.0）。API 26 到 37 合计约 **99%** 的 Play 设备。Android 7 及更早已停更多年，不在这个主流范围内。
- `targetSdk` 是 **37**，`compileSdk` 是 **37.2**。Android 15 起强制 edge-to-edge，应用用 `enableEdgeToEdge()`，内容避开状态栏、导航栏、刘海和键盘。
- 返回键走系统的 predictive back（`enableOnBackInvokedCallback`）。API 33 以下忽略这个属性。
- 图标是自适应图标，并带 Android 13 的单色主题图标。
- 竖排组件不依赖某个 API 才有的 Canvas 行为，测量和旋转都在 Compose 里完成，所以同一套界面从 Android 8 到 Android 17 是同一条代码路径。

## 实现架构

这是一个演示应用，没有网络和数据库，所以没有拆成 domain / data 模块。边界按「可复用的排版」和「演示界面」分开：

```
app/src/main/java/com/example/android_verticaltextview/
├── MainActivity.kt          边到边窗口，套上主题
├── vertical/VerticalText.kt 竖排组件，不依赖 Activity
└── ui/
    ├── VerticalTextScreen.kt    四个演示页
    ├── VerticalTextViewModel.kt 当前页、自定义文字、方向、渐变
    └── theme/Theme.kt           Material 3 纸色 / 墨色
```

状态是一个 `StateFlow`。界面只负责把状态画出来，点击再写回 ViewModel。旋转配置变化后，选中的页和输入框里的文字还在。

### 整段旋转

对应原来的 `VerticalTextView`：

1. 文字先按横排测量。
2. 报告给父布局的宽高对调：宽度变成字高，高度变成行宽。原来的 `onMeasure` 就是 `setMeasuredDimension(measuredHeight, measuredWidth)`。
3. 绕这块区域的中心旋转。`BottomToTop` 转 -90°，行首落在下方，对应原来 `gravity="bottom"` 时 `topDown = false`。`TopToBottom` 转 +90°，对应原来的另一支。
4. 渐变画在旋转前的文字上，所以转完之后仍然从第一个字流向最后一个字。旧实现的着色器只有 100px，超出的部分会被夹成纯红；现在的渐变铺满整段，长句子不会只剩尾巴一种颜色。

读屏不按旋转后的视觉顺序走，而是直接读原始字符串。

### 分列竖排

中文竖排不是把整段转 90°。组件按换行分成列，每列再按 Unicode code point 拆开（表情不会被拆成两半），然后把列序倒过来，第一列放在右边。这一层强制从左到右布局，避免系统的从右到左语言把列再镜像一次。

`BottomToTop` 在分列模式下会把每一列的字序颠倒，第一个字在列的底部。

自定义页里如果一行特别长，横排测量不再被父布局的宽度截断；放不下时可以横向滑动，短句则保持居中。

## 构建和运行

需要 JDK 17、Android SDK Platform 37.2 和 Build-Tools 37。`local.properties` 里写本机 SDK 路径：

```
sdk.dir=/path/to/Android/sdk
```

```
./gradlew assembleDebug
./gradlew test
```

工具链：Android Gradle Plugin 9.5.3（自带 Kotlin，不再单独套 `kotlin-android` 插件）、Kotlin 2.5.0、Compose BOM 2026.12.00、Gradle 9.6.1。调试包可用 Android Studio 或 `adb install -r app/build/outputs/apk/debug/app-debug.apk` 安装。
