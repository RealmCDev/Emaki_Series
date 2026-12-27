# RealmCDev Emaki 4.8.0

Based on [jiuwu02/Emaki_Series at 8c2467dc](https://github.com/jiuwu02/Emaki_Series/tree/8c2467dc3c3995f3e7d288a7b50f35f61d02f032), GPL-3.0. This fork maintains CoreLib and Attribute plus their two API modules. Install only the two plugin JARs. Build with JDK 25 and Maven 3.9 using mvn clean package.

CoreLib finishes shutdown before Paper closes the plugin class loader. Dependency, file and scheduler waits share a 15-second budget. CorePluginLifecycleTest covers failures, timeouts and repeated shutdown calls.
