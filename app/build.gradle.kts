import java.net.URI
import java.util.Base64
plugins { id("com.android.application"); id("org.jetbrains.kotlin.android") }
val siteUrl = providers.gradleProperty("siteUrl").orElse("").get()
val appName = providers.gradleProperty("appName").orElse("URL2TV").get()
val appId = providers.gradleProperty("applicationId").orElse("com.url2tv.generated").get()
require(appId.matches(Regex("^[A-Za-z][A-Za-z0-9_]*(\\.[A-Za-z][A-Za-z0-9_]*)+$")))
if (siteUrl.isNotBlank()) { val u=URI(siteUrl); require(u.scheme.equals("https",true) && !u.host.isNullOrBlank() && u.userInfo==null) }
android {
 namespace="com.url2tv.app"; compileSdk=35
 defaultConfig {
  applicationId=appId; minSdk=23; targetSdk=35; versionCode=1; versionName="1.0"
  buildConfigField("String","SITE_URL_B64","\"${Base64.getEncoder().encodeToString(siteUrl.toByteArray())}\"")
  resValue("string","app_name",appName.replace("&","&amp;").replace("<","&lt;"))
 }
 buildFeatures { buildConfig=true }
 compileOptions { sourceCompatibility=JavaVersion.VERSION_17; targetCompatibility=JavaVersion.VERSION_17 }
 kotlinOptions { jvmTarget="17" }
}
