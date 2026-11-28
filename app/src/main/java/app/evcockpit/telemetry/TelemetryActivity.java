package app.evcockpit.telemetry;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.view.View;
import android.view.WindowManager;
import android.webkit.*;
import android.widget.Toast;
import org.json.JSONObject;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

/** Local telemetry UI with Android permissions, document export and Turkish speech. */
public final class TelemetryActivity extends Activity {
    private static final String ORIGIN = "https://appassets.androidplatform.net";
    private static final String PAGE = ORIGIN + "/telemetry";
    private WebView web;
    private GeolocationPermissions.Callback gpsRequest;
    private TextToSpeech speech;
    private boolean speechReady;
    private File pending;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        web = new WebView(this);
        setContentView(web);
        if (state != null && state.getBoolean("export")) pending = new File(getCacheDir(), "telemetry-export.tmp");
        speech = new TextToSpeech(this, status -> {
            if (status == TextToSpeech.SUCCESS && speech != null)
                speechReady = speech.setLanguage(new Locale("tr","TR")) >= 0;
        });
        WebSettings settings = web.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setGeolocationEnabled(true);
        settings.setAllowFileAccess(false);
        settings.setAllowContentAccess(false);
        web.setWebViewClient(new WebViewClient() {
            @Override public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) {
                if (r.isForMainFrame() && r.hasGesture() && "https".equals(r.getUrl().getScheme()))
                    try { startActivity(new Intent(Intent.ACTION_VIEW, r.getUrl())); } catch (RuntimeException ignored) {}
                return true;
            }
            @Override public WebResourceResponse shouldInterceptRequest(WebView v, WebResourceRequest r) {
                if (!PAGE.equals(r.getUrl().toString())) return super.shouldInterceptRequest(v,r);
                try { return new WebResourceResponse("text/html","UTF-8",getAssets().open("telemetry.html")); }
                catch(IOException e) { return new WebResourceResponse("text/plain","UTF-8",new ByteArrayInputStream(new byte[0])); }
            }
            @Override public void onPageFinished(WebView v, String url) {
                if (!PAGE.equals(url)) return;
                JSONObject args = new JSONObject();
                try {
                    for (String name : new String[]{"cap","soc"}) {
                        double n = getIntent().getDoubleExtra(name,Double.NaN);
                        if (Double.isFinite(n)) args.put(name,n);
                    }
                    for (String name : new String[]{"from","to","socSource"})
                        args.put(name,getIntent().getStringExtra(name));
                } catch (org.json.JSONException ignored) {}
                web.evaluateJavascript("androidSetup("+args+")",null);
            }
        });
        web.setWebChromeClient(new WebChromeClient() {
            @Override public void onGeolocationPermissionsShowPrompt(String origin, GeolocationPermissions.Callback callback) {
                if (!ORIGIN.equals(origin)) { callback.invoke(origin,false,false); return; }
                if (locationAllowed()) { callback.invoke(origin,true,false); return; }
                gpsRequest=callback;
                requestPermissions(new String[]{Manifest.permission.ACCESS_COARSE_LOCATION,Manifest.permission.ACCESS_FINE_LOCATION},10);
            }
        });
        web.addJavascriptInterface(new Controls(),"CockpitAndroid");
        web.loadUrl(PAGE);
    }
    private boolean locationAllowed() {
        return checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION)==PackageManager.PERMISSION_GRANTED ||
            checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION)==PackageManager.PERMISSION_GRANTED;
    }
    @Override public void onRequestPermissionsResult(int request,String[] permissions,int[] results) {
        super.onRequestPermissionsResult(request,permissions,results);
        if (request==10 && gpsRequest!=null) { gpsRequest.invoke(ORIGIN,locationAllowed(),false); gpsRequest=null; }
    }
    private void info(String message) { Toast.makeText(this,message,Toast.LENGTH_LONG).show(); }
    public final class Controls {
        @JavascriptInterface public void keepAwake(boolean on) { runOnUiThread(()-> {
            if (on) getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
            else getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        }); }
        @JavascriptInterface public void full(boolean on) { runOnUiThread(()-> getWindow().getDecorView().setSystemUiVisibility(on ?
            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY|View.SYSTEM_UI_FLAG_HIDE_NAVIGATION|View.SYSTEM_UI_FLAG_FULLSCREEN : View.SYSTEM_UI_FLAG_VISIBLE)); }
        @JavascriptInterface public void speak(String message) { runOnUiThread(()-> {
            if (speechReady) speech.speak(message,TextToSpeech.QUEUE_FLUSH,null,"terrain");
        }); }
        @JavascriptInterface public void silence() { runOnUiThread(()-> { if(speech!=null)speech.stop(); }); }
        @JavascriptInterface public void save(String name,String text) {
            if (!(name.endsWith(".gpx") || name.endsWith(".csv") || name.endsWith(".json"))) return;
            runOnUiThread(()->{
                if(pending!=null)return;
                try {
                    pending=new File(getCacheDir(),"telemetry-export.tmp");
                    try(OutputStream out=new FileOutputStream(pending)){out.write(text.getBytes(StandardCharsets.UTF_8));}
                    String mime=name.endsWith(".csv")?"text/csv":name.endsWith(".gpx")?"application/gpx+xml":"application/json";
                    startActivityForResult(new Intent(Intent.ACTION_CREATE_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE)
                        .setType(mime).putExtra(Intent.EXTRA_TITLE,new File(name).getName()),20);
                } catch(Exception e){ dismissExport();info("Dosya oluşturulamadı."); }
            });
        }
    }
    private void dismissExport(){ if(pending!=null)pending.delete(); pending=null; }
    @Override protected void onActivityResult(int request,int result,Intent data){
        super.onActivityResult(request,result,data);
        if(request!=20||pending==null)return;
        try {
            if(result==RESULT_OK && data!=null && data.getData()!=null){
                try(InputStream in=new FileInputStream(pending);OutputStream out=getContentResolver().openOutputStream(data.getData())){
                    if(out==null)throw new IOException(); byte[] buf=new byte[8192]; int n;
                    while((n=in.read(buf))!=-1)out.write(buf,0,n);
                }
                info("Dosya kaydedildi.");
            }
        }catch(IOException|RuntimeException e){info("Dosya yazılamadı.");}finally{dismissExport();}
    }
    @Override protected void onSaveInstanceState(Bundle state){super.onSaveInstanceState(state);state.putBoolean("export",pending!=null);}
    @Override public void onBackPressed(){
        web.evaluateJavascript("mode !== 'idle'",active->{
            if("true".equals(active)) new AlertDialog.Builder(this).setMessage("Kaydetmeden sürüşten çıkılsın mı?")
                .setNegativeButton("Sürüşe dön",null).setPositiveButton("Çık",(d,w)->finish()).show();
            else finish();
        });
    }
    @Override public void onDestroy(){if(speech!=null){speech.stop();speech.shutdown();}web.destroy();super.onDestroy();}
}
