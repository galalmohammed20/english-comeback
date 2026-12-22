package com.galal.englishcomeback;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.print.PrintManager;
import android.util.Base64;
import android.webkit.JavascriptInterface;
import android.webkit.PermissionRequest;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import androidx.webkit.WebViewAssetLoader;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import java.io.ByteArrayInputStream;
import java.io.OutputStream;
import java.util.Arrays;

public final class MainActivity extends Activity {
    private static final String HOST = "appassets.androidplatform.net";
    private static final String HOME = "https://" + HOST + "/assets/index.html";
    private static final int PICK = 101, SAVE = 102, MIC = 103;
    private WebView web, printView;
    private ValueCallback<Uri[]> chooser;
    private PermissionRequest micRequest;
    private byte[] pendingBytes;
    private boolean saving;

    @Override public void onCreate(Bundle saved) {
        super.onCreate(saved);
        FrameLayout layout = new FrameLayout(this);
        layout.setBackgroundColor(Color.rgb(23,58,58));
        web = new WebView(this);
        layout.addView(web, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        setContentView(layout);
        ViewCompat.setOnApplyWindowInsetsListener(layout,(v,insets)->{
            androidx.core.graphics.Insets bars=insets.getInsets(WindowInsetsCompat.Type.systemBars()|WindowInsetsCompat.Type.displayCutout()|WindowInsetsCompat.Type.ime());
            v.setPadding(bars.left,bars.top,bars.right,bars.bottom);
            return insets;
        });
        WebSettings s=web.getSettings();
        s.setJavaScriptEnabled(true); s.setDomStorageEnabled(true);
        s.setAllowFileAccess(false); s.setAllowContentAccess(true);
        s.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        s.setSupportMultipleWindows(false); s.setJavaScriptCanOpenWindowsAutomatically(false);
                s.setMediaPlaybackRequiresUserGesture(true); s.setBlockNetworkLoads(true);
        WebViewAssetLoader loader=new WebViewAssetLoader.Builder()
            .addPathHandler("/assets/",new WebViewAssetLoader.AssetsPathHandler(this)).build();
        web.addJavascriptInterface(new Bridge(),"AndroidComeback");
        web.setWebViewClient(new WebViewClient(){
            @Override public WebResourceResponse shouldInterceptRequest(WebView view, WebResourceRequest request){
                Uri u=request.getUrl();
                if(local(u)){WebResourceResponse r=loader.shouldInterceptRequest(u);if(r!=null)return r;}
                if(("data".equals(u.getScheme())||"blob".equals(u.getScheme())))return null;
                return new WebResourceResponse("text/plain","UTF-8",403,"Blocked",java.util.Collections.emptyMap(),new ByteArrayInputStream(new byte[0]));
            }
            @Override public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request){
                Uri u=request.getUrl();
                if(local(u))return false;
                if(request.isForMainFrame() && ("https".equals(u.getScheme())||"http".equals(u.getScheme()))) {
                    try{startActivity(new Intent(Intent.ACTION_VIEW,u));}catch(Exception e){message("No browser available");}
                }
                return true;
            }
        });
        web.setWebChromeClient(new WebChromeClient(){
            @Override public boolean onShowFileChooser(WebView view, ValueCallback<Uri[]> callback, FileChooserParams params){
                if(chooser!=null)chooser.onReceiveValue(null);
                chooser=callback;
                Intent intent=new Intent(Intent.ACTION_OPEN_DOCUMENT);
                intent.addCategory(Intent.CATEGORY_OPENABLE);intent.setType("*/*");
                intent.putExtra(Intent.EXTRA_MIME_TYPES,new String[]{"application/json","text/plain","application/octet-stream"});
                try{startActivityForResult(intent,PICK);}catch(Exception e){chooser.onReceiveValue(null);chooser=null;}
                return true;
            }
            @Override public void onPermissionRequest(PermissionRequest request) {
                runOnUiThread(()->{
                    if(!localOrigin(request.getOrigin())||!Arrays.asList(request.getResources()).contains(PermissionRequest.RESOURCE_AUDIO_CAPTURE)){request.deny();return;}
                    if(checkSelfPermission(Manifest.permission.RECORD_AUDIO)==PackageManager.PERMISSION_GRANTED)request.grant(new String[]{PermissionRequest.RESOURCE_AUDIO_CAPTURE});
                    else {if(micRequest!=null)micRequest.deny();micRequest=request;requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO},MIC);}
                });
            }
            @Override public void onPermissionRequestCanceled(PermissionRequest request){if(micRequest==request)micRequest=null;}
        });
        web.loadUrl(HOME);
    }
    private boolean localOrigin(Uri u){return u!=null&&"https".equals(u.getScheme())&&HOST.equals(u.getHost());}
    private boolean local(Uri u){return localOrigin(u)&&u.getPath()!=null&&u.getPath().startsWith("/assets/");}
    private void message(String s){Toast.makeText(this,s,Toast.LENGTH_LONG).show();}

    private final class Bridge {
        @JavascriptInterface public void saveDownload(String name,String mime,String data) {
            if(name==null||data==null||data.length()>24_000_000){runOnUiThread(()->message("File too large"));return;}
            String clean=name.replaceAll("[^a-zA-Z0-9_. -]","_");
            if(clean.length()>120)clean=clean.substring(clean.length()-120);
            final String filename=clean;
            final String safeMime=(filename.endsWith(".pdf")?"application/pdf":filename.endsWith(".json")?"application/json":filename.endsWith(".txt")?"text/plain":filename.endsWith(".m4a")?"audio/mp4":filename.endsWith(".ogg")?"audio/ogg":filename.endsWith(".webm")?"audio/webm":"application/octet-stream");
            final byte[] bytes;
            try{bytes=Base64.decode(data,Base64.DEFAULT);}catch(Exception e){return;}
            runOnUiThread(()->{
                if(saving){message("Finish the current save first");return;}
                saving=true;pendingBytes=bytes;
                Intent save=new Intent(Intent.ACTION_CREATE_DOCUMENT);save.addCategory(Intent.CATEGORY_OPENABLE);
                save.setType(safeMime);save.putExtra(Intent.EXTRA_TITLE,filename);
                try{startActivityForResult(save,SAVE);}catch(Exception e){saving=false;pendingBytes=null;message("Unable to save file");}
            });
        }
        @JavascriptInterface public void printDocument(String html){
            if(html==null||html.length()>2_000_000)return;
            runOnUiThread(()->{
                if(printView!=null){printView.destroy();printView=null;}
                final WebView p=new WebView(MainActivity.this);printView=p;
                p.getSettings().setJavaScriptEnabled(false);p.getSettings().setBlockNetworkLoads(true);
                p.getSettings().setAllowFileAccess(false);p.getSettings().setAllowContentAccess(false);
                p.setWebViewClient(new WebViewClient(){boolean sent=false;@Override public void onPageFinished(WebView view,String url){if(sent)return;sent=true;PrintManager pm=(PrintManager)getSystemService(PRINT_SERVICE);if(pm!=null)pm.print("English Comeback",view.createPrintDocumentAdapter("English Comeback"),null);}});
                p.loadDataWithBaseURL(null,html,"text/html","UTF-8",null);
            });
        }
    }
    @Override protected void onActivityResult(int code,int result,Intent data){
        super.onActivityResult(code,result,data);
        if(code==PICK&&chooser!=null){Uri[] uris=result==RESULT_OK&&data!=null&&data.getData()!=null?new Uri[]{data.getData()}:null;chooser.onReceiveValue(uris);chooser=null;}
        if(code==SAVE){
            if(result==RESULT_OK&&data!=null&&data.getData()!=null&&pendingBytes!=null){
                try(OutputStream out=getContentResolver().openOutputStream(data.getData(),"w")){if(out==null)throw new Exception("no output");out.write(pendingBytes);message("Saved successfully");}catch(Exception e){message("Unable to save file");}
            }
            saving=false;pendingBytes=null;
        }
    }
    @Override public void onRequestPermissionsResult(int code,String[] permissions,int[] results){
        super.onRequestPermissionsResult(code,permissions,results);
        if(code==MIC&&micRequest!=null){if(results.length>0&&results[0]==PackageManager.PERMISSION_GRANTED)micRequest.grant(new String[]{PermissionRequest.RESOURCE_AUDIO_CAPTURE});else micRequest.deny();micRequest=null;}
    }
    @Override public void onBackPressed(){if(web!=null&&web.canGoBack())web.goBack();else super.onBackPressed();}
    @Override protected void onDestroy(){if(chooser!=null)chooser.onReceiveValue(null);if(micRequest!=null)micRequest.deny();if(printView!=null)printView.destroy();if(web!=null){web.removeJavascriptInterface("AndroidComeback");web.destroy();}super.onDestroy();}
}
