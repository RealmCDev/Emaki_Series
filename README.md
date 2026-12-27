# RealmCDev · Emaki 4.8.0

基于 [jiuwu02/Emaki_Series 的 8c2467dc](https://github.com/jiuwu02/Emaki_Series/tree/8c2467dc3c3995f3e7d288a7b50f35f61d02f032)，沿用上游 GPL-3.0 许可。此分支维护 EmakiCoreLib 和 EmakiAttribute 4.8.0，保留两个编译所需的 API 模块。服务端只安装两个插件 JAR。

## 关服修复

Paper 和 Folia 在 onDisable 返回后可关闭插件类加载器。CoreLib 在返回前完成清理，依赖、文件写入和调度器共享 15 秒等待预算。重复调用复用已有的关服任务。清理失败时记录原始异常与未完成的文件操作数。

## 构建与测试

完整构建使用 JDK 25 和 Maven 3.9，执行 mvn clean package。第三方插件依赖需要相应 Maven 仓库可用。

仅修复现有 4.8.0 时，可用 JDK 25 的 javac 编译 EmakiCoreLibPlugin.java 和 runtime/CorePluginLifecycle.java。编译类路径包括原版 EmakiCoreLib-4.8.0.jar 与服务端 libraries 下的 JAR。将生成的类及内部类通过 jar uf 更新到原版 JAR 的副本中。停服备份后替换原文件，避免重复加载。EmakiAttribute 保持 4.8.0。

CorePluginLifecycleTest 覆盖异常保留、等待超时和重复关服。集成验证时使用独立 Folia 1.21.11 实例，同时加载两个插件，启动完成后执行 stop，检查 CoreLib 关闭日志、异常及进程退出状态。
