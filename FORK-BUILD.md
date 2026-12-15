# 构建说明（fork 本地构建）

本 fork 为配合国内网络环境提供了 `mirror.init.gradle`，不要修改仓库原有的仓库地址：

```powershell
$env:JAVA_HOME='C:\Users\a\AppData\Roaming\.minecraft\runtime\java-runtime-delta'
D:\a\Documents\.tools\gradle-8.10\bin\gradle.bat -p . --init-script .\mirror.init.gradle :integrations:mekanism:compileJava --no-daemon --console=plain
```

- 阿里云/腾讯云镜像代替 Maven Central 与 Gradle 插件门户；
- `maven.neoforged.net` 重写到 `neoforged.forgecdn.net`（`/releases` 与 `/mojang-meta` 分别处理）；
- CurseMaven 依赖放在本机 `~/.m2/repository`（mavenLocal 优先于远程）：
  - `curse.maven:re-avaritia-623969:9567627`  ← Re-Avaritia 1.21.1-1.4.5
  - `curse.maven:jei-238222:8811159`          ← JEI 19.76.1.484
  - `curse.maven:iglee-library-541199:7000755` ← igleelib 1.21.1-1.2.7
  - `curse.maven:evolved-mekanism-1230085:7599592` ← Evolved Mekanism 1.3.0-fix3
  - `mekanism:Mekanism:1.21.1-10.7.19.85`     ← Mekanism 10.7.19.85

`gradle.properties` 的 `org.gradle.java.installations.auto-download=false` 保持关闭。