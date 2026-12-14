package com.url2tv.app

import android.app.Activity
import android.os.Bundle
import android.util.Base64
import android.view.KeyEvent
import android.view.View
import android.webkit.*
import android.widget.Button
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.view.Gravity

class MainActivity : Activity() {
 private lateinit var web: WebView
 private lateinit var retryPanel: LinearLayout
 private var siteUrl=""
 override fun onCreate(savedInstanceState: Bundle?) {
  super.onCreate(savedInstanceState)
  @Suppress("DEPRECATION")
  window.decorView.systemUiVisibility=View.SYSTEM_UI_FLAG_FULLSCREEN or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
  siteUrl=try { String(Base64.decode(BuildConfig.SITE_URL_B64,Base64.DEFAULT),Charsets.UTF_8) } catch (_:Exception) { "" }
  val root=FrameLayout(this)
  web=WebView(this)
  web.settings.javaScriptEnabled=true
  web.settings.domStorageEnabled=true
  web.settings.mixedContentMode=WebSettings.MIXED_CONTENT_NEVER_ALLOW
  web.settings.allowFileAccess=false
  web.settings.allowContentAccess=false
  web.settings.mediaPlaybackRequiresUserGesture=false
  web.webViewClient=object:WebViewClient() {
   override fun shouldOverrideUrlLoading(v:WebView,r:WebResourceRequest):Boolean {
    val uri=r.url
    if(uri.scheme=="https" && uri.host.equals(android.net.Uri.parse(siteUrl).host,true)) return false
    if(uri.scheme=="https") { startActivity(android.content.Intent(android.content.Intent.ACTION_VIEW,uri)); return true }
    return true
   }
   override fun onReceivedSslError(v:WebView,h:SslErrorHandler,e:android.net.http.SslError) { h.cancel(); showError() }
   override fun onReceivedError(v:WebView,r:WebResourceRequest,e:WebResourceError) { if(r.isForMainFrame) showError() }
  }
  web.webChromeClient=object:WebChromeClient() {}
  retryPanel=LinearLayout(this).apply {
   orientation=LinearLayout.VERTICAL; gravity=Gravity.CENTER; visibility=View.GONE
   addView(TextView(this@MainActivity).apply { text="Unable to load website. Check connection and retry."; textSize=22f })
   addView(Button(this@MainActivity).apply { text=getString(R.string.retry); setOnClickListener { loadSite() } })
  }
  root.addView(web,FrameLayout.LayoutParams(-1,-1)); root.addView(retryPanel,FrameLayout.LayoutParams(-1,-1))
  setContentView(root)
  if(siteUrl.startsWith("https://")) loadSite() else showError()
 }
 private fun loadSite() { retryPanel.visibility=View.GONE; web.visibility=View.VISIBLE; web.loadUrl(siteUrl) }
 private fun showError() { runOnUiThread { web.visibility=View.GONE; retryPanel.visibility=View.VISIBLE } }
 override fun onKeyDown(keyCode:Int,event:KeyEvent?):Boolean {
  if(keyCode==KeyEvent.KEYCODE_BACK && web.canGoBack()) { web.goBack(); return true }
  return super.onKeyDown(keyCode,event)
 }
 override fun onDestroy() { web.stopLoading(); web.destroy(); super.onDestroy() }
}
